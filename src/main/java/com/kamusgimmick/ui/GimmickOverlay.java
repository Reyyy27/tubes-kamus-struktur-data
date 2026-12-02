package com.kamusgimmick.ui;

import com.kamusgimmick.gimmick.GimmickScene;

import javax.swing.JPanel;
import javax.swing.RepaintManager;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * Efek gimmick yang muncul sebagai popup di atas halaman, lalu hilang sendiri.
 * Tidak mengambil tempat tetap di layout seperti panel samping.
 */
public final class GimmickOverlay extends JPanel {
    private static final long DISPLAY_MS = 10000;

    private Component backdropSource;
    private GimmickScene scene;
    private Timer timer;
    private float phase;
    private long startedAt;
    private boolean fading;

    public GimmickOverlay() {
        setOpaque(false);
        setVisible(false);
    }

    public void setBackdropSource(Component source) {
        this.backdropSource = source;
    }

    public void show(GimmickScene next) {
        if (next == null) {
            return;
        }
        if (timer != null) {
            timer.stop();
        }
        boolean fullScreen = next.fullScreenEffect();
        if (fullScreen) {
            next.setBackdrop(captureBackdrop());
        }

        scene = next;
        phase = fullScreen ? 1f : 0f;
        fading = false;
        startedAt = System.currentTimeMillis();

        if (fullScreen || scene.transparentOverlay()) {
            scene.reset(getWidth(), getHeight());
        } else {
            int cardW = cardWidth();
            int cardH = cardHeight();
            scene.reset(cardW - 20, cardH - 72);
        }

        setVisible(true);
        timer = new Timer(30, e -> {
            if (!fading) {
                phase = Math.min(1f, phase + 0.09f);
                if (System.currentTimeMillis() - startedAt > DISPLAY_MS) {
                    fading = true;
                }
            } else {
                phase -= 0.06f;
                if (phase <= 0f) {
                    dismiss();
                    return;
                }
            }
            scene.tick();
            repaint();
        });
        timer.start();
    }

    public void dismiss() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
        scene = null;
        setVisible(false);
        repaint();
    }

    public boolean isActive() {
        return scene != null;
    }

    /** Overlay tidak boleh memblokir klik pada halaman di bawahnya. */
    @Override
    public boolean contains(int x, int y) {
        return false;
    }

    private BufferedImage captureBackdrop() {
        if (backdropSource == null) {
            return null;
        }
        int width = Math.max(getWidth(), backdropSource.getWidth());
        int height = Math.max(getHeight(), backdropSource.getHeight());
        if (width <= 0 || height <= 0) {
            return null;
        }
        RepaintManager.currentManager(backdropSource).validateInvalidComponents();
        if (backdropSource instanceof java.awt.Container) {
            ((java.awt.Container) backdropSource).validate();
        }
        BufferedImage snapshot = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D sg = snapshot.createGraphics();
        backdropSource.printAll(sg);
        sg.dispose();
        return snapshot;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (scene == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (scene.fullScreenEffect()) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, phase))));
            scene.draw(g2, getWidth(), getHeight());
            g2.dispose();
            return;
        }

        double scale = popScale();
        double centerX = getWidth() / 2.0;
        double centerY = getHeight() / 2.0;
        g2.translate(centerX, centerY);
        g2.scale(scale, scale);
        g2.translate(-centerX, -centerY);

        if (scene.transparentOverlay()) {
            g2.setColor(new Color(15, 23, 42, (int) (16 * phase)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, phase));
            scene.draw(g2, getWidth(), getHeight());
            g2.dispose();
            return;
        }

        // Pewarnaan latar seluruh halaman mengikuti tema gimmick.
        Color tint = tintFor(scene);
        g2.setColor(new Color(tint.getRed(), tint.getGreen(), tint.getBlue(), (int) (30 * phase)));
        g2.fillRect(0, 0, getWidth(), getHeight());

        int cardW = cardWidth();
        int cardH = cardHeight();
        int cx = (getWidth() - cardW) / 2;
        int cy = Math.max(32, (getHeight() - cardH) / 2);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, phase));

        // bayangan
        g2.setColor(new Color(15, 23, 42, 70));
        g2.fillRoundRect(cx + 6, cy + 9, cardW, cardH, 26, 26);

        // kartu
        g2.setColor(new Color(255, 255, 255, 250));
        g2.fillRoundRect(cx, cy, cardW, cardH, 26, 26);
        g2.setColor(new Color(255, 255, 255, 220));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(cx, cy, cardW, cardH, 26, 26);

        // header kartu
        g2.setColor(new Color(15, 23, 42, 225));
        g2.fillRoundRect(cx, cy, cardW, 38, 26, 26);
        g2.fillRect(cx, cy + 20, cardW, 18);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        g2.setColor(Color.WHITE);
        g2.drawString(scene.emoji() + "  " + scene.label() + "   •   efek khusus", cx + 16, cy + 25);

        // area animasi
        int innerX = cx + 10;
        int innerY = cy + 42;
        int innerW = cardW - 20;
        int innerH = cardH - 72;
        Shape oldClip = g2.getClip();
        g2.clip(new RoundRectangle2D.Double(innerX, innerY, innerW, innerH, 18, 18));
        Graphics2D inner = (Graphics2D) g2.create();
        inner.translate(innerX, innerY);
        scene.draw(inner, innerW, innerH);
        inner.dispose();
        g2.setClip(oldClip);

        // petunjuk
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        g2.setColor(new Color(100, 116, 139));
        FontMetrics fm = g2.getFontMetrics();
        String hint = "klik di mana saja untuk menutup";
        g2.drawString(hint, cx + (cardW - fm.stringWidth(hint)) / 2, cy + cardH - 12);

        g2.dispose();
    }

    /** Punch cepat dengan sedikit overshoot, lalu kembali ke ukuran normal. */
    private float popScale() {
        float t = Math.min(1f, (System.currentTimeMillis() - startedAt) / 360f);
        return (float) (1.0 - Math.exp(-7.0 * t) * Math.cos(10.0 * t));
    }

    private Color tintFor(GimmickScene scene) {
        String name = scene.getClass().getSimpleName();
        if (name.equals("FireForestScene")) return new Color(0xF97316);
        if (name.equals("RainScene")) return new Color(0x3B82F6);
        if (name.equals("EarthquakeScene")) return new Color(0xA16207);
        if (name.equals("SnowScene")) return new Color(0x60A5FA);
        if (name.equals("SunScene")) return new Color(0xF59E0B);
        if (name.equals("CatScene")) return new Color(0xF472B6);
        if (name.equals("HeartScene")) return new Color(0xEC4899);
        if (name.equals("CoffeeScene")) return new Color(0x92400E);
        if (name.equals("StarScene")) return new Color(0x6366F1);
        if (name.equals("NotFoundScene")) return new Color(0x64748B);
        if (name.equals("TeleponScene")) return new Color(0x0F766E);
        if (name.equals("ContohGimmick")) return new Color(0x6366F1);
        return new Color(0x2563EB);
    }

    private int cardWidth() {
        return Math.max(260, (int) (getWidth() * 0.95));
    }

    private int cardHeight() {
        return Math.max(210, (int) (getHeight() * 0.95));
    }
}
