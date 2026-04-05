package MathPopMania;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class Sound {
    private Clip backgroundMusic;
    private boolean isSoundOn;
    private Long musicPosition;

    public Sound() {
        isSoundOn = true;
        initializeBackgroundMusic();
    }

    public void initializeBackgroundMusic() {
        try {
            File musicFile = new File("Music (2).wav");
            if (musicFile.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(musicFile);
                backgroundMusic = AudioSystem.getClip();
                backgroundMusic.open(audioStream);
                if (isSoundOn) {
                    backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void toggleSound() {
        isSoundOn = !isSoundOn;
        if (backgroundMusic != null) {
            if (isSoundOn) {
                backgroundMusic.setFramePosition(0);
                backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            } else {
                backgroundMusic.stop();
            }
        }
    }

    public void playCorrectAnswerSound() {
        if (!isSoundOn) return;
        
        try {
            File soundFile = new File("pop.wav");
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();
            
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                    try {
                        audioStream.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stopMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
            backgroundMusic.close();
        }
    }

    public void pauseMusic() {
        if (backgroundMusic != null && isSoundOn) {
            musicPosition = backgroundMusic.getMicrosecondPosition();
            backgroundMusic.stop();
        }
    }

    public void resumeMusic() {
        if (backgroundMusic != null && isSoundOn && musicPosition != null) {
            backgroundMusic.setMicrosecondPosition(musicPosition);
            backgroundMusic.start();
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }
}
  