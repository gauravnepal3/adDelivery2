// BudgetFlushService.java
package com.gaurav.warmAdDeliver.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RSet;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetFlushService {

    private final RedissonClient redisson;
    private final JdbcTemplate jdbc;

    @Scheduled(fixedDelayString = "${budget.flush.interval.ms:1000}")
    public void flushTick() {
        try {
            flushOnce();
        } catch (Exception e) {
            log.error("Budget flush failed", e);
        }
    }

    public int flushOnce() {
        // set uses StringCodec because values are plain string IDs written by Lua
        RSet<String> touched = redisson.getSet("campaign:touched", StringCodec.INSTANCE);
        String id = touched.removeRandom(); // null if empty
        if (id == null) {
            return 0;
        }

        String deltaKey = "campaign:delta:" + id;

        // Atomic get-and-reset of delta to avoid race with ongoing spends
        RBucket<String> bucket = redisson.getBucket(deltaKey, StringCodec.INSTANCE);
        String deltaStr = bucket.getAndSet("0"); // GETSET

        long delta = 0L;
        if (deltaStr != null && !deltaStr.isBlank()) {
            try {
                delta = Long.parseLong(deltaStr);
            } catch (NumberFormatException ignore) {
                // keep delta = 0
            }
        }

        if (delta == 0L) {
            // nothing to flush for this campaign; done.
            return 0;
        }

        // Persist cents -> decimal in Postgres
        int updated = jdbc.update(
                "UPDATE campaign " +
                        "SET remaining_budget = remaining_budget - (?::numeric)/100 " +
                        "WHERE campaign_id = ?",
                delta, Integer.parseInt(id)
        );


        log.info("Flushed delta={} cents for campaign {}, rows={}", delta, id, updated);
        return updated;
    }
}