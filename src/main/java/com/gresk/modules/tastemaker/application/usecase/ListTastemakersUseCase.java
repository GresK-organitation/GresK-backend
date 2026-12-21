package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.shared.domain.PageQuery;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.model.TastemakerStatus;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Vista de administración: listar la cohorte por estado (VERIFIED por defecto). */
@Service
@RequiredArgsConstructor
public class ListTastemakersUseCase {

    private final TastemakerRepository tastemakerRepository;

    @Transactional(readOnly = true)
    public List<TastemakerProfile> execute(TastemakerStatus status, int page, int size) {
        return tastemakerRepository.findByStatus(status, PageQuery.of(page, size));
    }
}
