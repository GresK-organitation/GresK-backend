package com.gresk.modules.user.api;

import com.gresk.shared.domain.PageQuery;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Lo que otros módulos necesitan del perfil de un fan. */
public interface UserApi {

    /** Vacío si no existe o si la cuenta no es de un fan. */
    Optional<UserView> find(UUID userId);

    /** @throws com.gresk.shared.domain.exception.NotFoundException {@code USER_NOT_FOUND} si no existe */
    UserView get(UUID userId);

    /** Los que existan de esos, sin un orden concreto. */
    List<UserView> findAll(Collection<UUID> userIds);

    boolean exists(UUID userId);

    /** Busca un texto en el nombre o la ciudad, sin distinguir mayúsculas, por orden alfabético. */
    List<UserView> search(String text, PageQuery page);

    /**
     * Suma puntos de fidelidad y, si toca, sube de nivel. Participa en la transacción de quien llama.
     *
     * @param points más de cero
     */
    void addPoints(UUID userId, int points);
}
