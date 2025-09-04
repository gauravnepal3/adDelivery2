package com.gaurav.warmAdDeliver.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DimensionDataSeeder {

    private final JdbcTemplate jdbc;

    @PostConstruct
    public void seed() {
        // Countries
        jdbc.execute("""
            INSERT INTO dim_country (id, code) VALUES
              (1, 'US'), (2, 'IN'), (3, 'GB')
            ON CONFLICT (id) DO NOTHING
        """);

        // Languages
        jdbc.execute("""
            INSERT INTO dim_language (id, code) VALUES
              (1, 'en'), (2, 'hi'), (3, 'fr')
            ON CONFLICT (id) DO NOTHING
        """);

        // Devices
        jdbc.execute("""
            INSERT INTO dim_device (id, code) VALUES
              (1, 'Desktop'), (2, 'Mobile')
            ON CONFLICT (id) DO NOTHING
        """);

        // Operating systems
        jdbc.execute("""
            INSERT INTO dim_os (id, code) VALUES
              (1, 'Windows'), (2, 'Linux'), (3, 'Android')
            ON CONFLICT (id) DO NOTHING
        """);

        // Browsers
        jdbc.execute("""
            INSERT INTO dim_browser (id, code) VALUES
              (1, 'Chrome'), (2, 'Firefox'), (3, 'Safari')
            ON CONFLICT (id) DO NOTHING
        """);

        // IAB categories
        jdbc.execute("""
            INSERT INTO dim_iab (id, code) VALUES
              (1, 'IAB1'), (2, 'IAB2'), (3, 'IAB3'), (4, 'IAB4'), (5, 'IAB5')
            ON CONFLICT (id) DO NOTHING
        """);
    }
}