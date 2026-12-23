package com.gresk.modules.artist.application.command.epk;

import java.time.Duration;
import java.util.UUID;

/**
 * @param versionNumber {@code null} para la versión actual
 * @param maxDownloads  {@code null} para no poner límite
 */
public record GenerateEpkShareLinkCommand(UUID artistId, UUID epkAssetId, UUID promoterId, Integer versionNumber, Duration validFor,
                                          Integer maxDownloads) {}
