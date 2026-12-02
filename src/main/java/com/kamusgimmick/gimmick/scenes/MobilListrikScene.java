package com.kamusgimmick.gimmick.scenes;

import com.kamusgimmick.SoundPlayer;
import com.kamusgimmick.gimmick.AbstractScene;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

/** Menampilkan aset gimmick mobil listrik. */
public final class MobilListrikScene extends AbstractScene {
    private static final String IMAGE_RESOURCE = "/gimmick/mobil listrik.png";
    private static final BufferedImage IMAGE = loadImage();

    public MobilListrikScene() {
        SoundPlayer.playSound("bus-honk-meme.wav");
    }

    @Override public String label() { return "Mobil Listrik"; }
    @Override public String emoji() { return "⚡"; }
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
        g.drawImage(IMAGE, (width - imageWidth) / 2,
                (height - imageHeight) / 2, imageWidth, imageHeight, null);
    }

    private static BufferedImage loadImage() {
        try (InputStream input = MobilListrikScene.class.getResourceAsStream(IMAGE_RESOURCE)) {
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