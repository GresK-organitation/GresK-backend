package com.gresk.modules.user.application.usecase;

import com.gresk.modules.user.application.port.in.UpdateUserAvatarUseCase;
import com.gresk.modules.user.domain.exception.UserNotFoundException;
import com.gresk.modules.user.domain.model.User;
import com.gresk.modules.user.domain.port.out.UserRepository;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.ImageStoragePort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.util.UUID;

/** Sube la imagen fuera de la transacción y la borra si el perfil no se puede guardar. */
@Service
@RequiredArgsConstructor
public class UpdateUserAvatarService implements UpdateUserAvatarUseCase {

    private static final String AVATARS = "users/avatars";

    private final UserRepository users;
    private final ImageStoragePort images;
    private final TransactionOperations transaction;

    @Override
    public void execute(UUID userId, FileUpload file) {
        UserId id = UserId.of(userId);
        if (!users.existsById(id)) throw new UserNotFoundException(id);
        images.uploadThen(file, AVATARS, avatar -> {
            transaction.executeWithoutResult(status -> save(id, avatar));
            return avatar;
        });
    }

    private void save(UserId id, AssetId avatar) {
        User user = users.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        user.updateAvatar(avatar);
        users.save(user);
    }
}
