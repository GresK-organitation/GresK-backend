package com.gresk.modules.finance.domain.model;

import com.gresk.modules.finance.domain.exception.CostLineNotFoundException;
import com.gresk.modules.finance.domain.exception.InvalidFinancialPlanException;
import com.gresk.modules.finance.domain.model.valueobject.BoxOffice;
import com.gresk.modules.finance.domain.model.valueobject.CostLine;
import com.gresk.modules.finance.domain.model.valueobject.CostLineId;
import com.gresk.modules.finance.domain.model.valueobject.EventCost;
import com.gresk.modules.finance.domain.model.valueobject.Percentages;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;

/** El presupuesto de un concierto. Uno por concierto. Si el concierto tiene producción con gastos apuntados, mandan esos gastos. */
@Getter
public final class EventFinancialPlan {

    private static final BigDecimal DEFAULT_DEVIATION_THRESHOLD = BigDecimal.TEN;

    private final EventFinancialPlanId id;
    private final PromoterId promoterId;
    private final EventId eventId;
    /** A partir de qué desviación se avisa en una factura de proveedor, en %. */
    private final BigDecimal deviationThresholdPercentage;
    /** En el orden en que se añadieron. */
    private List<CostLine> costLines;
    private final Instant createdAt;
    private Instant updatedAt;

    private EventFinancialPlan(EventFinancialPlanId id, PromoterId promoterId, EventId eventId, BigDecimal deviationThresholdPercentage,
                               List<CostLine> costLines, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.promoterId = promoterId;
        this.eventId = eventId;
        this.deviationThresholdPercentage = deviationThresholdPercentage;
        this.costLines = List.copyOf(costLines);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** @param deviationThresholdPercentage {@code null} para el 10 % */
    public static EventFinancialPlan create(PromoterId promoterId, EventId eventId, BigDecimal deviationThresholdPercentage) {
        BigDecimal threshold = deviationThresholdPercentage == null ? DEFAULT_DEVIATION_THRESHOLD : deviationThresholdPercentage;
        if (!Percentages.isValid(threshold)) throw new InvalidFinancialPlanException("El umbral de desviación tiene que estar entre 0 y 100.");
        Instant now = Instant.now();
        return new EventFinancialPlan(EventFinancialPlanId.generate(), promoterId, eventId, threshold, List.of(), now, now);
    }

    public static EventFinancialPlan reconstitute(EventFinancialPlanId id, PromoterId promoterId, EventId eventId, BigDecimal deviationThresholdPercentage,
                                                  List<CostLine> costLines, Instant createdAt, Instant updatedAt) {
        return new EventFinancialPlan(id, promoterId, eventId, deviationThresholdPercentage, costLines, createdAt, updatedAt);
    }

    public void addCostLine(CostLine line) {
        change(Stream.concat(costLines.stream(), Stream.of(line)).toList());
    }

    /** Sustituye la línea con el mismo id. */
    public void updateCostLine(CostLine changed) {
        costLine(changed.id());
        change(costLines.stream().map(line -> line.id().equals(changed.id()) ? changed : line).toList());
    }

    public void removeCostLine(CostLineId lineId) {
        costLine(lineId);
        change(costLines.stream().filter(line -> !line.id().equals(lineId)).toList());
    }

    /** @throws CostLineNotFoundException si no es de este presupuesto */
    public CostLine costLine(CostLineId lineId) {
        return costLines.stream().filter(line -> line.id().equals(lineId)).findFirst().orElseThrow(() -> new CostLineNotFoundException(lineId.value()));
    }

    /** Lo que cuesta el concierto con esa taquilla. */
    public List<EventCost> costs(BoxOffice boxOffice) {
        return costLines.stream().map(line -> line.resolve(boxOffice)).toList();
    }

    private void change(List<CostLine> changed) {
        costLines = changed;
        updatedAt = Instant.now();
    }
}
