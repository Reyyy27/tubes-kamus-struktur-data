package com.kamusgimmick.gimmick.scenes;

import com.kamusgimmick.gimmick.AbstractScene;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/** Menampilkan aset PNG gimmick "sus" di atas halaman. */
public final class SusScene extends AbstractScene {
    private static final String IMAGE_RESOURCE = "/gimmick/sus.png";
    private static final BufferedImage IMAGE = loadImage();

    @Override public String label() { return "Sus"; }
    @Override public String emoji() { return "🕵️"; }
    @Override public boolean transparentOverlay() { return true; }

    @Override
    public void draw(Graphics2D g, int width, int height) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        int maxWidth = Math.max(1, (int) (width * 0.95));
        int maxHeight = Math.max(1, (int) (height * 0.95));
        double scale = Math.min((double) maxWidth / IMAGE.getWidth(),
                (double) maxHeight / IMAGE.getHeight());
        int imageWidth = (int) (IMAGE.getWidth() * scale);
        int imageHeight = (int) (IMAGE.getHeight() * scale);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        g.drawImage(IMAGE, x, y, imageWidth, imageHeight, null);
    }

    private static BufferedImage loadImage() {
        try (InputStream input = SusScene.class.getResourceAsStream(IMAGE_RESOURCE)) {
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
