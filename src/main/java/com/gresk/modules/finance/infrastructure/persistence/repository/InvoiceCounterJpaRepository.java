package com.gresk.modules.finance.infrastructure.persistence.repository;

import com.gresk.modules.finance.domain.model.valueobject.InvoiceSeries;
import com.gresk.modules.finance.infrastructure.persistence.entity.InvoiceCounterEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface InvoiceCounterJpaRepository extends JpaRepository<InvoiceCounterEntity, InvoiceCounterEntity.Key> {

    /** Crea el contador a cero si es la primera factura de la serie. Si otra transacción lo está creando, la espera. */
    @Modifying
    @Query(value = "INSERT INTO invoice_counters (promoter_id, series, year) VALUES (:promoterId, :series, :year) ON CONFLICT DO NOTHING", nativeQuery = true)
    void createIfMissing(UUID promoterId, String series, int year);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    InvoiceCounterEntity findByPromoterIdAndSeriesAndYear(UUID promoterId, InvoiceSeries series, int year);
}
