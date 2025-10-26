package edu.nu.owaspapivulnlab.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * FIX API3-Excessive Data Exposure: DTO for account responses to prevent data leakage
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountDto {
    private Long id;
    private String iban;
    private Double balance;
    // FIX API3: Exclude ownerUserId to prevent information leakage
}