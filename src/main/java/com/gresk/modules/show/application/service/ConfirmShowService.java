package com.gresk.modules.show.application.service;

import com.gresk.modules.show.application.port.in.ConfirmShowUseCase;
import com.gresk.modules.show.domain.exception.IncompleteShowException;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.ShowLogEntry;
import com.gresk.modules.show.domain.model.ShowStatus;
import com.gresk.modules.show.domain.port.out.ShowLogRepositoryPort;
import com.gresk.modules.show.domain.port.out.ShowRepositoryPort;
import com.gresk.modules.show.domain.port.out.VenueTechnicalFileQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ConfirmShowService implements ConfirmShowUseCase {

    private final ShowRepositoryPort showRepository;
    private final ShowLogRepositoryPort showLogRepository;
    private final VenueTechnicalFileQueryPort venueTechnicalFile;

    @Override
    public Show execute(String showId, String promoterId) {
        Show show = ShowLookup.findOwned(showRepository, showId, promoterId);
        // Un show solo se confirma sobre una sala cuya ficha técnica (aforo, curfew, licencias) ha revisado Gresk.
        if (show.getVenueBooking() != null && !venueTechnicalFile.isVerified(show.getVenueBooking().venueId().value())) {
            throw new IncompleteShowException(
                    "Para confirmar, el equipo de Gresk tiene que verificar antes la ficha técnica del recinto");
        }
        ShowStatus from = show.getStatus();
        show.confirm();
        Show saved = showRepository.save(show);
        showLogRepository.save(ShowLogEntry.statusChange(saved.getId(), promoterId, from, saved.getStatus()));
        return saved;
    }
}
