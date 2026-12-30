package com.gresk.modules.user.application.usecase;

import com.gresk.modules.user.application.command.UpdateUserProfileCommand;
import com.gresk.modules.user.application.port.in.UpdateUserProfileUseCase;
import com.gresk.modules.user.domain.exception.UserNotFoundException;
import com.gresk.modules.user.domain.model.User;
import com.gresk.modules.user.domain.port.out.UserRepository;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Description;
import com.gresk.shared.domain.valueobject.Name;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdateUserProfileService implements UpdateUserProfileUseCase {

    private final UserRepository users;

    @Override
    @Transactional
    public void execute(UUID userId, UpdateUserProfileCommand command) {
        UserId id = UserId.of(userId);
        User user = users.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        user.updateProfile(Name.of(command.name()), Description.of(command.description()), City.of(command.city()),
                MusicGenre.parseAll(command.musicGenres()));
        users.save(user);
    }
}
