package com.gaurav.warmAdDeliver.controller;

import com.gaurav.warmAdDeliver.dto.ServeResponseDto;
import com.gaurav.warmAdDeliver.service.DimensionRegistry;
import com.gaurav.warmAdDeliver.service.ServeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1")
public class ServeController {

    private final ServeService serveService;
    private final DimensionRegistry dims;

    public ServeController(ServeService serveService, DimensionRegistry dims) {
        this.serveService = serveService;
        this.dims = dims;
    }
    // in ServeController
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> badRequest(IllegalArgumentException ex){
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
    @GetMapping("/serve")
    public ResponseEntity<?> serve(@RequestParam String country,
                                   @RequestParam String language,
                                   @RequestParam String device,
                                   @RequestParam String os,
                                   @RequestParam(required = false) String browser,
                                   @RequestParam(required = false) String iab,
                                   @RequestParam(required = false) String domain,
                                   @RequestParam(required = false) String ip,
                                   HttpServletRequest req) {

        String clientIp = (ip == null || ip.isBlank()) ? clientIp(req) : ip.trim();
        String host = (domain == null || domain.isBlank())
                ? extractHost(req.getHeader("X-Domain"), req.getHeader("Origin"), req.getHeader("Referer"))
                : domain.trim().toLowerCase();

        int cid = dims.countryId(country);
        int lid = dims.languageId(language);
        int did = dims.deviceId(device);
        int oid = dims.osId(os);
        Integer browserId = dims.browserIdNullable(browser);
        Integer iabId = dims.iabIdNullable(iab);

        Optional<ServeService.ServeResult> res =
                serveService.serve(cid, lid, did, oid, browserId, iabId, clientIp, host);

        return res.<ResponseEntity<?>>map(r -> ResponseEntity.ok(new ServeResponseDto(r.campaignId(), r.newRemaining())))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    private static String clientIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            int comma = xff.indexOf(',');
            return (comma >= 0) ? xff.substring(0, comma).trim() : xff.trim();
        }
        return req.getRemoteAddr();
    }
    private static String extractHost(String xDomain, String origin, String referer) {
        if (xDomain != null && !xDomain.isBlank()) return xDomain.trim().toLowerCase();
        String src = (origin != null && !origin.isBlank()) ? origin : referer;
        if (src == null || src.isBlank()) return null;
        try { return new URI(src).getHost(); } catch (URISyntaxException e) { return src; }
    }

}