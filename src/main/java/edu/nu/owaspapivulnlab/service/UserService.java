package edu.nu.owaspapivulnlab.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import edu.nu.owaspapivulnlab.dto.UserDto;
import edu.nu.owaspapivulnlab.model.AppUser;
import edu.nu.owaspapivulnlab.repo.AppUserRepository;

import java.util.Optional;

/**
 * FIX API1-BOLA: Service layer to handle user operations with proper ownership controls
 * Implements authorization checks to ensure users can only access their own data
 */
@Service
public class UserService {
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * FIX API2-Broken Authentication: Authenticate user with BCrypt password verification
     */
    public Optional<AppUser> authenticateUser(String username, String password) {
        Optional<AppUser> user = userRepository.findByUsername(username);
        if (user.isPresent() && passwordEncoder.matches(password, user.get().getPassword())) {
            return user;
        }
        return Optional.empty();
    }

    /**
     * FIX API1-BOLA: Get user by ID with ownership check
     * Users can only access their own data or admins can access any user data
     */
    public Optional<UserDto> getUserById(Long id, String currentUsername) {
        Optional<AppUser> user = userRepository.findById(id);
        if (user.isPresent()) {
            // FIX API1-BOLA: Only allow users to access their own data or admins to access any
            AppUser currentUser = userRepository.findByUsername(currentUsername).orElse(null);
            if (currentUser != null && 
                (user.get().getUsername().equals(currentUsername) || currentUser.isAdmin())) {
                return Optional.of(convertToDto(user.get()));
            }
        }
        return Optional.empty();
    }

    /**
     * FIX API6-Mass Assignment: Create user with server-side role assignment
     */
    public UserDto createUser(CreateUserRequest request) {
        // FIX API6: Hash password and set default role server-side
        AppUser user = AppUser.builder()
            .username(request.getUsername())
            .password(passwordEncoder.encode(request.getPassword()))
            .email(request.getEmail())
            .role("USER") // FIX API6: Always set default role server-side
            .isAdmin(false) // FIX API6: Always set default admin flag server-side
            .build();
        
        AppUser saved = userRepository.save(user);
        return convertToDto(saved);
    }

    /**
     * FIX API5-Function Level Authorization: List users with role-based access control
     */
    public List<UserDto> getAllUsers(String currentUsername) {
        AppUser currentUser = userRepository.findByUsername(currentUsername).orElse(null);
        if (currentUser != null && currentUser.isAdmin()) {
            return userRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(java.util.stream.Collectors.toList());
        }
        return List.of(); // Non-admin users can't list all users
    }

    /**
     * FIX API5-Function Level Authorization: Search users with role-based access control
     */
    public List<UserDto> searchUsers(String query, String currentUsername) {
        AppUser currentUser = userRepository.findByUsername(currentUsername).orElse(null);
        if (currentUser != null && currentUser.isAdmin()) {
            return userRepository.search(query).stream()
                .map(this::convertToDto)
                .collect(java.util.stream.Collectors.toList());
        }
        return List.of(); // Non-admin users can't search users
    }

    /**
     * FIX API5-Function Level Authorization: Delete user with proper authorization
     */
    public boolean deleteUser(Long id, String currentUsername) {
        AppUser currentUser = userRepository.findByUsername(currentUsername).orElse(null);
        if (currentUser != null && currentUser.isAdmin()) {
            userRepository.deleteById(id);
            return true;
        }
        return false; // Only admins can delete users
    }

    /**
     * FIX API3-Excessive Data Exposure: Convert entity to DTO to prevent data exposure
     */
    private UserDto convertToDto(AppUser user) {
        return UserDto.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .build();
    }
}