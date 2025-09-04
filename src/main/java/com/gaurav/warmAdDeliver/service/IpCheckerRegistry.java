package com.gaurav.warmAdDeliver.service;


import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class IpCheckerRegistry {
    private final Set<String> allowed = new HashSet<>();
    private final Set<String> blocked = new HashSet<>();

    public void addAllowed(String ip) { allowed.add(ip); }
    public void addBlocked(String ip) { blocked.add(ip); }

    public boolean isAllowed(String ip) {
        if (blocked.contains(ip)) return false;
        if (!allowed.isEmpty() && !allowed.contains(ip)) return false;
        return true;
    }
}