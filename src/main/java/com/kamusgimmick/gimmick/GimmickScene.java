package com.kamusgimmick.gimmick;

import java.awt.Graphics2D;

/** Sebuah animasi gimmick yang digambar ke dalam panel. */
public interface GimmickScene {
    String label();
    String emoji();

    void reset(int width, int height);
    void tick();
    void draw(Graphics2D g, int width, int height);

    default boolean transparentOverlay() {
        return false;
    }

    default int fps() {
        return 30;
    }
}
