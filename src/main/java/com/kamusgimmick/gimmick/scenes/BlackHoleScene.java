package com.kamusgimmick.gimmick.scenes;

import com.kamusgimmick.gimmick.AbstractScene;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Gimmick Lubang Hitam: menyedot seluruh tampilan UI ke dalam pusaran singularitas,
 * menahannya sejenak di ruang angkasa, lalu memuntahkan dan menyusunnya kembali.
 */
public final class BlackHoleScene extends AbstractScene {
    private static final int COLS = 24;
    private static final int ROWS = 16;
    private static final double DURATION_MS = 9300.0;

    private static final Color[] EMBER_COLORS = {
            new Color(0xF97316),
            new Color(0xFACC15),
            new Color(0xC084FC),
            new Color(0x38BDF8),
            new Color(0xFED7AA)
    };

    private BufferedImage backdrop;
    private List<Tile> tiles = new ArrayList<>();
    private final List<Star> stars = new ArrayList<>();
    private final List<Ember> embers = new ArrayList<>();
    private final AffineTransform tx = new AffineTransform();
    private long startedAt;

    private static final class Tile {
        final BufferedImage image;
        final double nx;
        final double ny;
        final double nw;
        final double nh;
        final double spinSign;
        final double seed;

        Tile(BufferedImage image, double nx, double ny, double nw, double nh,
             double spinSign, double seed) {
            this.image = image;
            this.nx = nx;
            this.ny = ny;
            this.nw = nw;
            this.nh = nh;
            this.spinSign = spinSign;
            this.seed = seed;
        }
    }

    private static final class Star {
        final double nx;
        final double ny;
        final double radius;
        final double phase;
        final double speed;

        Star(double nx, double ny, double radius, double phase, double speed) {
            this.nx = nx;
            this.ny = ny;
            this.radius = radius;
            this.phase = phase;
            this.speed = speed;
        }
    }

    private static final class Ember {
        final double angle0;
        final double orbitFactor;
        final double speed;
        final double arcSpan;
        final float thickness;
        final Color color;

        Ember(double angle0, double orbitFactor, double speed, double arcSpan,
              float thickness, Color color) {
            this.angle0 = angle0;
            this.orbitFactor = orbitFactor;
            this.speed = speed;
            this.arcSpan = arcSpan;
            this.thickness = thickness;
            this.color = color;
        }
    }

    @Override public String label() { return "Black Hole"; }
    @Override public String emoji() { return "🕳️"; }
    @Override public boolean fullScreenEffect() { return true; }

    @Override
    public void setBackdrop(BufferedImage backdrop) {
        this.backdrop = backdrop;
        buildTiles();
    }

    @Override
    protected void onReset() {
        startedAt = System.currentTimeMillis();
        if (backdrop != null && tiles.isEmpty()) {
            buildTiles();
        }
        initParticles();
    }

    private void buildTiles() {
        tiles = new ArrayList<>(COLS * ROWS);
        if (backdrop == null) {
            return;
        }
        int bw = backdrop.getWidth();
        int bh = backdrop.getHeight();
        if (bw <= 0 || bh <= 0) {
            return;
        }
        for (int row = 0; row < ROWS; row++) {
            int y0 = (row * bh) / ROWS;
            int y1 = ((row + 1) * bh) / ROWS;
            int th = Math.max(1, y1 - y0);
            for (int col = 0; col < COLS; col++) {
                int x0 = (col * bw) / COLS;
                int x1 = ((col + 1) * bw) / COLS;
                int tw = Math.max(1, x1 - x0);
                BufferedImage sub = backdrop.getSubimage(x0, y0, tw, th);
                double nx = (x0 + tw * 0.5) / bw;
                double ny = (y0 + th * 0.5) / bh;
                double spinSign = ((col + row) % 2 == 0) ? 1.0 : -1.0;
                double seed = 0.88 + 0.24 * random.nextDouble();
                tiles.add(new Tile(sub, nx, ny, (double) tw / bw, (double) th / bh, spinSign, seed));
            }
        }
    }

    private void initParticles() {
        stars.clear();
        for (int i = 0; i < 120; i++) {
            stars.add(new Star(
                    random.nextDouble(),
                    random.nextDouble(),
                    rnd(1.0, 2.8),
                    rnd(0.0, Math.PI * 2.0),
                    rnd(0.06, 0.16)
            ));
        }
        embers.clear();
        for (int i = 0; i < 85; i++) {
            embers.add(new Ember(
                    rnd(0.0, 360.0),
                    rnd(1.06, 2.75),
                    rnd(2.6, 7.2),
                    rnd(18.0, 62.0),
                    (float) rnd(1.5, 3.6),
                    EMBER_COLORS[i % EMBER_COLORS.length]
            ));
        }
    }

    @Override
    public void draw(Graphics2D g, int width, int height) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        Composite baseComposite = g.getComposite();

        double t = clamp((System.currentTimeMillis() - startedAt) / DURATION_MS, 0.0, 1.0);
        double cx = width * 0.5;
        double cy = height * 0.5;
        double maxR = Math.hypot(cx, cy);
        double baseHoleR = Math.max(28.0, Math.min(width, height) * 0.095);

        if (t < 0.06) {
            double p = easeOutCubic(t / 0.06);
            double shake = p * 3.5;
            int sx = (int) Math.round(Math.sin(frame * 1.9) * shake);
            int sy = (int) Math.round(Math.cos(frame * 2.3) * shake);
            drawFullBackdrop(g, sx, sy, width, height);
            drawAccretionGlow(g, cx, cy, baseHoleR * p, p * 0.85, 0.0);
            drawBlackHole(g, cx, cy, baseHoleR * p, p, 0.0, 0.0);
            g.setComposite(baseComposite);
            return;
        }

        if (t >= 0.91) {
            double f = clamp((t - 0.91) / 0.09, 0.0, 1.0);
            drawFullBackdrop(g, 0, 0, width, height);
            if (f < 0.72) {
                double fade = 1.0 - (f / 0.72);
                drawAccretionGlow(g, cx, cy, baseHoleR * 0.40 * fade, fade * 0.7, 0.0);
                drawBlackHole(g, cx, cy, baseHoleR * 0.34 * fade, fade * 0.85, 0.0, 0.0);
            }
            g.setComposite(baseComposite);
            return;
        }

        double spaceIntensity = computeSpaceIntensity(t);
        drawSpace(g, width, height, cx, cy, spaceIntensity, t);

        double holeScale;
        double holeAlpha = 1.0;
        double flash = 0.0;
        double shockwave = 0.0;

        if (t < 0.47) {
            double s = (t - 0.06) / 0.41;
            holeScale = 1.0 + 0.48 * smoothstep(s);
            drawAccretionGlow(g, cx, cy, baseHoleR * holeScale, 0.85 + 0.15 * s, 0.0);
            drawSuckedTiles(g, width, height, cx, cy, maxR, s, false);
        } else if (t < 0.58) {
            double h = (t - 0.47) / 0.11;
            if (h < 0.72) {
                double k = h / 0.72;
                holeScale = 1.48 - 0.96 * easeInCubic(k) + 0.05 * Math.sin(h * 38.0);
                flash = k * 0.30; // tetap hitam di inti saat menekan
            } else {
                double k = (h - 0.72) / 0.28;
                holeScale = 0.52 + 0.85 * easeOutCubic(k);
                flash = 0.30 + 0.70 * Math.sin(k * Math.PI * 0.5);
                shockwave = k * 0.35;
            }
            drawAccretionGlow(g, cx, cy, baseHoleR * holeScale, 1.0, flash);
        } else {
            double u = (t - 0.58) / 0.33;
            holeScale = 1.37 * (1.0 - 0.78 * easeOutCubic(u));
            holeAlpha = u < 0.82 ? 1.0 : Math.max(0.0, (1.0 - u) / 0.18);
            shockwave = u < 0.42 ? 0.35 + 0.65 * (u / 0.42) : 0.0;
            flash = Math.max(0.0, 1.0 - u * 4.5);
            drawAccretionGlow(g, cx, cy, baseHoleR * holeScale, holeAlpha, flash);
            drawSuckedTiles(g, width, height, cx, cy, maxR, u, true);
        }

        g.setComposite(baseComposite);
        drawBlackHole(g, cx, cy, baseHoleR * holeScale, holeAlpha, flash, shockwave);
        g.setComposite(baseComposite);
    }

    private double computeSpaceIntensity(double t) {
        if (t < 0.13) {
            return (t - 0.06) / 0.07;
        }
        if (t > 0.84) {
            return Math.max(0.0, 1.0 - (t - 0.84) / 0.07);
        }
        return 1.0;
    }

    private void drawFullBackdrop(Graphics2D g, int dx, int dy, int width, int height) {
        if (backdrop != null) {
            g.drawImage(backdrop, dx, dy, width, height, null);
        } else {
            g.setColor(new Color(0x0F172A));
            g.fillRect(0, 0, width, height);
        }
    }

    private void drawSpace(Graphics2D g, int width, int height, double cx, double cy,
                           double intensity, double t) {
        float radius = (float) Math.max(width, height) * 0.75f;
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(cx, cy),
                Math.max(10f, radius),
                new float[]{0.0f, 0.45f, 1.0f},
                new Color[]{
                        new Color(18, 12, 40),
                        new Color(5, 8, 22),
                        new Color(1, 2, 8)
                }
        ));
        g.fillRect(0, 0, width, height);
        g.setPaint(null);

        double pullFactor = t < 0.52
                ? Math.sin(clamp((t - 0.06) / 0.46, 0.0, 1.0) * Math.PI * 0.5) * 0.42
                : (1.0 - clamp((t - 0.58) / 0.33, 0.0, 1.0)) * 0.42;

        for (Star star : stars) {
            double sx = star.nx * width;
            double sy = star.ny * height;
            double dx = sx - cx;
            double dy = sy - cy;
            double r = Math.hypot(dx, dy);
            double ang = Math.atan2(dy, dx) + pullFactor * (1.3 - Math.min(1.0, r / Math.max(1.0, cx)));
            double warpedR = r * (1.0 - pullFactor * 0.45);
            double px = cx + Math.cos(ang) * warpedR;
            double py = cy + Math.sin(ang) * warpedR;

            int alpha = (int) (intensity * (120 + 115 * Math.sin(frame * star.speed + star.phase)));
            if (alpha <= 0) {
                continue;
            }
            g.setColor(new Color(226, 232, 240, Math.max(0, Math.min(255, alpha))));
            int d = (int) Math.max(1, Math.round(star.radius));
            g.fillOval((int) px - d / 2, (int) py - d / 2, d, d);
        }
    }

    private void drawSuckedTiles(Graphics2D g, int width, int height,
                                 double cx, double cy, double maxR,
                                 double progress, boolean restoring) {
        if (tiles.isEmpty()) {
            return;
        }
        for (Tile tile : tiles) {
            double ox = tile.nx * width;
            double oy = tile.ny * height;
            double dx = ox - cx;
            double dy = oy - cy;
            double r0 = Math.hypot(dx, dy);
            double theta0 = Math.atan2(dy, dx);
            double normR = clamp(r0 / Math.max(1.0, maxR), 0.0, 1.0);

            double e;
            double swirlDirection;
            if (!restoring) {
                double delay = Math.min(0.55, 0.22 * normR * tile.seed);
                double local = clamp((progress - delay) / (1.0 - delay), 0.0, 1.0);
                e = Math.pow(local, 1.85);
                swirlDirection = 1.0;
            } else {
                double delay = Math.min(0.45, 0.16 * (1.0 - normR) * tile.seed);
                double local = clamp((progress - delay) / (1.0 - delay), 0.0, 1.0);
                e = Math.pow(1.0 - local, 1.95);
                swirlDirection = -1.0;
            }

            if (e >= 0.995) {
                continue;
            }

            float tileAlpha = e < 0.74 ? 1.0f : (float) clamp((1.0 - e) / 0.26, 0.0, 1.0);
            if (tileAlpha <= 0.01f) {
                continue;
            }

            double r = r0 * (1.0 - e);
            double swirl = swirlDirection * Math.pow(e, 1.3) * (5.2 + 2.8 * (1.0 - normR));
            double theta = theta0 + swirl;
            double px = cx + Math.cos(theta) * r;
            double py = cy + Math.sin(theta) * r;

            double scale = 1.0 - 0.92 * e;
            double stretch = 1.0 + 1.05 * Math.sin(e * Math.PI) * (1.0 - 0.25 * normR);
            double pad = e < 0.05 ? 0.9 : 0.0;
            double targetW = tile.nw * width + pad;
            double targetH = tile.nh * height + pad;
            double imgScaleX = (targetW / tile.image.getWidth()) * scale * stretch;
            double imgScaleY = (targetH / tile.image.getHeight()) * (scale / Math.sqrt(stretch));

            tx.setToIdentity();
            tx.translate(px, py);
            tx.rotate(theta);
            tx.scale(imgScaleX, imgScaleY);
            tx.rotate(-theta + swirlDirection * Math.pow(e, 1.4) * 2.4 * tile.spinSign);
            tx.translate(-tile.image.getWidth() * 0.5, -tile.image.getHeight() * 0.5);

            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, tileAlpha));
            g.drawImage(tile.image, tx, null);
        }
    }

    private void drawAccretionGlow(Graphics2D g, double cx, double cy, double holeR,
                                   double alpha, double flash) {
        if (holeR <= 2.0 || alpha <= 0.01) {
            return;
        }
        float outerR = (float) (holeR * 3.3);
        int a1 = (int) (200 * alpha);
        int a2 = (int) (135 * alpha);
        Color inner = flash > 0.05
                ? blend(new Color(251, 146, 60, a1), new Color(224, 242, 254, a1), flash)
                : new Color(251, 146, 60, a1);
        Color mid = flash > 0.05
                ? blend(new Color(147, 51, 234, a2), new Color(56, 189, 248, a2), flash)
                : new Color(147, 51, 234, a2);

        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(cx, cy),
                outerR,
                new float[]{0.26f, 0.48f, 0.78f, 1.0f},
                new Color[]{
                        inner,
                        mid,
                        new Color(30, 27, 75, (int) (65 * alpha)),
                        new Color(0, 0, 0, 0)
                }
        ));
        int d = (int) (outerR * 2.0);
        g.fillOval((int) (cx - outerR), (int) (cy - outerR), d, d);
        g.setPaint(null);
    }

    private void drawBlackHole(Graphics2D g, double cx, double cy, double holeR,
                               double alpha, double flash, double shockwave) {
        if (holeR <= 1.0 && shockwave <= 0.0) {
            return;
        }

        if (shockwave > 0.0) {
            double maxWave = Math.max(w, h) * 0.85;
            double wr = holeR + maxWave * shockwave;
            int waveAlpha = (int) (235 * (1.0 - shockwave));
            if (waveAlpha > 0) {
                g.setColor(new Color(186, 230, 253, waveAlpha));
                g.setStroke(new BasicStroke((float) (7.0 * (1.0 - shockwave) + 1.5)));
                g.drawOval((int) (cx - wr), (int) (cy - wr), (int) (wr * 2), (int) (wr * 2));
            }
        }

        // Cincin akresi elips miring berputar (gaya relativistik)
        if (holeR > 4.0) {
            AffineTransform saved = g.getTransform();
            g.translate(cx, cy);
            g.rotate(-0.22);
            double diskW = holeR * 4.4;
            double diskH = holeR * 1.15;
            g.setStroke(new BasicStroke((float) Math.max(2.0, holeR * 0.11),
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 6; i++) {
                double start = (frame * (4.0 + i * 0.7) + i * 60.0) % 360.0;
                Color ringCol = i % 2 == 0 ? new Color(251, 146, 60) : new Color(192, 132, 252);
                if (flash > 0.3) {
                    ringCol = blend(ringCol, new Color(186, 230, 253), (flash - 0.3) / 0.7);
                }
                g.setColor(alpha(ringCol, (int) ((155 - i * 16) * alpha)));
                double scale = 0.78 + i * 0.09;
                double rw = diskW * scale;
                double rh = diskH * scale;
                g.draw(new Arc2D.Double(-rw * 0.5, -rh * 0.5, rw, rh, start, 78, Arc2D.OPEN));
            }
            g.setTransform(saved);
        }

        // Jejak plasma mengorbit cepat di sekitar event horizon
        for (Ember ember : embers) {
            double r = holeR * (1.03 + (ember.orbitFactor - 1.0) * (1.0 - 0.30 * flash));
            double startDeg = (ember.angle0 + frame * ember.speed) % 360.0;
            int ea = (int) (215 * alpha * Math.max(0.22, 1.0 - (ember.orbitFactor - 1.0) * 0.35));
            if (ea <= 0) {
                continue;
            }
            g.setColor(alpha(ember.color, ea));
            g.setStroke(new BasicStroke(ember.thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Arc2D.Double(cx - r, cy - r * 0.92, r * 2.0, r * 1.84,
                    startDeg, ember.arcSpan, Arc2D.OPEN));
        }

        // Cincin foton + inti singularitas hitam pekat
        if (holeR > 2.0) {
            Color photon = flash > 0.2
                    ? blend(new Color(253, 186, 116), new Color(240, 249, 255), (flash - 0.2) / 0.8)
                    : new Color(253, 186, 116);
            g.setColor(alpha(photon, (int) (240 * alpha)));
            g.setStroke(new BasicStroke((float) Math.max(2.0, holeR * 0.10)));
            double ringR = holeR * 1.04;
            g.drawOval((int) (cx - ringR), (int) (cy - ringR), (int) (ringR * 2), (int) (ringR * 2));

            g.setColor(new Color(2, 2, 5, (int) Math.min(255, 255 * alpha)));
            g.fillOval((int) (cx - holeR), (int) (cy - holeR), (int) (holeR * 2), (int) (holeR * 2));
        }

        if (flash > 0.45) {
            double burst = (flash - 0.45) / 0.55;
            double coreR = holeR * 0.85 * burst;
            g.setColor(new Color(224, 242, 254, (int) (245 * burst)));
            g.fillOval((int) (cx - coreR), (int) (cy - coreR), (int) (coreR * 2), (int) (coreR * 2));
        }
    }

    private static Color blend(Color a, Color b, double ratio) {
        double t = clamp(ratio, 0.0, 1.0);
        int r = (int) (a.getRed() + (b.getRed() - a.getRed()) * t);
        int g = (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t);
        int al = (int) (a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t);
        return new Color(r, g, bl, al);
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    private static double smoothstep(double x) {
        double t = clamp(x, 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }

    private static double easeOutCubic(double x) {
        double t = 1.0 - clamp(x, 0.0, 1.0);
        return 1.0 - t * t * t;
    }

    private static double easeInCubic(double x) {
        double t = clamp(x, 0.0, 1.0);
        return t * t * t;
    }
}
