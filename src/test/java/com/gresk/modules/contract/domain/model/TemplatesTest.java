package com.gresk.modules.contract.domain.model;

import com.gresk.modules.contract.domain.exception.SystemTemplateReadOnlyException;
import com.gresk.modules.contract.domain.model.valueobject.BlueprintClause;
import com.gresk.modules.contract.domain.model.valueobject.BlueprintContent;
import com.gresk.modules.contract.domain.model.valueobject.ClauseCategory;
import com.gresk.modules.contract.domain.model.valueobject.ClauseContent;
import com.gresk.modules.contract.domain.model.valueobject.PaymentTerm;
import com.gresk.shared.domain.id.PromoterId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Cláusulas del catálogo y plantillas de contrato: las de sistema no se tocan. */
class TemplatesTest {

    private static final PromoterId PROMOTER = PromoterId.of(UUID.randomUUID());
    private static final ClauseContent CLAUSE = new ClauseContent(ClauseCategory.CUSTOM, "Mía", "Texto", List.of(ContractType.PERFORMANCE), " ");
    private static final BlueprintContent BLUEPRINT = new BlueprintContent(ContractType.PERFORMANCE, " Sala ", null, null, " ", null);

    @Test
    void unaClausulaPropia_seRevisaYSeRetira() {
        ClauseTemplate clause = ClauseTemplate.create(PROMOTER, CLAUSE);
        assertThat(clause.getCode()).isEqualTo("CUSTOM-" + clause.getId().value());
        assertThat(clause.getContent().jurisdictionScope()).isEqualTo("ANY");
        ClauseContent french = new ClauseContent(ClauseCategory.PAYMENT, "B", "Otro", null, " FR ");
        clause.revise(french);
        assertThat(clause.getContent()).isEqualTo(new ClauseContent(ClauseCategory.PAYMENT, "B", "Otro", List.of(), "FR"));
        assertThat(clause.getRevision()).isEqualTo(2);
        clause.deactivate();
        assertThat(clause.isActive()).isFalse();
    }

    @Test
    void unaPlantillaPropia_seCambia() {
        ContractBlueprint blueprint = ContractBlueprint.create(PROMOTER, BLUEPRINT);
        assertThat(blueprint.getContent()).isEqualTo(new BlueprintContent(ContractType.PERFORMANCE, "Sala", List.of(), List.of(), null, null));
        BlueprintContent other = new BlueprintContent(ContractType.TICKETING, "Otra", List.of(new BlueprintClause("A", "b")),
                List.of(new PaymentTerm(BigDecimal.TEN, "P", "T", false)), " Madrid ", null);
        blueprint.change(other);
        assertThat(blueprint.getContent().jurisdiction()).isEqualTo("Madrid");
        assertThat(blueprint.isSystem()).isFalse();
    }

    @Test
    void lasDeSistema_noSeTocan() {
        ClauseTemplate clause = ClauseTemplate.reconstitute(ClauseTemplateId.generate(), null, "SYS-01", CLAUSE, 1, true);
        ContractBlueprint blueprint = ContractBlueprint.reconstitute(BlueprintId.generate(), null, BLUEPRINT, Instant.EPOCH, Instant.EPOCH);
        assertThat(List.<Runnable>of(() -> clause.revise(CLAUSE), clause::deactivate, () -> blueprint.change(BLUEPRINT), blueprint::requireEditable))
                .allSatisfy(change -> assertThatThrownBy(change::run).isInstanceOf(SystemTemplateReadOnlyException.class));
        assertThat(clause.getRevision()).isEqualTo(1);
    }
}
