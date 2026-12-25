package com.gresk.modules.account.infrastructure.config;

import com.gresk.modules.account.domain.service.PasswordPolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
public class AccountModuleConfig {

    @Bean
    PasswordPolicy passwordPolicy(@Value("classpath:security/common-passwords.txt") Resource common) throws IOException {
        return new PasswordPolicy(common.getContentAsString(StandardCharsets.UTF_8).lines()
                .map(String::strip)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .toList());
    }
}
