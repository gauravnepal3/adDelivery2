package com.gaurav.warmAdDeliver.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;

@Service
public class WarmupService {

    private final JdbcTemplate jdbc;
    private final BulkIndexService bulkIndex;

    public WarmupService(JdbcTemplate jdbc, BulkIndexService bulkIndex) {
        this.jdbc = jdbc;
        this.bulkIndex = bulkIndex;
    }

    /**
     * Stream all campaigns with server-side cursor and index each with one Redis Lua eval.
     * No large buffers, no huge pipelines, no OOM.
     */
    @Transactional(readOnly = true)
    public int warmAllStreaming(int fetchSize) {
        jdbc.setFetchSize(fetchSize); // server-side cursor: autoCommit=false (via @Transactional) + fetchSize>0

        // replace COALESCE for browser_ids and remove all int2/smallint usage
        final String sql = """
  SELECT c.campaign_id,
         (c.bidding_rate*100)::bigint     AS bid_cents,
         (c.remaining_budget*100)::bigint AS rem_cents,
         t.country_ids, t.language_ids, t.device_ids, t.os_ids,
         COALESCE(t.browser_ids, '{}'::int[]) AS browser_ids,
         COALESCE(t.iab_ids, '{}'::int[])     AS iab_ids,
         COALESCE((SELECT array_agg(ip)     FROM campaign_ip_allow     ia WHERE ia.campaign_id=c.campaign_id), '{}') AS ip_allow,
         COALESCE((SELECT array_agg(ip)     FROM campaign_ip_block     ib WHERE ib.campaign_id=c.campaign_id), '{}') AS ip_block,
         COALESCE((SELECT array_agg(domain) FROM campaign_domain_allow da WHERE da.campaign_id=c.campaign_id), '{}') AS dom_allow,
         COALESCE((SELECT array_agg(domain) FROM campaign_domain_block db WHERE db.campaign_id=c.campaign_id), '{}') AS dom_block
  FROM campaign c
  JOIN campaign_targeting t ON t.campaign_id = c.campaign_id
  ORDER BY c.campaign_id
""";

        final int[] processed = {0};

        jdbc.query(sql, (RowCallbackHandler) rs -> {
            int id = rs.getInt("campaign_id");
            long bid = rs.getLong("bid_cents");
            long rem = rs.getLong("rem_cents");

            int[]  c   = toIntArray(rs, "country_ids");
            int[]  l   = toIntArray(rs, "language_ids");
            int[]  d   = toIntArray(rs, "device_ids");
            int[]  o   = toIntArray(rs, "os_ids");
            int[]  br  = toIntArray(rs, "browser_ids");   // << int[] now
            int[]  iab = toIntArray(rs, "iab_ids");

            String[] ipa = toStringArray(rs, "ip_allow");
            String[] ipb = toStringArray(rs, "ip_block");
            String[] dma = lower(toStringArray(rs, "dom_allow"));
            String[] dmb = lower(toStringArray(rs, "dom_block"));

            bulkIndex.indexOne(id, bid, rem, c, l, d, o, br, iab, ipa, ipb, dma, dmb);

            processed[0]++;
        });

        return processed[0];
    }

    // --- helpers (always free SQL arrays to keep driver memory flat) ---
    private static int[] toIntArray(ResultSet rs, String col) throws SQLException {
        Array a = rs.getArray(col);
        try {
            if (a == null) return new int[0];
            Integer[] obj = (Integer[]) a.getArray();
            int[] x = new int[obj.length]; for (int i=0;i<obj.length;i++) x[i]=obj[i];
            return x;
        } finally { if (a != null) a.free(); }
    }
    private static short[] toShortArray(ResultSet rs, String col) throws SQLException {
        Array a = rs.getArray(col);
        try {
            if (a == null) return new short[0];
            Short[] obj = (Short[]) a.getArray();
            short[] x = new short[obj.length]; for (int i=0;i<obj.length;i++) x[i]=obj[i];
            return x;
        } finally { if (a != null) a.free(); }
    }
    private static String[] toStringArray(ResultSet rs, String col) throws SQLException {
        Array a = rs.getArray(col);
        try {
            if (a == null) return new String[0];
            return (String[]) a.getArray();
        } finally { if (a != null) a.free(); }
    }
    private static String[] lower(String[] in) {
        for (int i=0;i<in.length;i++) if (in[i]!=null) in[i]=in[i].toLowerCase();
        return in;
    }
}