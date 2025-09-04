package com.gaurav.warmAdDeliver.service;

import org.redisson.api.RScript;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

@Service
public class BulkIndexService {
    private final RedissonClient redisson;
    private final String lua;

    public BulkIndexService(RedissonClient redisson) throws Exception {
        this.redisson = redisson;
        this.lua = new String(getClass().getResourceAsStream("/lua/bulk_index.lua").readAllBytes(), StandardCharsets.UTF_8);
    }

    public void indexOne(int campaignId, long bidCents, long remCents,
                         int[] countries, int[] languages, int[] devices, int[] oses,
                         int[] browsers, int[] iabs,        // << browsers are int[]
                         String[] ipAllow, String[] ipBlock, String[] domAllow, String[] domBlock) {
        var args = List.of(
                String.valueOf(campaignId),
                String.valueOf(bidCents),
                String.valueOf(remCents),
                csv(countries), csv(languages), csv(devices), csv(oses),
                csv(browsers), csv(iabs),                // << unchanged call site
                csv(ipAllow), csv(ipBlock), csvLower(domAllow), csvLower(domBlock)
        );
        redisson.getScript(StringCodec.INSTANCE).eval(
                RScript.Mode.READ_WRITE, lua, RScript.ReturnType.VALUE,
                Collections.emptyList(), args.toArray(new String[0])
        );
    }

    private static String csv(int[] a){ if (a==null||a.length==0) return ""; StringBuilder sb=new StringBuilder(); for(int i=0;i<a.length;i++){ if(i>0) sb.append(','); sb.append(a[i]); } return sb.toString();}
    private static String csv(String[] a){ if (a==null||a.length==0) return ""; StringBuilder sb=new StringBuilder(); for(int i=0;i<a.length;i++){ if(i>0) sb.append(','); sb.append(a[i]); } return sb.toString();}
    private static String csvLower(String[] a){ if (a==null||a.length==0) return ""; StringBuilder sb=new StringBuilder(); for(int i=0;i<a.length;i++){ if(i>0) sb.append(','); sb.append(a[i]==null? "" : a[i].toLowerCase()); } return sb.toString();}
}