package com.worldFeedBackend.dto.like;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LikeResponse {
    private Long videoId;       // ID videa koji je lajkovan
    private Long userId;        // ID korisnika koji je lajkovao
    private boolean liked;      // true = lajkovao, false = uklonio lajk
    private Integer likeCount;  // novi ukupan broj lajkova
    private Long timestamp;     // kada se desilo (ms)
}
