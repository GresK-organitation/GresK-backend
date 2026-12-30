package com.gresk.modules.musicdna.infrastructure.persistence.entity;

import com.gresk.modules.musicdna.domain.model.DnaDataSufficiency;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/** Las columnas de un cálculo del ADN musical, iguales en la tabla del actual y en la del histórico. */
@Embeddable
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MusicDnaSnapshot {

    @Column(name = "intensidad_score", nullable = false)
    private BigDecimal intensidadScore;

    @Column(name = "intensidad_label", nullable = false, length = 30)
    private String intensidadLabel;

    @Column(name = "diversidad_score", nullable = false)
    private BigDecimal diversidadScore;

    @Column(name = "diversidad_label", nullable = false, length = 30)
    private String diversidadLabel;

    @Column(name = "criticidad_score", nullable = false)
    private BigDecimal criticidadScore;

    @Column(name = "criticidad_label", nullable = false, length = 30)
    private String criticidadLabel;

    @Column(name = "localismo_score", nullable = false)
    private BigDecimal localismoScore;

    @Column(name = "localismo_label", nullable = false, length = 30)
    private String localismoLabel;

    @Column(name = "antiguedad_score", nullable = false)
    private BigDecimal antiguedadScore;

    @Column(name = "antiguedad_label", nullable = false, length = 30)
    private String antiguedadLabel;

    @Column(name = "autenticidad_score", nullable = false)
    private BigDecimal autenticidadScore;

    @Column(name = "autenticidad_label", nullable = false, length = 30)
    private String autenticidadLabel;

    @Column(name = "summary_phrase", nullable = false, length = 200)
    private String summaryPhrase;

    @Column(name = "calculated_at", nullable = false)
    private Instant calculatedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "data_sufficiency", nullable = false, length = 20)
    private DnaDataSufficiency dataSufficiency;
}
