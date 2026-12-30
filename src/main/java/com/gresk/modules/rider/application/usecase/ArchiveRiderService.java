package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.application.port.in.ArchiveRiderUseCase;
import com.gresk.modules.rider.domain.model.Rider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ArchiveRiderService implements ArchiveRiderUseCase {

    private final OwnedRiders ownedRiders;

    @Override
    public Rider execute(UUID riderId, UUID promoterId, boolean archived) {
        return ownedRiders.change(riderId, promoterId, rider -> rider.setArchived(archived));
    }
}
