package com.gresk.modules.contract.infrastructure.persistence.mapper;

import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.model.ClauseTemplateId;
import com.gresk.modules.contract.domain.model.valueobject.ClauseContent;
import com.gresk.modules.contract.infrastructure.persistence.entity.ClauseTemplateEntity;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ClauseTemplateEntityMapper {

    public ClauseTemplate toDomain(ClauseTemplateEntity entity) {
        ClauseContent content = new ClauseContent(entity.getCategory(), entity.getTitle(), entity.getContentTemplate(),
                entity.getApplicableTypes(), entity.getJurisdictionScope());
        return ClauseTemplate.reconstitute(new ClauseTemplateId(entity.getId()),
                entity.getPromoterId() == null ? null : PromoterId.of(entity.getPromoterId()), entity.getCode(), content,
                entity.getRevision(), entity.isActive());
    }

    public ClauseTemplateEntity toEntity(ClauseTemplate template) {
        ClauseContent content = template.getContent();
        Instant now = Instant.now();
        return ClauseTemplateEntity.builder()
                .id(template.getId().value())
                .promoterId(template.isSystem() ? null : template.getPromoterId().value())
                .systemDefault(template.isSystem())
                .code(template.getCode())
                .category(content.category())
                .title(content.title())
                .contentTemplate(content.text())
                .applicableTypes(content.applicableTypes())
                .jurisdictionScope(content.jurisdictionScope())
                .revision(template.getRevision())
                .active(template.isActive())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }
}
