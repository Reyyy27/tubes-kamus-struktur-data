package com.kamusgimmick.gimmick.scenes;

import com.kamusgimmick.gimmick.AbstractScene;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/** Menampilkan aset PNG layar panggilan masuk. */
public final class TeleponScene extends AbstractScene {
    private static final String SCREEN_RESOURCE = "/gimmick/telepon.png";
    private static final BufferedImage SCREEN = loadScreen();

    @Override public String label() { return "Panggilan Masuk"; }
    @Override public String emoji() { return "📱"; }
    @Override public boolean transparentOverlay() { return true; }

    @Override
    public void draw(Graphics2D g, int width, int height) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        int margin = 16;
        double scale = Math.min((double) (width - margin * 2) / SCREEN.getWidth(),
                (double) (height - margin * 2) / SCREEN.getHeight());
        int imageWidth = (int) (SCREEN.getWidth() * scale);
        int imageHeight = (int) (SCREEN.getHeight() * scale);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        g.setColor(new Color(15, 23, 42, 70));
        g.fillRoundRect(x + 5, y + 8, imageWidth, imageHeight, 34, 34);
        g.drawImage(SCREEN, x, y, imageWidth, imageHeight, null);
    }

    private static BufferedImage loadScreen() {
        try (InputStream input = TeleponScene.class.getResourceAsStream(SCREEN_RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException("Aset gambar tidak ditemukan: " + SCREEN_RESOURCE);
            }
            BufferedImage image = ImageIO.read(input);
            if (image == null) {
                throw new IllegalStateException("Aset bukan gambar yang didukung: " + SCREEN_RESOURCE);
            }
            return image;
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca aset gambar: " + SCREEN_RESOURCE, e);
        }
    }
}
