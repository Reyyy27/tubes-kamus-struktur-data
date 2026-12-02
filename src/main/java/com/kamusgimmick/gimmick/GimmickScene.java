package com.kamusgimmick.gimmick;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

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

    default boolean fullScreenEffect() {
        return false;
    }

    default void setBackdrop(BufferedImage backdrop) { }

    default int fps() {
        return 30;
    }
}
