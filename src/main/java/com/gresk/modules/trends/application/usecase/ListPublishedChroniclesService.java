package com.gresk.modules.trends.application.usecase;

import com.gresk.modules.trends.application.port.in.ListPublishedChroniclesUseCase;
import com.gresk.modules.trends.domain.model.Chronicle;
import com.gresk.modules.trends.domain.port.out.ChronicleRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListPublishedChroniclesService implements ListPublishedChroniclesUseCase {

    private final ChronicleRepository chronicles;

    @Override
    public PageResult<Chronicle> execute(PageQuery page) {
        return chronicles.findPublished(page);
    }
}
