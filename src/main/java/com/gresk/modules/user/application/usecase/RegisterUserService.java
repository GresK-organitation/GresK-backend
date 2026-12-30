package com.gresk.modules.user.application.usecase;

import com.gresk.modules.user.application.command.RegisterUserCommand;
import com.gresk.modules.user.application.port.in.RegisterUserUseCase;
import com.gresk.modules.user.domain.model.User;
import com.gresk.modules.user.domain.port.out.UserRepository;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Description;
import com.gresk.shared.domain.valueobject.Email;
import com.gresk.shared.domain.valueobject.Name;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegisterUserService implements RegisterUserUseCase {

    private final UserRepository users;

    @Override
    @Transactional
    public void execute(RegisterUserCommand command) {
        users.save(User.create(
                AccountId.of(command.accountId()),
                Email.of(command.email()),
                Name.of(command.name()),
                Description.of(command.description()),
                City.of(command.city()),
                AssetId.of(command.avatarAssetId()),
                MusicGenre.parseAll(command.musicGenres())));
    }
}
