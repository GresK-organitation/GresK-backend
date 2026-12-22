package com.gresk.modules.account.infrastructure.adapter.security;

import com.gresk.modules.account.domain.port.out.PasswordHasherPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class BcryptPasswordHasher implements PasswordHasherPort {

    private final PasswordEncoder passwordEncoder;
    private final String nobodysHash;

    public BcryptPasswordHasher(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
        this.nobodysHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Override
    public String hash(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, String hashedPassword) {
        return passwordEncoder.matches(rawPassword, hashedPassword);
    }

    @Override
    public void simulateMatch(String rawPassword) {
        passwordEncoder.matches(rawPassword, nobodysHash);
    }

    @Override
    public boolean needsRehash(String hashedPassword) {
        return passwordEncoder.upgradeEncoding(hashedPassword);
    }
}
