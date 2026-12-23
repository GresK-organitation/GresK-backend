package com.gresk.modules.social.application.dto;

/** Contadores de una persona y su relación con quien la mira. */
public record FollowStats(long followers, long following, boolean viewerIsFollowing, boolean viewerHasPendingRequest,
                          boolean targetFollowsViewer) {}
