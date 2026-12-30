package com.gresk.modules.supplier.application.usecase;

import com.gresk.modules.supplier.application.command.RegisterSupplierCommand;
import com.gresk.modules.supplier.application.port.in.RegisterSupplierUseCase;
import com.gresk.modules.supplier.domain.model.Supplier;
import com.gresk.modules.supplier.domain.port.out.SupplierRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RegisterSupplierService implements RegisterSupplierUseCase {

    private final SupplierRepository suppliers;

    @Override
    public Supplier execute(UUID promoterId, RegisterSupplierCommand command) {
        return suppliers.save(Supplier.create(PromoterId.of(promoterId), command.name(), command.specialties(), command.contact(), command.serviceCity()));
    }
}
