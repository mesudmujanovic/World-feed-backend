package com.worldFeedBackend.service; // Paket gde se nalazi servis
import com.worldFeedBackend.dto.like.LikeEvent; // DTO za Kafka event
import com.worldFeedBackend.dto.like.LikeResponse; // DTO za HTTP odgovor
import com.worldFeedBackend.model.Like; // Like entitet iz baze
import com.worldFeedBackend.model.User; // User entitet
import com.worldFeedBackend.model.Video; // Video entitet
import com.worldFeedBackend.repository.LikeRepository; // Repository za Like
import com.worldFeedBackend.repository.VideoRepository; // Repository za Video
import lombok.RequiredArgsConstructor; // Lombok: automatski generiše konstruktor sa final poljima
import lombok.extern.slf4j.Slf4j; // Lombok: automatski generiše logger
import org.springframework.data.redis.core.StringRedisTemplate; // Redis klijent za string operacije
import org.springframework.data.redis.core.script.DefaultRedisScript; // Omotač za Lua skriptu
import org.springframework.data.redis.core.script.RedisScript; // Interfejs za Redis skriptu
import org.springframework.kafka.core.KafkaTemplate; // Za slanje poruka na Kafka
import org.springframework.stereotype.Service; // Oznaka da je ovo Spring servis (bean)
import org.springframework.transaction.annotation.Transactional; // Za transakcioni menadžment

import java.time.Duration; // Za rad sa vremenskim intervalima
import java.util.List; // Java List kolekcija
import java.util.concurrent.CompletableFuture; // Za asinhrono izvršavanje

@Service // Spring će kreirati instancu ove klase i upravljati njome
@Slf4j // Injektuje logger: private static final Logger log = LoggerFactory.getLogger(LikeService.class)
@RequiredArgsConstructor // Generiše konstruktor: public LikeService(StringRedisTemplate redisTemplate, ...)
public class LikeService {
    // DEPENDENCY INJECTION: Spring automatski prosleđuje ove zavisnosti kroz konstruktor
    private final StringRedisTemplate redisTemplate; // Glavni objekat za komunikaciju sa Redis-om
    private final KafkaTemplate<String, LikeEvent> kafkaTemplate; // Šalje LikeEvent na Kafka
    private final LikeRepository likeRepository; // JPA repository za Like entitet
    private final VideoRepository videoRepository; // JPA repository za Video entitet

    // REDIS KLJUČEVI - konvencija imenovanja (namespace:tip:id)
    public static final String USER_LIKES_KEY_PREFIX = "likes:user:"; // Primer: likes:user:123
    public static final String VIDEO_LIKES_COUNT_KEY_PREFIX = "likes:video:count:"; // Primer: likes:video:count:456

    // LUA SKRIPTA KAO STRING - atomski like/unlike u Redis-u
    private static final String LIKE_SCRIPT_STRING = """
        -- KEYS[1] = userId, KEYS[2] = videoId (prosleđujemo iz Jave)
        local userKey = 'likes:user:' .. KEYS[1] -- Kreira puni ključ: likes:user:{userId}
        local videoKey = 'likes:video:count:' .. KEYS[2] -- Ključ za brojač: likes:video:count:{videoId}
        
        -- Proveri da li je već lajkovao (SISMEMBER vraća 1 ako postoji, 0 ako ne)
        local alreadyLiked = redis.call('SISMEMBER', userKey, KEYS[2])
        
        if alreadyLiked == 1 then
            -- UNLIKE: ukloni iz set-a i smanji brojač
            redis.call('SREM', userKey, KEYS[2])  -- Remove from set (uklanja videoId iz user-ovog seta)
            redis.call('DECR', videoKey)          -- Decrement counter (smanjuje brojač za video)
            return {0, redis.call('GET', videoKey)}  -- Vrati [0, novi_broj] - 0 znači unlike
        else
            -- LIKE: dodaj u set i povećaj brojač
            redis.call('SADD', userKey, KEYS[2])  -- Add to set (dodaje videoId u user-ov set)
            redis.call('INCR', videoKey)          -- Increment counter (povećava brojač za video)
            return {1, redis.call('GET', videoKey)}  -- Vrati [1, novi_broj] - 1 znači like
        end
    """; // Kraj Lua skripte - sve se izvršava atomski u Redis serveru

    // RedisScript objekat - Spring ga koristi umesto običnog String-a
    private final RedisScript<List> likeScript = new DefaultRedisScript<>(
            LIKE_SCRIPT_STRING, // Lua kod
            List.class // Tip povratne vrednosti (lista)
    );

    // GLAVNA METODA ZA LIKE/UNLIKE
    @Transactional // Pokreće transakciju nad bazom (samo za PostgreSQL operacije)
    public LikeResponse toggleLike(Long videoId, Long userId) {
        // METODA JE @Transactional jer ako Redis uspe a PostgreSQL fail, želimo rollback
        // Redis je van transakcije pa koristimo fallback mehanizam

        try {
            // KORAK 1: ATOMIČNA OPERACIJA U REDIS-U
            List<Object> redisResult = redisTemplate.execute(
                    likeScript,  // RedisScript objekat (ne String!)
                    List.of(userId.toString(), videoId.toString()) // Parametri za Lua skriptu
            );

            // Redis vraća listu: [action, count]
            // action: 1 = like, 0 = unlike (Long tip u Javi)
            // count: novi broj like-ova za video (Long tip)
            boolean liked = ((Long) redisResult.get(0)) == 1L; // Konvertuj Long u boolean
            Long likeCount = (Long) redisResult.get(1); // Uzmi broj like-ova

            // KORAK 2: ASINHRONO SLANJE U KAFKA (FIRE-AND-FORGET)
            CompletableFuture.runAsync(() -> { // Pokreće novu nit da ne blokira trenutnu
                try {
                    LikeEvent event = LikeEvent.builder() // Kreiraj Kafka event
                            .userId(userId)
                            .videoId(videoId)
                            .liked(liked)
                            .timestamp(System.currentTimeMillis()) // Trenutno vreme u ms
                            .build();

                    kafkaTemplate.send("like-events", event); // Pošalji na Kafka topic
                    log.debug("Like event sent to Kafka: {}", event); // Debug log (vidljiv samo u dev)
                } catch (Exception e) {
                    log.error("Failed to send Kafka event", e); // Loguj grešku ali nastavi
                    // NE BACAJ EXCEPTION! Kafka pad nije kritičan za osnovnu funkcionalnost
                }
            });

            // KORAK 3: VRATI ODGOVOR KORISNIKU (<50ms)
            return LikeResponse.builder()
                    .liked(liked) // Da li je sada lajkovano
                    .likeCount(likeCount.intValue()) // Konvertuj Long u Integer
                    .videoId(videoId)
                    .userId(userId)
                    .timestamp(System.currentTimeMillis()) // Vreme odgovora
                    .build();

        } catch (Exception e) {
            log.error("Redis operation failed", e); // Redis pao ili Lua skripta fail
            // FALLBACK: Direktno u bazu (sporije ali pouzdano)
            return fallbackToDatabase(videoId, userId);
        }
    }

    // FALLBACK METODA - AKO REDIS PADNE
    private LikeResponse fallbackToDatabase(Long videoId, Long userId) {
        // Ovo je SPORA putanja (10-100ms) jer radi direktno sa bazom
        // Koristi se samo u ekstremnim slučajevima

        // Proveri u bazi da li postoji like
        boolean exists = likeRepository.existsByUserIdAndVideoId(userId, videoId);

        if (exists) {
            // UNLIKE
            likeRepository.deleteByUserIdAndVideoId(userId, videoId); // Obriši like iz baze
            updateVideoLikeCount(videoId, -1); // Smanji brojač za 1
            return LikeResponse.builder()
                    .liked(false) // Sada nije lajkovano
                    .likeCount(getVideoLikeCountFromDb(videoId)) // Uzmi novi broj iz baze
                    .build();
        } else {
            // LIKE
            Like like = Like.builder()
                    .user(User.builder().id(userId).build()) // Proxy objekat (samo ID)
                    .video(Video.builder().id(videoId).build()) // Proxy objekat
                    .build();
            likeRepository.save(like); // Snimi u bazu
            updateVideoLikeCount(videoId, 1); // Povećaj brojač za 1
            return LikeResponse.builder()
                    .liked(true)
                    .likeCount(getVideoLikeCountFromDb(videoId))
                    .build();
        }
    }

    // POMOĆNE METODE

    // Ažurira like_count u Video entitetu
    private void updateVideoLikeCount(Long videoId, int delta) {
        try {
            // Pozovi custom query: UPDATE videos SET like_count = like_count + ? WHERE id = ?
            videoRepository.updateLikeCount(videoId, delta);
        } catch (Exception e) {
            // Fallback: ručno ažuriranje (ako custom query ne radi)
            Video video = videoRepository.findById(videoId).orElse(null);
            if (video != null) {
                video.setLikeCount(video.getLikeCount() + delta); // Ručno izračunaj
                videoRepository.save(video); // Snimi
            }
        }
    }

    // Dobija like_count iz baze
    private Integer getVideoLikeCountFromDb(Long videoId) {
        // Pozovi custom query: SELECT like_count FROM videos WHERE id = ?
        return videoRepository.findLikeCountById(videoId);
    }

    // METODA ZA ČITANJE LIKE COUNTA (koristi se u GET endpointu)
    public Integer getLikeCount(Long videoId) {
        // PRVO PROVERI REDIS (BRZO)
        String countStr = redisTemplate.opsForValue()
                .get(VIDEO_LIKES_COUNT_KEY_PREFIX + videoId); // Pokušaj da dobiješ iz Redis-a

        if (countStr != null) {
            return Integer.parseInt(countStr); // Ako postoji u Redis-u, vrati
        }

        // AKO NEMA U REDIS-U, PROVERI BAZU
        Integer count = getVideoLikeCountFromDb(videoId); // Uzmi iz baze
        if (count != null) {
            // SETUJ U REDIS SA EXPIRATION (1 dan)
            redisTemplate.opsForValue().set(
                    VIDEO_LIKES_COUNT_KEY_PREFIX + videoId, // Ključ
                    count.toString(), // Vrednost
                    Duration.ofDays(1) // Vreme života (TTL) - 1 dan
            );
        }

        return count != null ? count : 0; // Vrati count ili 0 ako je null
    }
}