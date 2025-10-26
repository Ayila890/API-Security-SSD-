package edu.nu.owaspapivulnlab.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * FIX API3-Excessive Data Exposure: DTO to prevent exposure of sensitive user data
 * This ensures sensitive fields like passwords, roles, admin flags are never returned
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {
    private Long id;
    private String username;
    private String email;
    // FIX API3: Deliberately exclude password, role, and isAdmin fields from response
}