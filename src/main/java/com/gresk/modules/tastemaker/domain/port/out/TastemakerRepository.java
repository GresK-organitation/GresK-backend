package com.gresk.modules.tastemaker.domain.port.out;

import com.gresk.modules.account.domain.model.AccountId;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.model.TastemakerStatus;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

public interface TastemakerRepository {
    TastemakerProfile save(TastemakerProfile profile);
    Optional<TastemakerProfile> findById(TastemakerId id);
    Optional<TastemakerProfile> findByAccountId(AccountId accountId);
    boolean existsByAccountId(AccountId accountId);
    List<TastemakerProfile> findByStatus(TastemakerStatus status, PageRequest pageRequest);
}
