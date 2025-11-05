package com.healthcare.service;

import com.healthcare.domain.Account;
import com.healthcare.dto.auth.AuthDtos;
import com.healthcare.repository.AccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(AccountRepository accountRepository,
                          PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Account signup(AuthDtos.SignupRequest req) {
        if (req.username == null || req.username.isBlank()) {
            throw new IllegalArgumentException("username is blank");
        }
        if (req.password == null || req.password.isBlank()) {
            throw new IllegalArgumentException("password is blank");
        }
        if (accountRepository.findByUsername(req.username).isPresent()) {
            throw new IllegalArgumentException("username already exists");
        }

        var acc = new Account();
        acc.setUsername(req.username);
        acc.setPassword(passwordEncoder.encode(req.password));
        // 기본 USER
        Account.Role role = Account.Role.USER;
        if (req.role != null && !req.role.isBlank()) {
            role = Account.Role.valueOf(req.role.toUpperCase());
        }
        acc.setRole(role);

        return accountRepository.save(acc);
    }

    @Transactional(readOnly = true)
    public Account login(AuthDtos.LoginRequest req) {
        var acc = accountRepository.findByUsername(req.username)
                .orElseThrow(() -> new IllegalArgumentException("invalid credentials"));

        if (!passwordEncoder.matches(req.password, acc.getPassword())) {
            throw new IllegalArgumentException("invalid credentials");
        }
        return acc;
    }
}
