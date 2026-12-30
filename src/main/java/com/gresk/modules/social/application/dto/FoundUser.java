package com.gresk.modules.social.application.dto;

import com.gresk.modules.user.api.UserView;

/** Una persona encontrada en el buscador y su relación con quien busca. */
public record FoundUser(UserView user, boolean isPrivate, boolean viewerIsFollowing, boolean viewerHasPendingRequest) {}
