package com.gaurav.warmAdDeliver.service;

import com.gaurav.warmAdDeliver.entity.dim.*;
import com.gaurav.warmAdDeliver.repo.dim.*;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Locale;

@Component
public class DimensionRegistry {

    private final CountryRepository countryRepo;
    private final LanguageRepository languageRepo;
    private final DeviceRepository deviceRepo;
    private final OsRepository osRepo;
    private final BrowserRepository browserRepo;
    private final IabRepository iabRepo;

    private final com.github.benmanes.caffeine.cache.LoadingCache<String,Integer> countryIds;
    private final com.github.benmanes.caffeine.cache.LoadingCache<String,Integer> languageIds;
    private final com.github.benmanes.caffeine.cache.LoadingCache<String,Integer> deviceIds;
    private final com.github.benmanes.caffeine.cache.LoadingCache<String,Integer> osIds;
    private final com.github.benmanes.caffeine.cache.LoadingCache<String,Integer> browserIds;
    private final com.github.benmanes.caffeine.cache.LoadingCache<String,Integer> iabIds;

    public DimensionRegistry(CountryRepository c, LanguageRepository l, DeviceRepository d, OsRepository o, BrowserRepository b, IabRepository i) {
        this.countryRepo=c; this.languageRepo=l; this.deviceRepo=d; this.osRepo=o; this.browserRepo=b; this.iabRepo=i;

        countryIds = Caffeine.newBuilder().maximumSize(1024).expireAfterAccess(Duration.ofHours(12))
                .build(code -> countryRepo.findByCode(code.toUpperCase(Locale.ROOT))
                        .map(Country::getId)
                        .orElseThrow(() -> new IllegalArgumentException("Unknown country: "+code)));

        languageIds = Caffeine.newBuilder().maximumSize(4096).expireAfterAccess(Duration.ofHours(12))
                .build(code -> languageRepo.findByCode(code)
                        .map(Language::getId)
                        .orElseThrow(() -> new IllegalArgumentException("Unknown language: "+code)));

        deviceIds = Caffeine.newBuilder().maximumSize(256).expireAfterAccess(Duration.ofHours(12))
                .build(code -> deviceRepo.findByCode(code)
                        .map(Device::getId)
                        .orElseThrow(() -> new IllegalArgumentException("Unknown device: "+code)));

        osIds = Caffeine.newBuilder().maximumSize(512).expireAfterAccess(Duration.ofHours(12))
                .build(code -> osRepo.findByCode(code)
                        .map(Os::getId)
                        .orElseThrow(() -> new IllegalArgumentException("Unknown OS: "+code)));

        browserIds = Caffeine.newBuilder().maximumSize(2048).expireAfterAccess(Duration.ofHours(12))
                .build(code -> browserRepo.findByCode(code)
                        .map(Browser::getId)
                        .orElseThrow(() -> new IllegalArgumentException("Unknown browser: "+code)));

        iabIds = Caffeine.newBuilder().maximumSize(32768).expireAfterAccess(Duration.ofHours(12))
                .build(code -> iabRepo.findByCode(code.toUpperCase(Locale.ROOT))
                        .map(Iab::getId)
                        .orElseThrow(() -> new IllegalArgumentException("Unknown IAB: "+code)));
    }

    public int countryId(String code){ return countryIds.get(code); }
    public int languageId(String code){ return languageIds.get(code); }
    public int deviceId(String code){ return deviceIds.get(code); }
    public int osId(String code){ return osIds.get(code); }
    public Integer browserIdNullable(String code){ return (code==null||code.isBlank()) ? null : browserIds.get(code); }
    public Integer iabIdNullable(String code){ return (code==null||code.isBlank()) ? null : iabIds.get(code.toUpperCase(Locale.ROOT)); }
}