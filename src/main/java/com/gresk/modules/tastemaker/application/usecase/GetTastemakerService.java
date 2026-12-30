package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.application.port.in.GetTastemakerUseCase;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetTastemakerService implements GetTastemakerUseCase {

    private final TastemakerAccess access;

    @Override
    public TastemakerProfile execute(UUID tastemakerId) {
        return access.find(tastemakerId);
    }
}
