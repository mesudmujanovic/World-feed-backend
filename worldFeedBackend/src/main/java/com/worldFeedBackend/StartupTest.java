package com.worldFeedBackend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class StartupTest implements CommandLineRunner {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("🚀 TESTIRAM KONEKCIJU SA REDPANDA...");

        // Jednostavnija verzija - Spring Boot automatski konvertuje
        try {
            kafkaTemplate.send("connection-test", "Aplikacija je uspešno povezana! " + new Date());
            System.out.println("✅ PORUKA USPEŠNO POSLATA!");
        } catch (Exception e) {
            System.out.println("❌ GREŠKA: " + e.getMessage());
        }
    }

    @KafkaListener(topics = "connection-test")
    public void listenTest(String message) {
        System.out.println("📨 PRIMLJENO: " + message);
    }
}