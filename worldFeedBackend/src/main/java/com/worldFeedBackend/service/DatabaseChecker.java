package com.worldFeedBackend.service;

import com.worldFeedBackend.repository.VideoRepository;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.logging.Logger;

@Component
@Slf4j
public class DatabaseChecker implements ApplicationRunner {


    @Autowired
    private DataSource dataSource;

    @Autowired(required = false)
    private VideoRepository videoRepository;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("🔍 PROVERA BAZE PODATAKA...");

        // Proveri konekciju
        try (Connection conn = dataSource.getConnection()) {
            log.info("✅ USPEŠNA KONEKCIJA NA BAZU: {}", conn.getMetaData().getURL());

            // Proveri da li tabela videos postoji
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet tables = meta.getTables(null, null, "videos", new String[]{"TABLE"});
            if (tables.next()) {
                log.info("✅ TABELA 'videos' POSTOJI!");
            } else {
                log.error("❌ TABELA 'videos' NE POSTOJI!");
            }
        }

        // Proveri da li je VideoRepository injektovan
        if (videoRepository == null) {
            log.error("❌ VIDEO REPOSITORY NIJE INJEKTOVAN - PROVERI @ENTITY I @REPOSITORY");
        } else {
            log.info("✅ VIDEO REPOSITORY JE INJEKTOVAN");
        }
    }
}