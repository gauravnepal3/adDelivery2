package com.gaurav.warmAdDeliver.service;

import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DomainCheckerRegistry {
    private final Set<String> allowed = new HashSet<>();
    private final Set<String> blocked = new HashSet<>();

    public void addAllowed(String d) { allowed.add(d.toLowerCase()); }
    public void addBlocked(String d) { blocked.add(d.toLowerCase()); }

    public boolean isAllowed(String d) {
        String domain = d.toLowerCase();
        if (blocked.contains(domain)) return false;
        if (!allowed.isEmpty() && !allowed.contains(domain)) return false;
        return true;
    }
}