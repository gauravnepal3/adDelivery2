package com.gaurav.warmAdDeliver.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.redisson.api.RScript;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Formatter;
import java.util.List;

@Service
public class ShortlistLuaService {
    private static final Logger log = LoggerFactory.getLogger(ShortlistLuaService.class);
    private final RedissonClient redisson;
    private final String script;

    public ShortlistLuaService(RedissonClient redisson) throws Exception {
        this.redisson = redisson;
        byte[] bytes = getClass().getResourceAsStream("/lua/shortlist.lua").readAllBytes();
        this.script = new String(bytes, StandardCharsets.UTF_8);
        log.info("Loaded shortlist.lua size={} sha1={}", bytes.length, sha1(bytes));
    }

    public List<Object> shortlistAndPick(String zCountry, String zLang, String zDevice, String zOs,
                                         String rrKey, String budgetPref, String deltaPref,
                                         String ip, String domain, String browserId, String iabId) {
        return redisson.getScript(StringCodec.INSTANCE).eval(
                RScript.Mode.READ_WRITE,
                script,
                RScript.ReturnType.MULTI,
                Arrays.asList(zCountry, zLang, zDevice, zOs, rrKey),
                budgetPref, deltaPref,
                ip == null ? "" : ip,
                domain == null ? "" : domain.toLowerCase(),
                browserId == null ? "" : browserId,
                iabId == null ? "" : iabId
        );
    }

    private static String sha1(byte[] data) {
        try {
            var md = MessageDigest.getInstance("SHA-1");
            md.update(data);
            try (Formatter f = new Formatter()) {
                for (byte b : md.digest()) f.format("%02x", b);
                return f.toString();
            }
        } catch (Exception e) { return "n/a"; }
    }
}