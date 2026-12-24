package com.gresk.modules.contract.domain.model;

import com.gresk.modules.contract.domain.exception.SystemTemplateReadOnlyException;
import com.gresk.modules.contract.domain.model.valueobject.BlueprintContent;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Getter;

import java.time.Instant;

/** Una plantilla de contrato entera: tipo, cláusulas en orden y valores por defecto. Las de sistema no se tocan. */
@Getter
public final class ContractBlueprint {

    private final BlueprintId id;
    /** {@code null} en las de sistema. */
    private final PromoterId promoterId;
    private final Instant createdAt;
    private BlueprintContent content;
    private Instant updatedAt;

    private ContractBlueprint(BlueprintId id, PromoterId promoterId, BlueprintContent content, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.promoterId = promoterId;
        this.content = content;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static ContractBlueprint create(PromoterId promoterId, BlueprintContent content) {
        Instant now = Instant.now();
        return new ContractBlueprint(BlueprintId.generate(), promoterId, content, now, now);
    }

    public static ContractBlueprint reconstitute(BlueprintId id, PromoterId promoterId, BlueprintContent content, Instant createdAt,
                                                 Instant updatedAt) {
        return new ContractBlueprint(id, promoterId, content, createdAt, updatedAt);
    }

    public void change(BlueprintContent content) {
        requireEditable();
        this.content = content;
        this.updatedAt = Instant.now();
    }

    public boolean isSystem() {
        return promoterId == null;
    }

    public void requireEditable() {
        if (isSystem()) throw new SystemTemplateReadOnlyException();
    }
}
