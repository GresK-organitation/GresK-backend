package com.gresk.modules.tastemaker.domain.port.out;

import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.model.TastemakerStatus;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.AccountId;

import java.util.Optional;

/** Los perfiles de los creadores. */
public interface TastemakerRepository {

    TastemakerProfile save(TastemakerProfile tastemaker);

    Optional<TastemakerProfile> findById(TastemakerId id);

    Optional<TastemakerProfile> findByAccount(AccountId accountId);

    /** El más nuevo primero. */
    PageResult<TastemakerProfile> findByStatus(TastemakerStatus status, PageQuery page);
}
