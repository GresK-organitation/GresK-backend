package com.gresk.modules.musicdna.infrastructure.card;

import com.gresk.modules.musicdna.domain.model.DimensionScore;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardImageRenderer;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import javax.imageio.ImageIO;
import java.util.List;

/**
 * Dibuja la carta exportable (formato 1080x1350, cómodo para Instagram
 * Stories/Feed) como un radar de 6 ejes + frase resumen, usando solo AWT/
 * Java2D — misma familia de herramientas que {@code ZXingQrCodeGenerator}
 * ya usa en este repo para los QR de ticket (BufferedImage + ImageIO).
 */
@Component
public class AwtMusicDnaCardImageRenderer implements MusicDnaCardImageRenderer {

    private static final int WIDTH = 1080;
    private static final int HEIGHT = 1350;
    private static final int CENTER_X = WIDTH / 2;
    private static final int CENTER_Y = 620;
    private static final int RADIUS = 380;

    private static final Color BACKGROUND = new Color(0x12, 0x12, 0x16);
    private static final Color GRID = new Color(0x3A, 0x3A, 0x45);
    private static final Color ACCENT = new Color(0xE8, 0x3D, 0x6E);
    private static final Color TEXT = Color.WHITE;

    @Override
    public byte[] renderPng(UserMusicDna dna) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(BACKGROUND);
            g.fillRect(0, 0, WIDTH, HEIGHT);

            List<DimensionScore> scores = List.of(
                    dna.getIntensidad(), dna.getDiversidad(), dna.getCriticidad(),
                    dna.getLocalismo(), dna.getAntiguedad(), dna.getAutenticidad());
            List<String> axisNames = List.of(
                    "Intensidad", "Diversidad", "Criticidad", "Localismo", "Antigüedad", "Autenticidad");

            drawHeader(g);
            drawGrid(g, axisNames.size());
            drawPolygon(g, scores);
            drawAxisLabels(g, axisNames, scores);
            drawFooter(g, dna.getSummaryPhrase());

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to render Music DNA card", e);
        } finally {
            g.dispose();
        }
    }

    private void drawHeader(Graphics2D g) {
        g.setColor(TEXT);
        g.setFont(new Font("SansSerif", Font.BOLD, 56));
        drawCentered(g, "MI ADN MUSICAL", CENTER_X, 130);
        g.setFont(new Font("SansSerif", Font.PLAIN, 28));
        g.setColor(GRID);
        drawCentered(g, "GresK", CENTER_X, 175);
    }

    private void drawGrid(Graphics2D g, int axisCount) {
        g.setColor(GRID);
        g.setStroke(new BasicStroke(2f));
        for (int ring = 1; ring <= 4; ring++) {
            Path2D ringPath = new Path2D.Double();
            double ringRadius = RADIUS * ring / 4.0;
            for (int i = 0; i <= axisCount; i++) {
                double angle = axisAngle(i % axisCount, axisCount);
                double x = CENTER_X + ringRadius * Math.cos(angle);
                double y = CENTER_Y + ringRadius * Math.sin(angle);
                if (i == 0) ringPath.moveTo(x, y); else ringPath.lineTo(x, y);
            }
            g.draw(ringPath);
        }
        for (int i = 0; i < axisCount; i++) {
            double angle = axisAngle(i, axisCount);
            int x = (int) (CENTER_X + RADIUS * Math.cos(angle));
            int y = (int) (CENTER_Y + RADIUS * Math.sin(angle));
            g.drawLine(CENTER_X, CENTER_Y, x, y);
        }
    }

    private void drawPolygon(Graphics2D g, List<DimensionScore> scores) {
        Path2D polygon = new Path2D.Double();
        for (int i = 0; i < scores.size(); i++) {
            double angle = axisAngle(i, scores.size());
            double ratio = scores.get(i).score().doubleValue() / 10.0;
            double x = CENTER_X + RADIUS * ratio * Math.cos(angle);
            double y = CENTER_Y + RADIUS * ratio * Math.sin(angle);
            if (i == 0) polygon.moveTo(x, y); else polygon.lineTo(x, y);
        }
        polygon.closePath();

        g.setColor(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 90));
        g.fill(polygon);
        g.setColor(ACCENT);
        g.setStroke(new BasicStroke(4f));
        g.draw(polygon);
    }

    private void drawAxisLabels(Graphics2D g, List<String> axisNames, List<DimensionScore> scores) {
        g.setFont(new Font("SansSerif", Font.BOLD, 26));
        int labelRadius = RADIUS + 90;
        for (int i = 0; i < axisNames.size(); i++) {
            double angle = axisAngle(i, axisNames.size());
            int x = (int) (CENTER_X + labelRadius * Math.cos(angle));
            int y = (int) (CENTER_Y + labelRadius * Math.sin(angle));
            g.setColor(TEXT);
            drawCentered(g, axisNames.get(i), x, y);
            g.setColor(ACCENT);
            g.setFont(new Font("SansSerif", Font.PLAIN, 22));
            drawCentered(g, scores.get(i).label(), x, y + 32);
            g.setFont(new Font("SansSerif", Font.BOLD, 26));
        }
    }

    private void drawFooter(Graphics2D g, String summaryPhrase) {
        g.setColor(TEXT);
        g.setFont(new Font("SansSerif", Font.ITALIC, 34));
        drawCentered(g, "\"" + summaryPhrase + "\"", CENTER_X, HEIGHT - 120);
    }

    private double axisAngle(int index, int total) {
        return -Math.PI / 2 + (2 * Math.PI * index / total);
    }

    private void drawCentered(Graphics2D g, String text, int centerX, int y) {
        FontMetrics metrics = g.getFontMetrics();
        int x = centerX - metrics.stringWidth(text) / 2;
        g.drawString(text, x, y);
    }
}
