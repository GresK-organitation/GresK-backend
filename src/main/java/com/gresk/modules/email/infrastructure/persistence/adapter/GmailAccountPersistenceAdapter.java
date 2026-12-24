package com.gresk.modules.email.infrastructure.persistence.adapter;

import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.port.out.GmailAccountRepository;
import com.gresk.modules.email.infrastructure.persistence.entity.GmailAccountEntity;
import com.gresk.modules.email.infrastructure.persistence.mapper.GmailAccountEntityMapper;
import com.gresk.modules.email.infrastructure.persistence.repository.GmailAccountJpaRepository;
import com.gresk.modules.email.infrastructure.adapter.gmail.GmailTokenCipher;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Los tokens OAuth se cifran (AES-256-GCM) justo antes de persistir y se
 * descifran al cargar: el dominio y los casos de uso trabajan en claro.
 */
@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GmailAccountPersistenceAdapter implements GmailAccountRepository {

    private final GmailAccountJpaRepository repo;
    private final GmailAccountEntityMapper        mapper;
    private final GmailTokenCipher          encryption;

    @Override
    @Transactional
    public GmailAccount save(GmailAccount token) {
        GmailAccountEntity entity = mapper.toEntity(token);
        entity.setAccessToken(encryption.encrypt(token.getAccessToken()));
        entity.setRefreshToken(encryption.encrypt(token.getRefreshToken()));
        repo.save(entity);
        return token;
    }

    @Override
    public Optional<GmailAccount> findByPromoterId(PromoterId promoterId) {
        return repo.findById(promoterId.value()).map(this::toDecryptedDomain);
    }

    @Override
    public Optional<GmailAccount> findByGmailAddress(String gmailAddress) {
        return repo.findByGmailAddress(gmailAddress).map(this::toDecryptedDomain);
    }

    @Override
    @Transactional
    public void deleteByPromoterId(PromoterId promoterId) {
        repo.deleteById(promoterId.value());
    }

    private GmailAccount toDecryptedDomain(GmailAccountEntity entity) {
        entity.setAccessToken(encryption.decrypt(entity.getAccessToken()));
        entity.setRefreshToken(encryption.decrypt(entity.getRefreshToken()));
        return mapper.toDomain(entity);
    }
}
