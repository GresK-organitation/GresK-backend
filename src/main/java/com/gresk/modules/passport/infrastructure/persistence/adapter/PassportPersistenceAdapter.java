package com.gresk.modules.passport.infrastructure.persistence.adapter;

import com.gresk.modules.passport.domain.model.DigitalPassport;
import com.gresk.modules.passport.domain.port.out.PassportRepository;
import com.gresk.modules.passport.infrastructure.persistence.entity.DigitalPassportEntity;
import com.gresk.modules.passport.infrastructure.persistence.mapper.PassportEntityMapper;
import com.gresk.modules.passport.infrastructure.persistence.repository.DigitalPassportJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PassportPersistenceAdapter implements PassportRepository {

    private final DigitalPassportJpaRepository jpa;
    private final PassportEntityMapper mapper;

    @Override
    public Optional<DigitalPassport> findByUser(UUID userId) {
        return jpa.findById(userId).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public void save(DigitalPassport passport) {
        DigitalPassportEntity changed = mapper.toEntity(passport);
        DigitalPassportEntity saved = jpa.findById(changed.getUserId()).orElse(changed);
        if (saved != changed) saved.update(changed);
        jpa.save(saved);
    }
}
