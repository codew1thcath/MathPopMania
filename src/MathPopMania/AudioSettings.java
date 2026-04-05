package MathPopMania;

import javax.sound.sampled.*;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;

class AudioSettings {
    private static float backgroundMusicVolume = 1.0f;
    private static float soundEffectVolume = 1.0f;
    
    // FloatControl for background music
    private static FloatControl backgroundMusicControl;
    
    // Set the background music volume control
    public static void setBackgroundMusicControl(Clip clip) {
        if (clip != null && clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            backgroundMusicControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            updateBackgroundVolume();
        }
    }
    
    // Update background music volume
    public static void setBackgroundVolume(float volume) {
        backgroundMusicVolume = volume;
        updateBackgroundVolume();
    }
    
    // Update sound effect volume
    public static void setSoundEffectVolume(float volume) {
        soundEffectVolume = volume;
    }
    
    // Get current sound effect volume
    public static float getSoundEffectVolume() {
        return soundEffectVolume;
    }
    
    // Update the background music volume using the control
    private static void updateBackgroundVolume() {
        if (backgroundMusicControl != null) {
            // Convert linear volume (0.0 to 1.0) to decibels (-80.0 to 6.0)
            float dB = (float) (Math.log10(backgroundMusicVolume) * 20.0f);
            // Clamp the value to the valid range
            dB = Math.max(backgroundMusicControl.getMinimum(), Math.min(backgroundMusicControl.getMaximum(), dB));
            backgroundMusicControl.setValue(dB);
        }
    }
    
    // Create volume control panel
    public static JPanel createVolumeControls() {
        JPanel volumePanel = new JPanel();
        volumePanel.setLayout(new BoxLayout(volumePanel, BoxLayout.Y_AXIS));
        volumePanel.setBackground(Color.BLACK);
        
        // Background music volume slider
        JLabel bgLabel = new JLabel("Background Music Volume");
        bgLabel.setForeground(Color.WHITE);
        bgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JSlider bgSlider = new JSlider(0, 100, (int)(backgroundMusicVolume * 100));
        bgSlider.setBackground(Color.BLACK);
        bgSlider.setForeground(Color.WHITE);
        bgSlider.setAlignmentX(Component.CENTER_ALIGNMENT);
        bgSlider.addChangeListener(e -> setBackgroundVolume(bgSlider.getValue() / 100.0f));
        
        // Sound effects volume slider
        JLabel sfxLabel = new JLabel("Sound Effects Volume");
        sfxLabel.setForeground(Color.WHITE);
        sfxLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JSlider sfxSlider = new JSlider(0, 100, (int)(soundEffectVolume * 100));
        sfxSlider.setBackground(Color.BLACK);
        sfxSlider.setForeground(Color.WHITE);
        sfxSlider.setAlignmentX(Component.CENTER_ALIGNMENT);
        sfxSlider.addChangeListener(e -> setSoundEffectVolume(sfxSlider.getValue() / 100.0f));
        
        // Add components to panel
        volumePanel.add(Box.createVerticalStrut(10));
        volumePanel.add(bgLabel);
        volumePanel.add(Box.createVerticalStrut(5));
        volumePanel.add(bgSlider);
        volumePanel.add(Box.createVerticalStrut(20));
        volumePanel.add(sfxLabel);
        volumePanel.add(Box.createVerticalStrut(5));
        volumePanel.add(sfxSlider);
        volumePanel.add(Box.createVerticalStrut(10));
        
        return volumePanel;
    }
}