package com.healthcare.config;

import com.healthcare.repository.AccountRepository;
import com.healthcare.security.SecurityUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppBeans {

    @Bean
    public SecurityUtil securityUtil(AccountRepository accountRepository) {
        // 기존 SecurityUtil 생성자 그대로 사용
        return new SecurityUtil(accountRepository);
    }
}
