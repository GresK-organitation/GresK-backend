package com.gresk.modules.logistics.infrastructure.persistence.repository;

import com.gresk.modules.logistics.infrastructure.persistence.entity.TravelPartyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface TravelPartyJpaRepository extends JpaRepository<TravelPartyEntity, UUID> {

    Optional<TravelPartyEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    Optional<TravelPartyEntity> findByTourIdAndPromoterId(UUID tourId, UUID promoterId);

    @Modifying(clearAutomatically = true)
    @Query(nativeQuery = true, value = """
            DELETE FROM travel_party_member_needs
            WHERE member_id IN (SELECT m.id FROM travel_party_members m
                                JOIN travel_parties p ON p.id = m.travel_party_id
                                JOIN tours t ON t.id = p.tour_id
                                WHERE t.end_date <= :date)""")
    int deleteNeedsOfToursEndedBy(@Param("date") LocalDate date);
}
