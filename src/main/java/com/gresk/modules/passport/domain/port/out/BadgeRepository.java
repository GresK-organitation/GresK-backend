package com.gresk.modules.passport.domain.port.out;

import com.gresk.modules.passport.domain.model.CulturalBadge;

import java.util.List;
import java.util.UUID;

/** Las insignias ganadas. */
public interface BadgeRepository {

    /** No hace nada si ya tenía esa insignia. */
    void saveIfAbsent(CulturalBadge badge);

    /** La última ganada primero. */
    List<CulturalBadge> findByUser(UUID userId);
}
