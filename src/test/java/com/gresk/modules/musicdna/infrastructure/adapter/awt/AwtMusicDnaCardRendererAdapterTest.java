package com.gresk.modules.musicdna.infrastructure.adapter.awt;

import com.gresk.modules.musicdna.domain.model.MusicDnaFixtures;
import com.gresk.shared.domain.id.UserId;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.UUID;
import javax.imageio.ImageIO;

import static org.assertj.core.api.Assertions.assertThat;

class AwtMusicDnaCardRendererAdapterTest {

    @Test
    void esUnPngDe1080x1350ConElDibujo() throws Exception {
        UserId fan = UserId.of(UUID.randomUUID());
        AwtMusicDnaCardRendererAdapter renderer = new AwtMusicDnaCardRendererAdapter();
        byte[] png = renderer.renderPng(MusicDnaFixtures.dna(fan, 4));
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));
        assertThat(image.getWidth()).isEqualTo(1080);
        assertThat(image.getHeight()).isEqualTo(1350);
        assertThat(png).isNotEqualTo(renderer.renderPng(MusicDnaFixtures.dna(fan, 0)));
    }

    @Test
    void laCabeceraNoPisaElNombreDeLaPrimeraDimension() throws Exception {
        byte[] png = new AwtMusicDnaCardRendererAdapter().renderPng(MusicDnaFixtures.dna(UserId.of(UUID.randomUUID()), 4));
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));
        int gapTop = 170;
        int gapHeight = 35;
        int[] gap = image.getRGB(0, gapTop, image.getWidth(), gapHeight, null, 0, image.getWidth());
        assertThat(gap).containsOnly(image.getRGB(0, 0));
    }
}
