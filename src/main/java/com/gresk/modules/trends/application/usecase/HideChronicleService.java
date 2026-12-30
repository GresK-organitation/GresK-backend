package com.gresk.modules.trends.application.usecase;

import com.gresk.modules.trends.application.port.in.HideChronicleUseCase;
import com.gresk.modules.trends.domain.exception.ChronicleNotFoundException;
import com.gresk.modules.trends.domain.model.Chronicle;
import com.gresk.modules.trends.domain.model.ChronicleId;
import com.gresk.modules.trends.domain.port.out.ChronicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class HideChronicleService implements HideChronicleUseCase {

    private final ChronicleRepository chronicles;

    @Override
    public void execute(ChronicleId id) {
        Chronicle chronicle = chronicles.findById(id).orElseThrow(() -> new ChronicleNotFoundException(id));
        chronicle.hide();
        chronicles.save(chronicle);
    }
}
