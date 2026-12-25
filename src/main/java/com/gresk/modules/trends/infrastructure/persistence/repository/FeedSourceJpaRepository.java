package com.gresk.modules.trends.infrastructure.persistence.repository;

import com.gresk.modules.trends.domain.model.FeedSourceStatus;
import com.gresk.modules.trends.infrastructure.persistence.entity.FeedSourceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FeedSourceJpaRepository extends JpaRepository<FeedSourceEntity, UUID> {

    boolean existsByFeedUrl(String feedUrl);

    List<FeedSourceEntity> findByStatusOrderById(FeedSourceStatus status);
}
