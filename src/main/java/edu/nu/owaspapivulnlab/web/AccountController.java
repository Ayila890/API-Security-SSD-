package edu.nu.owaspapivulnlab.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import edu.nu.owaspapivulnlab.dto.AccountDto;
import edu.nu.owaspapivulnlab.dto.TransferRequest;
import edu.nu.owaspapivulnlab.model.Account;
import edu.nu.owaspapivulnlab.model.AppUser;
import edu.nu.owaspapivulnlab.repo.AccountRepository;
import edu.nu.owaspapivulnlab.repo.AppUserRepository;
import edu.nu.owaspapivulnlab.service.AccountService;
import edu.nu.owaspapivulnlab.service.RateLimitingService;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountRepository accounts;
    private final AppUserRepository users;
    // FIX API1-BOLA: Add service layer for proper authorization controls
    private final AccountService accountService;
    private final RateLimitingService rateLimitingService;

    public AccountController(AccountRepository accounts, AppUserRepository users, 
                           AccountService accountService, RateLimitingService rateLimitingService) {
        this.accounts = accounts;
        this.users = users;
        this.accountService = accountService;
        this.rateLimitingService = rateLimitingService;
    }

    // FIX API1-BOLA: Implement ownership check and proper authentication
    @GetMapping("/{id}/balance")
    public ResponseEntity<?> balance(@PathVariable Long id, Authentication auth) {
        if (auth == null) {
            return ResponseEntity.status(401).body("Authentication required");
        }

        Optional<Double> balance = accountService.getAccountBalance(id, auth.getName());
        if (balance.isPresent()) {
            return ResponseEntity.ok(balance.get());
        } else {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Account not found or access denied");
            return ResponseEntity.status(404).body(error);
        }
    }

    // FIX API1-BOLA & API10-Input Validation: Add ownership check, rate limiting, and validation
    @PostMapping("/{id}/transfer")
    public ResponseEntity<?> transfer(@PathVariable Long id, @Valid @RequestBody TransferRequest request, 
                                    Authentication auth, HttpServletRequest httpRequest) {
        if (auth == null) {
            return ResponseEntity.status(401).body("Authentication required");
        }

        // FIX API4: Implement rate limiting for transfer operations
        String clientIP = getClientIP(httpRequest);
        if (!rateLimitingService.isAllowed(clientIP + ":" + auth.getName(), "transfer")) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Rate limit exceeded. Please try again later.");
            return ResponseEntity.status(429).body(error);
        }

        try {
            Optional<String> result = accountService.transferFunds(id, request, auth.getName());
            if (result.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("status", "success");
                response.put("message", result.get());
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Account not found or access denied");
                return ResponseEntity.status(404).body(error);
            }
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(400).body(error);
        }
    }

    // FIX API3-Data Exposure: Use DTOs and proper authentication
    @GetMapping("/mine")
    public ResponseEntity<?> mine(Authentication auth) {
        if (auth == null) {
            return ResponseEntity.status(401).body("Authentication required");
        }

        List<AccountDto> userAccounts = accountService.getUserAccounts(auth.getName());
        return ResponseEntity.ok(userAccounts);
    }

    // FIX API4: Helper method to get client IP for rate limiting
    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }
}
