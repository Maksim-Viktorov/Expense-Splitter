package group19.getrich.controllers;

import group19.getrich.services.DatabaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import group19.getrich.services.DatabaseService;
import lombok.RequiredArgsConstructor;

//@RestController
//@RequestMapping("/api/db")
@RequiredArgsConstructor
public class DatabaseController {
/*
    private final DatabaseService db;

    // 1. Add user
    @PostMapping("/user")
    public ResponseEntity<String> addUser(@RequestParam String username) {
        db.addUser(username);
        return ResponseEntity.ok("User '" + username + "' added");
    }

    // 2. New session
    @PostMapping("/session")
    public ResponseEntity<Map<String, Long>> newSession(@RequestBody SessionRequest req) {
        Long id = db.newSession(
            req.username(),
            req.homeCurrency(),
            req.locationCurrency(),
            req.nicknames()
        );
        return ResponseEntity.ok(Map.of("id", id));
    }

    // 3. Add payment
    @PostMapping("/payment")
    public ResponseEntity<String> addPayment(@RequestBody PaymentRequest req) {
        db.addPayment(req.username(), req.nickname(), req.amount());
        return ResponseEntity.ok("Payment of " + req.amount() + " added to " + req.nickname());
    }

    // DTOs
    record SessionRequest(
        String username,
        String homeCurrency,
        String locationCurrency,
        List<String> nicknames
    ) {}

    record PaymentRequest(
        String username,
        String nickname,
        BigDecimal amount
    ) {}*/
}
