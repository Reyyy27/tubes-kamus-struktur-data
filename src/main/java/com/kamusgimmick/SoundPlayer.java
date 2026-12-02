package com.kamusgimmick;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.Timer;
import java.util.TimerTask;
import javax.sound.sampled.*;

public class SoundPlayer {
    public static void playSound(String fileName) {
        try {
            InputStream audioSrc = SoundPlayer.class.getResourceAsStream("/sounds/" + fileName);
            if (audioSrc == null) {
                System.err.println("File suara tidak ditemukan: " + fileName);
                return;
            }
            InputStream bufferedIn = new BufferedInputStream(audioSrc);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedIn);

            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();

            new Timer().schedule(new TimerTask() {
                @Override
                public void run() {
                    if (clip.isRunning()) {
                        clip.stop();
                    }
                    clip.close();
                }
            }, 10000);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}