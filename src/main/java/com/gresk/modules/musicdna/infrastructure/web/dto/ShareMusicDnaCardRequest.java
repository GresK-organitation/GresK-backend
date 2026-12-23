package com.gresk.modules.musicdna.infrastructure.web.dto;

import com.gresk.modules.musicdna.domain.model.ShareChannel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.Locale;

public record ShareMusicDnaCardRequest(
        @Schema(example = "whatsapp") @NotNull @Pattern(regexp = "instagram_stories|whatsapp|native_share|generic") String channel) {

    public ShareChannel toChannel() {
        return ShareChannel.valueOf(channel.toUpperCase(Locale.ROOT));
    }
}
