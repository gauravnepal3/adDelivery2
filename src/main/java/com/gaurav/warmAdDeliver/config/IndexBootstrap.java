package com.gaurav.warmAdDeliver.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IndexBootstrap {
    private final JdbcTemplate jdbc;

    @PostConstruct
    public void init() {
        jdbc.execute("""
               CREATE EXTENSION IF NOT EXISTS intarray;
                
                           CREATE INDEX IF NOT EXISTS ix_ctry ON campaign_targeting USING GIN (country_ids  gin__int_ops);
                           CREATE INDEX IF NOT EXISTS ix_lang ON campaign_targeting USING GIN (language_ids gin__int_ops);
                           CREATE INDEX IF NOT EXISTS ix_dev  ON campaign_targeting USING GIN (device_ids   gin__int_ops);
                           CREATE INDEX IF NOT EXISTS ix_os   ON campaign_targeting USING GIN (os_ids       gin__int_ops);
                           CREATE INDEX IF NOT EXISTS ix_brow ON campaign_targeting USING GIN (browser_ids  gin__int_ops);
                           CREATE INDEX IF NOT EXISTS ix_iab  ON campaign_targeting USING GIN (iab_ids      gin__int_ops);
    """);
    }
}