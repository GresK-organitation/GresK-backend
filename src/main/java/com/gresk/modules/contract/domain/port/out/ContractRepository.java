package com.gresk.modules.contract.domain.port.out;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.Counterparty;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContractRepository {

    Contract save(Contract contract);

    /** Vacío si no existe o es de otra promotora. */
    Optional<Contract> findByIdAndPromoter(ContractId id, PromoterId promoterId);

    /** Sin comprobar de quién es: solo para el enlace público. */
    Optional<Contract> findByShareToken(String token);

    /**
     * El último actualizado primero.
     *
     * @param status {@code null} para cualquiera
     * @param type   {@code null} para cualquiera
     */
    PageResult<Contract> findPage(PromoterId promoterId, ContractStatus status, ContractType type, PageQuery page);

    /** Una por artista y nombre, con los datos de su último contrato. La última usada primero. */
    PageResult<Counterparty> findCounterparties(PromoterId promoterId, PageQuery page);

    /** Los de esos eventos, de cualquier promotora y sin un orden concreto. */
    List<Contract> findByLinkedEvents(Collection<UUID> eventIds);

    /** El número más alto que ha usado la promotora ese año; 0 si ninguno. */
    int findLastNumber(PromoterId promoterId, int year);
}
