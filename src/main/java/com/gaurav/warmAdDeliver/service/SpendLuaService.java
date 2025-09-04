package com.gaurav.warmAdDeliver.service;

import org.redisson.api.RScript;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class SpendLuaService {
    private final RedissonClient redisson;
    private final String script;

    public SpendLuaService(RedissonClient redisson) throws Exception {
        this.redisson = redisson;
        this.script = new String(this.getClass().getResourceAsStream("/lua/spend.lua").readAllBytes());
    }

    /** @return [code, newRemaining] */
    public List<Object> spend(String budgetKey, String deltaKey, String touchedKey, long bidCents, int campaignId) {
        return redisson.getScript(StringCodec.INSTANCE).eval(
                RScript.Mode.READ_WRITE,
                script,
                RScript.ReturnType.MULTI,
                Arrays.asList(budgetKey, deltaKey, touchedKey),
                String.valueOf(bidCents),
                String.valueOf(campaignId)
        );
    }
}