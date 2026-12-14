package com.kamusgimmick.gimmick.scenes;

import com.kamusgimmick.gimmick.AbstractScene;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

/**
 * CONTOH / TEMPLATE gimmick.
 *
 * Kelas ini sengaja TIDAK didaftarkan di GimmickRegistry.RULES, jadi tidak muncul
 * secara default. Ini contoh cara membuat animasi sendiri:
 *
 *   1. Extends AbstractScene (atau implements GimmickScene).
 *   2. Isi label() dan emoji() untuk judul popup.
 *   3. Gambar apa saja di draw(Graphics2D, width, height).
 *   4. update variabel di onTick() jika perlu animasi.
 *   5. Daftarkan di GimmickRegistry:
 *          register("contoh", ContohGimmick::new, "kata-kunci");
 *   6. (Opsional) tambahkan "gimmick": "id" pada entri JSON.
 */
public final class ContohGimmick extends AbstractScene {
    @Override public String label() { return "Contoh Gimmick"; }
    @Override public String emoji() { return "✨"; }

    @Override
    public void draw(Graphics2D g, int width, int height) {
        background(g, new Color(0xEEF2FF), new Color(0xC7D2FE));

        int cx = w / 2;
        int cy = h / 2 + (int) (Math.sin(frame * 0.09) * 12);
        int size = Math.min(w, h) / 7;

        // bintang berdenyut
        double scale = 1 + Math.sin(frame * 0.15) * 0.12;
        int r = (int) (size * scale);
        g.setColor(new Color(0x4F46E5));
        int[] xs = new int[10];
        int[] ys = new int[10];
        for (int i = 0; i < 10; i++) {
            double angle = -Math.PI / 2 + i * Math.PI / 5;
            int radius = (i % 2 == 0) ? r : r / 2;
            xs[i] = cx + (int) (Math.cos(angle) * radius);
            ys[i] = cy + (int) (Math.sin(angle) * radius);
        }
        g.fillPolygon(xs, ys, 10);

        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        g.setColor(new Color(0x3730A3));
        String text = "ganti dengan animasimu sendiri :)";
        g.drawString(text, (w - g.getFontMetrics().stringWidth(text)) / 2, h - 16);
    }
}
