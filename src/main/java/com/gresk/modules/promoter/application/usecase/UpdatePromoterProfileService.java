package com.gresk.modules.promoter.application.usecase;

import com.gresk.modules.promoter.application.command.UpdatePromoterProfileCommand;
import com.gresk.modules.promoter.application.port.in.UpdatePromoterProfileUseCase;
import com.gresk.modules.promoter.domain.model.Promoter;
import com.gresk.modules.promoter.domain.port.out.PromoterRepository;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.valueobject.Address;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Description;
import com.gresk.shared.domain.valueobject.Name;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdatePromoterProfileService implements UpdatePromoterProfileUseCase {

    private final ActivePromoters activePromoters;
    private final PromoterRepository promoters;

    @Override
    @Transactional
    public void execute(UUID promoterId, UpdatePromoterProfileCommand command) {
        Promoter promoter = activePromoters.get(promoterId);
        promoter.updateProfile(Name.of(command.name()), new Address(command.street(), City.of(command.city()), command.country()),
                Description.of(command.description()));
        if (command.musicalGenres() != null) promoter.replaceGenres(MusicGenre.parseAll(command.musicalGenres()));
        promoters.save(promoter);
    }
}
