package com.gaurav.warmAdDeliver.service;


import com.gaurav.warmAdDeliver.entity.Campaign;
import com.gaurav.warmAdDeliver.repo.CampaignRepository;
import com.github.benmanes.caffeine.cache.Caffeine;


import com.github.benmanes.caffeine.cache.LoadingCache;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class MetadataCacheService {

    private final LoadingCache<Integer, Campaign> cache;

    public MetadataCacheService(CampaignRepository repo) {
        this.cache = Caffeine.newBuilder()
                .maximumSize(500_000)
                .expireAfterWrite(Duration.ofMinutes(10))
                .build(id -> repo.findById(id).orElse(null));
    }

    public Campaign get(int id) { return cache.get(id); }
    public void put(Campaign c) { cache.put(c.getId(), c); }
    public void invalidate(int id) { cache.invalidate(id); }
}