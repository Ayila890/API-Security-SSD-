package edu.nu.owaspapivulnlab.service;

import org.springframework.stereotype.Service;
import edu.nu.owaspapivulnlab.dto.AccountDto;
import edu.nu.owaspapivulnlab.dto.TransferRequest;
import edu.nu.owaspapivulnlab.model.Account;
import edu.nu.owaspapivulnlab.model.AppUser;
import edu.nu.owaspapivulnlab.repo.AccountRepository;
import edu.nu.owaspapivulnlab.repo.AppUserRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * FIX API1-BOLA & API5-Function Level Authorization: Service for account operations with ownership controls
 */
@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final AppUserRepository userRepository;

    public AccountService(AccountRepository accountRepository, AppUserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    /**
     * FIX API1-BOLA: Get account balance with ownership check
     */
    public Optional<Double> getAccountBalance(Long accountId, String currentUsername) {
        AppUser currentUser = userRepository.findByUsername(currentUsername).orElse(null);
        if (currentUser == null) {
            return Optional.empty();
        }

        Optional<Account> account = accountRepository.findById(accountId);
        if (account.isPresent()) {
            // FIX API1-BOLA: Check ownership or admin privilege
            if (account.get().getOwnerUserId().equals(currentUser.getId()) || currentUser.isAdmin()) {
                return Optional.of(account.get().getBalance());
            }
        }
        return Optional.empty();
    }

    /**
     * FIX API1-BOLA & API10-Input Validation: Transfer funds with ownership check and validation
     */
    public Optional<String> transferFunds(Long accountId, TransferRequest request, String currentUsername) {
        AppUser currentUser = userRepository.findByUsername(currentUsername).orElse(null);
        if (currentUser == null) {
            return Optional.empty();
        }

        Optional<Account> account = accountRepository.findById(accountId);
        if (account.isPresent()) {
            Account acc = account.get();
            
            // FIX API1-BOLA: Check ownership
            if (!acc.getOwnerUserId().equals(currentUser.getId()) && !currentUser.isAdmin()) {
                return Optional.empty();
            }

            // FIX API10-Input Validation: Validate transfer amount
            if (request.getAmount() <= 0) {
                throw new IllegalArgumentException("Transfer amount must be positive");
            }
            
            // FIX API10: Validate sufficient balance
            if (acc.getBalance() < request.getAmount()) {
                throw new IllegalArgumentException("Insufficient balance");
            }

            // FIX API4: Set reasonable transfer limits
            if (request.getAmount() > 10000.0) {
                throw new IllegalArgumentException("Transfer amount exceeds limit of 10,000");
            }

            acc.setBalance(acc.getBalance() - request.getAmount());
            accountRepository.save(acc);
            
            return Optional.of("Transfer successful. Remaining balance: " + acc.getBalance());
        }
        return Optional.empty();
    }

    /**
     * FIX API1-BOLA: Get user's own accounts with proper filtering
     */
    public List<AccountDto> getUserAccounts(String currentUsername) {
        AppUser currentUser = userRepository.findByUsername(currentUsername).orElse(null);
        if (currentUser == null) {
            return List.of();
        }

        return accountRepository.findByOwnerUserId(currentUser.getId()).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    /**
     * FIX API3-Data Exposure: Convert entity to DTO to prevent data exposure
     */
    private AccountDto convertToDto(Account account) {
        return AccountDto.builder()
            .id(account.getId())
            .iban(account.getIban())
            .balance(account.getBalance())
            .build();
    }
}