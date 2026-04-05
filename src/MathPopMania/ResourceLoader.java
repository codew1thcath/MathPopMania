package MathPopMania;

import javax.sound.sampled.*;
import javax.swing.ImageIcon;
import java.awt.Image;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class ResourceLoader {
    // Cache for loaded resources
    private static final Map<String, Image> imageCache = new HashMap<>();
    private static final Map<String, Clip> audioCache = new HashMap<>();

    // Resource paths
    private static final String IMAGE_PATH = "/res/image/";
    private static final String SOUND_PATH = "/res/sound/";

    // Load image from resources
    public static Image loadImage(String imageName) {
        return imageCache.computeIfAbsent(imageName, name -> {
            String path = IMAGE_PATH + name;
            try (InputStream is = new BufferedInputStream(ResourceLoader.class.getResourceAsStream(path))) {
                if (is != null) {
                    byte[] imageData = is.readAllBytes();
                    return new ImageIcon(imageData).getImage();
                }
                System.err.println("Could not find image: " + path);
                return null;
            } catch (Exception e) {
                System.err.println("Error loading image " + path + ": " + e.getMessage());
                e.printStackTrace();
                return null;
            }
        });
    }

    // Load audio clip from resources
    public static Clip loadAudio(String audioName) {
        Clip clip = audioCache.get(audioName);
        if (clip != null) {
            clip.close(); // Close existing clip to free resources
            audioCache.remove(audioName);
        }

        String path = SOUND_PATH + audioName;
        try (InputStream is = new BufferedInputStream(ResourceLoader.class.getResourceAsStream(path))) {
            if (is != null) {
                // Convert to byte array first to ensure complete loading
                byte[] audioData = is.readAllBytes();
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(
                    new java.io.ByteArrayInputStream(audioData)
                );
                
                clip = AudioSystem.getClip();
                clip.open(audioStream);
                audioCache.put(audioName, clip);
                return clip;
            }
            System.err.println("Could not find audio: " + path);
            return null;
        } catch (Exception e) {
            System.err.println("Error loading audio " + path + ": " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // Clear resource caches
    public static void clearCaches() {
        imageCache.clear();
        audioCache.values().forEach(clip -> {
            if (clip != null && clip.isOpen()) {
                clip.close();
            }
        });
        audioCache.clear();
    }
}