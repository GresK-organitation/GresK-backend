package com.gresk.modules.contract.domain.port.out;

import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.model.ClauseTemplateId;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.Optional;

public interface ClauseTemplateRepository {

    ClauseTemplate save(ClauseTemplate template);

    /** La de sistema o la propia con ese id, activa o no. Vacío si no existe o es de otra promotora. */
    Optional<ClauseTemplate> findVisible(ClauseTemplateId id, PromoterId promoterId);

    /** Las de sistema activas para ese tipo, en el orden en que van en el contrato. */
    List<ClauseTemplate> findSystemByType(ContractType type);

    /**
     * Las propias activas y, si se pide un tipo, antes las de sistema. Con tipo, solo las que valen para él.
     *
     * @param type {@code null} para ver solo las propias, de cualquier tipo
     */
    PageResult<ClauseTemplate> findPage(PromoterId promoterId, ContractType type, PageQuery page);
}
