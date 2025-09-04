package com.gaurav.warmAdDeliver.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ServeService {

    private static final Logger log = LoggerFactory.getLogger(ServeService.class);
    private final ShortlistLuaService shortlist;

    public ServeService(ShortlistLuaService shortlist) {
        this.shortlist = shortlist;
    }

    public static final class ServeResult {
        private final int campaignId;
        private final long newRemaining;
        public ServeResult(int id, long rem){ this.campaignId=id; this.newRemaining=rem; }
        public int campaignId(){ return campaignId; }
        public long newRemaining(){ return newRemaining; }
    }

    public Optional<ServeResult> serve(int countryId, int languageId, int deviceId, int osId,
                                       Integer browserId, Integer iabId,
                                       String ip, String domain) {

        String zc = "z:c:" + countryId;
        String zl = "z:l:" + languageId;
        String zd = "z:d:" + deviceId;
        String zo = "z:o:" + osId;
        String rr = "rr:" + osId + ":" + deviceId + ":" + languageId + ":" + countryId;

        List<Object> res = shortlist.shortlistAndPick(
                zc, zl, zd, zo,
                rr, "campaign:budget:", "campaign:delta:",
                ip, domain,
                browserId == null ? null : String.valueOf(browserId),
                iabId == null ? null : String.valueOf(iabId)
        );

        // --- ALWAYS log one line with inputs + raw result so we can diagnose 204s
        log.info("shortlist call inputs zc={}, zl={}, zd={}, zo={}, rr={} | ip={} domain={} browserId={} iabId={} -> raw={}",
                zc, zl, zd, zo, rr, ip, domain, browserId, iabId, res);

        if (res == null || res.isEmpty()) {
            log.warn("shortlist returned empty/null -> 204 (likely empty intersection or script not loaded)");
            return Optional.empty();
        }
        int code = toInt(res.get(0));

        if (code <= 0) {
            // if you’re using the debug Lua that returns negative codes, map them here:
            String reason = switch (code) {
                case  0 -> "no candidate (empty inter / budget fail)";
                case -1 -> "browser not allowed";
                case -2 -> "IAB not allowed";
                case -3 -> "IP not allowed";
                case -4 -> "domain not allowed";
                case -5 -> "IP blocked";
                case -6 -> "domain blocked";
                case -7 -> "no budget hash";
                case -8 -> "insufficient budget";
                default -> "unknown";
            };
            log.warn("shortlist rejected with code={} ({}) -> 204", code, reason);
            return Optional.empty();
        }

        int id  = (res.size()>1 && res.get(1)!=null) ? toInt(res.get(1)) : -1;
        long nr = (res.size()>2 && res.get(2)!=null) ? toLong(res.get(2)) : -1L;

        if (id <= 0) {
            log.warn("shortlist success code but no id -> 204, raw={}", res);
            return Optional.empty();
        }

        log.info("shortlist ACCEPT id={} newRemaining={}", id, nr);
        return Optional.of(new ServeResult(id, nr));
    }

    private static int toInt(Object o){ if(o==null) return 0; if(o instanceof Number n) return n.intValue(); return Integer.parseInt(o.toString()); }
    private static long toLong(Object o){ if(o==null) return 0L; if(o instanceof Number n) return n.longValue(); return Long.parseLong(o.toString()); }
}