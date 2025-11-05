package com.healthcare.security;

import com.healthcare.domain.Account;
import com.healthcare.repository.AccountRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Profile("prod")
@Component
public class SecurityUtil {

    public Long getCurrentAccountId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated())
            throw new IllegalStateException("Unauthenticated");
        // Principal을 AccountId로 저장해놨다고 가정. 다르면 캐스팅/파싱 로직 조정
        Object principal = auth.getPrincipal();
        if (principal instanceof Long id) return id;
        if (principal instanceof String s) return Long.valueOf(s);
        throw new IllegalStateException("Cannot resolve accountId from principal");
    }

    public Set<String> getCurrentRoles() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return Set.of();
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)     // "ROLE_USER"
                .map(r -> r.startsWith("ROLE_") ? r.substring(5) : r)
                .collect(Collectors.toSet());
    }

    private final AccountRepository accountRepository;

    public SecurityUtil(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    /** 로그인한 username (없으면 예외) */
    public String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) throw new IllegalStateException("unauthenticated");
        return auth.getName();
    }

    /** 로그인한 Account (없으면 예외) */
    public Account currentAccount() {
        String username = currentUsername();
        return accountRepository.findByUsername(username).orElseThrow();
    }

    /** 로그인한 accountId */
    public Long currentAccountId() {
        return currentAccount().getId();
    }

    /** 현재 Role 문자열 (USER/TRAINER/ADMIN) */
    public String currentRole() {
        return currentAccount().getRole().name();
    }
}
