package com.worldFeedBackend;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.concurrent.TimeUnit;

@SpringBootApplication
@Slf4j
public class WorldFeedBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(WorldFeedBackendApplication.class, args);
	}
	@Bean
	public CommandLineRunner testKafka(KafkaTemplate<String, String> kafkaTemplate) {
		return args -> {
			log.info("🚀 TESTING KAFKA CONNECTION TO QSTASH...");

			// Sačekaj 5 sekundi da se aplikacija potpuno pokrene
			Thread.sleep(5000);

			// Pošalji test poruku
			try {
				kafkaTemplate.send("world-feed-test", "test-key", "Hello from World Feed App!")
						.get(10, TimeUnit.SECONDS); // Čekaj max 10 sekundi

				log.info("✅ KAFKA SUCCESS! Message sent to QStash!");
				log.info("🌐 Check your Upstash dashboard: https://console.upstash.com");

			} catch (Exception e) {
				log.error("❌ KAFKA FAILED: {}", e.getMessage());
			}
		};
	}
}
