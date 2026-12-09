package com.gresk.modules.passport.infrastructure.persistence.adapter;

import com.gresk.modules.passport.domain.model.DigitalPassport;
import com.gresk.modules.passport.domain.port.out.PassportRepositoryPort;
import com.gresk.modules.passport.infrastructure.persistence.mapper.PassportMapper;
import com.gresk.modules.passport.infrastructure.persistence.repository.DigitalPassportJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaPassportRepositoryAdapter implements PassportRepositoryPort {

    private final DigitalPassportJpaRepository repo;
    private final PassportMapper mapper;

    @Override
    public Optional<DigitalPassport> findByUserId(UUID userId) {
        return repo.findById(userId).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public void save(DigitalPassport passport) {
        repo.save(mapper.toEntity(passport));
    }
}
