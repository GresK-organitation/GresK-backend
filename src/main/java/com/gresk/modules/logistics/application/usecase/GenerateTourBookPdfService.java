package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.GenerateTourBookPdfUseCase;
import com.gresk.modules.logistics.application.port.in.GenerateTourBookUseCase;
import com.gresk.modules.logistics.domain.port.out.TourBookPdfPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

/** Sin transacción propia: pintar el PDF no debe retener una conexión. */
@Service
@RequiredArgsConstructor
public class GenerateTourBookPdfService implements GenerateTourBookPdfUseCase {

    private final GenerateTourBookUseCase tourBook;
    private final TourBookPdfPort pdf;

    @Override
    public byte[] execute(UUID tourId, UUID promoterId) {
        return pdf.render(tourBook.execute(tourId, promoterId));
    }
}
