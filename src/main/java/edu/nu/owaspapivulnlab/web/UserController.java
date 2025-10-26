package edu.nu.owaspapivulnlab.web;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import edu.nu.owaspapivulnlab.dto.CreateUserRequest;
import edu.nu.owaspapivulnlab.dto.UserDto;
import edu.nu.owaspapivulnlab.model.AppUser;
import edu.nu.owaspapivulnlab.repo.AppUserRepository;
import edu.nu.owaspapivulnlab.service.UserService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final AppUserRepository users;
    // FIX API1-BOLA: Add service layer for proper authorization controls
    private final UserService userService;

    public UserController(AppUserRepository users, UserService userService) {
        this.users = users;
        this.userService = userService;
    }

    // FIX API1-BOLA: Implement ownership check and use DTOs to prevent data exposure
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id, Authentication auth) {
        if (auth == null) {
            return ResponseEntity.status(401).body("Authentication required");
        }
        
        Optional<UserDto> user = userService.getUserById(id, auth.getName());
        if (user.isPresent()) {
            return ResponseEntity.ok(user.get());
        } else {
            Map<String, String> error = new HashMap<>();
            error.put("error", "User not found or access denied");
            return ResponseEntity.status(404).body(error);
        }
    }

    // FIX API6-Mass Assignment: Use DTO to prevent mass assignment of role/isAdmin fields
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CreateUserRequest body) {
        try {
            // Check if username already exists
            if (users.findByUsername(body.getUsername()).isPresent()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Username already exists");
                return ResponseEntity.status(409).body(error);
            }
            
            UserDto user = userService.createUser(body);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "User creation failed");
            return ResponseEntity.status(400).body(error);
        }
    }

    // FIX API5-Function Level Authorization: Implement proper authorization for search functionality
    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam String q, Authentication auth) {
        if (auth == null) {
            return ResponseEntity.status(401).body("Authentication required");
        }
        
        List<UserDto> results = userService.searchUsers(q, auth.getName());
        return ResponseEntity.ok(results);
    }

    // FIX API5-Function Level Authorization: Use DTOs and implement role-based access control
    @GetMapping
    public ResponseEntity<?> list(Authentication auth) {
        if (auth == null) {
            return ResponseEntity.status(401).body("Authentication required");
        }
        
        List<UserDto> users = userService.getAllUsers(auth.getName());
        return ResponseEntity.ok(users);
    }

    // FIX API5-Function Level Authorization: Implement proper authorization - only admins can delete users
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Authentication auth) {
        if (auth == null) {
            return ResponseEntity.status(401).body("Authentication required");
        }
        
        boolean deleted = userService.deleteUser(id, auth.getName());
        if (deleted) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "deleted");
            return ResponseEntity.ok(response);
        } else {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Access denied or user not found");
            return ResponseEntity.status(403).body(error);
        }
    }
}
