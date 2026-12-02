package com.kamusgimmick.gimmick.scenes;

import com.kamusgimmick.SoundPlayer;
import com.kamusgimmick.gimmick.AbstractScene;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Menampilkan foto Endrawan tidur yang ditarik melebar secara tidak merata
 * dengan animasi mendengkur ("a mimir") dan efek suara meme.
 */
public final class SleepScene extends AbstractScene {
    private static final String IMAGE_RESOURCE = "/gimmick/endrawansleep.jpeg";
    private static final int STRIPS = 56;
    private static final BufferedImage IMAGE = loadImage();
    private static final BufferedImage[] SLICES = sliceImage(IMAGE);

    public SleepScene() {
        SoundPlayer.playSound("a-mimir.wav");
    }

    @Override public String label() { return "A Mimir"; }
    @Override public String emoji() { return "😴"; }
    @Override public boolean transparentOverlay() { return true; }

    @Override
    public void draw(Graphics2D g, int width, int height) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        double fitScale = Math.min((width * 0.56) / IMAGE.getWidth(), (height * 0.68) / IMAGE.getHeight());
        double baseW = IMAGE.getWidth() * fitScale;
        double baseH = IMAGE.getHeight() * fitScale;

        double snoreIn = Math.pow(0.5 + 0.5 * Math.sin(frame * 0.085), 2.4);
        double globalStretchX = 1.24 + 0.18 * snoreIn;
        double globalSquashY = 0.86 - 0.10 * snoreIn;
        double buzzX = (snoreIn < 0.25) ? Math.sin(frame * 1.9) * 3.0 : 0.0;
        double tilt = 0.045 * Math.sin(frame * 0.075) - 0.035;

        double[] stripWidths = new double[STRIPS];
        double[] stripHeights = new double[STRIPS];
        double[] stripXOffsets = new double[STRIPS];
        double totalH = 0.0;

        for (int i = 0; i < STRIPS; i++) {
            double v = i / (double) (STRIPS - 1);
            double unevenBulge = 1.0 + 0.17 * Math.sin(v * Math.PI * 1.35 - 0.25);
            double wobbleX = 1.0 + (0.09 + 0.08 * snoreIn) * Math.sin(frame * 0.15 + v * 5.0);
            double wobbleY = 1.0 + 0.12 * Math.cos(frame * 0.12 + v * 4.0);

            stripWidths[i] = baseW * globalStretchX * unevenBulge * wobbleX;
            stripHeights[i] = (baseH * globalSquashY / STRIPS) * wobbleY;
            stripXOffsets[i] = Math.sin(frame * 0.09 + v * 2.8) * (7.0 + 6.0 * snoreIn) + buzzX;
            totalH += stripHeights[i];
        }

        AffineTransform savedTx = g.getTransform();
        double cx = width * 0.5;
        double cy = height * 0.49;
        g.translate(cx, cy);
        g.rotate(tilt);

        double curY = -totalH * 0.5;
        for (int i = 0; i < STRIPS; i++) {
            double sw = stripWidths[i];
            double sh = stripHeights[i];
            double dx = -sw * 0.5 + stripXOffsets[i];
            double padH = (i < STRIPS - 1) ? 1.2 : 0.0;
            g.drawImage(SLICES[i], (int) Math.round(dx), (int) Math.round(curY),
                    (int) Math.round(sw), (int) Math.ceil(sh + padH), null);
            curY += sh;
        }
        g.setTransform(savedTx);

        drawFloatingZzz(g, cx - baseW * 0.10, cy - totalH * 0.06);
        drawFunnyCaption(g, cx, cy + totalH * 0.5 + 28, snoreIn);
    }

    private void drawFloatingZzz(Graphics2D g, double originX, double originY) {
        Composite savedComp = g.getComposite();
        for (int i = 0; i < 4; i++) {
            double progress = ((frame * 0.022) + i * 0.25) % 1.0;
            double x = originX - progress * 95.0 + Math.sin(progress * 8.0 + i) * 16.0;
            double y = originY - progress * 175.0;
            float alpha = progress < 0.2 ? (float) (progress / 0.2)
                    : (float) Math.max(0.0, 1.0 - (progress - 0.2) / 0.8);
            int fontSize = (int) (18 + progress * 26);

            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
            String glyph = (i % 2 == 0) ? "Z" : "z";
            g.setColor(new Color(15, 23, 42, 200));
            g.drawString(glyph, (int) x + 2, (int) y + 2);
            g.setColor(new Color(0xFDE047));
            g.drawString(glyph, (int) x, (int) y);
        }
        g.setComposite(savedComp);
    }

    private void drawFunnyCaption(Graphics2D g, double cx, double y, double snoreIn) {
        String text = ((frame / 45) % 2 == 0)
                ? "Zzz...  a mimir..."
                : "Zzz...  honk shoo... mimimimi...";
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        FontMetrics fm = g.getFontMetrics();
        int padX = 18;
        int boxW = fm.stringWidth(text) + padX * 2;
        int boxH = 34;
        int x = (int) (cx - boxW * 0.5);
        int by = (int) y;

        g.setColor(new Color(15, 23, 42, 210));
        g.fillRoundRect(x, by, boxW, boxH, 20, 20);
        g.setColor(snoreIn > 0.5 ? new Color(0xFDE047) : new Color(0x93C5FD));
        g.setStroke(new BasicStroke(1.6f));
        g.drawRoundRect(x, by, boxW, boxH, 20, 20);

        g.setColor(Color.WHITE);
        g.drawString(text, x + padX, by + 23);
    }

    private static BufferedImage[] sliceImage(BufferedImage source) {
        BufferedImage[] slices = new BufferedImage[STRIPS];
        int w = source.getWidth();
        int h = source.getHeight();
        for (int i = 0; i < STRIPS; i++) {
            int y0 = (i * h) / STRIPS;
            int y1 = ((i + 1) * h) / STRIPS;
            slices[i] = source.getSubimage(0, y0, w, Math.max(1, y1 - y0));
        }
        return slices;
    }

    private static BufferedImage loadImage() {
        try (InputStream input = SleepScene.class.getResourceAsStream(IMAGE_RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException("Aset gambar tidak ditemukan: " + IMAGE_RESOURCE);
            }
            BufferedImage image = ImageIO.read(input);
            if (image == null) {
                throw new IllegalStateException("Aset bukan gambar yang didukung: " + IMAGE_RESOURCE);
            }
            return image;
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca aset gambar: " + IMAGE_RESOURCE, e);
        }
    }
}
