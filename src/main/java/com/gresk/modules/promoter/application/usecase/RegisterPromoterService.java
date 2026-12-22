package com.gresk.modules.promoter.application.usecase;

import com.gresk.modules.promoter.application.command.RegisterPromoterCommand;
import com.gresk.modules.promoter.application.port.in.RegisterPromoterUseCase;
import com.gresk.modules.promoter.domain.model.Promoter;
import com.gresk.modules.promoter.domain.port.out.PromoterRepository;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.valueobject.Address;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Description;
import com.gresk.shared.domain.valueobject.Email;
import com.gresk.shared.domain.valueobject.Name;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class RegisterPromoterService implements RegisterPromoterUseCase {

    private final PromoterRepository promoters;

    @Override
    @Transactional
    public void execute(RegisterPromoterCommand command) {
        Set<MusicGenre> genres = command.musicalGenres() == null ? Set.of() : MusicGenre.parseAll(command.musicalGenres());
        promoters.save(Promoter.create(AccountId.of(command.accountId()), Email.of(command.email()), Name.of(command.name()),
                new Address(command.street(), City.of(command.city()), command.country()), Description.of(command.description()),
                AssetId.of(command.logoAssetId()), genres, command.phone(), command.website()));
    }
}
