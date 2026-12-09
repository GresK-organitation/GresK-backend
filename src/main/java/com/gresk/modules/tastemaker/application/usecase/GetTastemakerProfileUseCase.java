package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.domain.exception.TastemakerNotFoundException;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetTastemakerProfileUseCase {

    private final TastemakerRepository tastemakerRepository;

    @Transactional(readOnly = true)
    public TastemakerProfile execute(String tastemakerId) {
        return tastemakerRepository.findById(TastemakerId.of(tastemakerId))
                .orElseThrow(() -> new TastemakerNotFoundException("Tastemaker not found: " + tastemakerId));
    }
}
