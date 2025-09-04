package com.gaurav.warmAdDeliver.controller;

import com.gaurav.warmAdDeliver.service.BudgetFlushService;
import com.gaurav.warmAdDeliver.service.WarmupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private  WarmupService warm;

    @Autowired
    private  BudgetFlushService flusher;


    @PostMapping("/warm")
    public ResponseEntity<String> warmAll(@RequestParam(defaultValue = "1000") int fetchSize) {
        int n = warm.warmAllStreaming(fetchSize);
        return ResponseEntity.ok("Warmed " + n + " campaigns");
    }

    @PostMapping("/flush-budgets")
    public ResponseEntity<?> flushBudgets() {
        int n = flusher.flushOnce();
        return ResponseEntity.ok("{\"updated\":"+n+"}");
    }
}