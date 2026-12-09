package com.gresk.modules.promoter.application.query;

import java.util.UUID;

/**
 * {@code citySlug} nulo significa "usar la ciudad del propio promotor".
 */
public record BringThemBoardQuery(UUID accountId, String citySlug, int minVotes, int limit) {}
