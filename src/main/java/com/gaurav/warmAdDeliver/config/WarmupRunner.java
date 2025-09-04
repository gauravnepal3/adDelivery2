package com.gaurav.warmAdDeliver.config;

import com.gaurav.warmAdDeliver.service.WarmupService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.boot.context.event.ApplicationReadyEvent;

@Component
public class WarmupRunner {
    private final WarmupService warmup;
    private final boolean enabled;
    private final int fetchSize;

    public WarmupRunner(WarmupService warmup,
                        @Value("${adserve.warmup.enabled:true}") boolean enabled,
                        @Value("${warmup.fetch.size:1000}") int fetchSize) {
        this.warmup = warmup;
        this.enabled = enabled;
        this.fetchSize = fetchSize;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void run() {
        if (!enabled) return;
        int n = warmup.warmAllStreaming(fetchSize);
        System.out.println("Warmup complete: indexed " + n + " campaigns into Redis");
    }
}