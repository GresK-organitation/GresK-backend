package com.gresk.modules.contract.domain.port.out;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContractRepositoryPort {
    Contract                save(Contract contract);
    Optional<Contract>      findById(ContractId id);
    Optional<Contract>      findByShareToken(String token);
    List<Contract>          findByPromoterId(PromoterId promoterId);
    List<Contract>          findByPromoterIdAndStatus(PromoterId promoterId, ContractStatus status);
    List<Contract>          findByPromoterIdAndType(PromoterId promoterId, ContractType type);
    List<Contract>          findByLinkedEventIds(Collection<UUID> eventIds);
    ContractStats           statsForPromoter(PromoterId promoterId);
    int                     countByPromoterIdForYear(PromoterId promoterId, int year);
}
