package com.gresk.modules.contract.domain.model;

import com.gresk.modules.contract.domain.exception.SystemTemplateReadOnlyException;
import com.gresk.modules.contract.domain.model.valueobject.ClauseContent;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Getter;

/**
 * Una cláusula del catálogo. Al usarla se copia en el contrato: cambiarla después no altera los que ya existen. Las de sistema son
 * de todas las promotoras y no se tocan.
 */
@Getter
public final class ClauseTemplate {

    private final ClauseTemplateId id;
    /** {@code null} en las de sistema. */
    private final PromoterId promoterId;
    private final String code;
    private ClauseContent content;
    /** Sube con cada revisión. */
    private int revision;
    private boolean active;

    private ClauseTemplate(ClauseTemplateId id, PromoterId promoterId, String code, ClauseContent content, int revision, boolean active) {
        this.id = id;
        this.promoterId = promoterId;
        this.code = code;
        this.content = content;
        this.revision = revision;
        this.active = active;
    }

    public static ClauseTemplate create(PromoterId promoterId, ClauseContent content) {
        ClauseTemplateId id = ClauseTemplateId.generate();
        return new ClauseTemplate(id, promoterId, "CUSTOM-" + id.value(), content, 1, true);
    }

    public static ClauseTemplate reconstitute(ClauseTemplateId id, PromoterId promoterId, String code, ClauseContent content,
                                              int revision, boolean active) {
        return new ClauseTemplate(id, promoterId, code, content, revision, active);
    }

    public void revise(ClauseContent content) {
        requireEditable();
        this.content = content;
        this.revision++;
    }

    /** Deja de ofrecerse, sin borrarse. */
    public void deactivate() {
        requireEditable();
        this.active = false;
    }

    public boolean isSystem() {
        return promoterId == null;
    }

    private void requireEditable() {
        if (isSystem()) throw new SystemTemplateReadOnlyException();
    }
}
