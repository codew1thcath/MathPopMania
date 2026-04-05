package MathPopMania;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;

class Game {
    private static boolean isPaused = false;
    private long startTime;
    private long pauseStartTime;
    private long totalPausedTime = 0;
    
    // Constructor
    public Game() {
        startTime = System.currentTimeMillis();
    }

    public void togglePause() {
        isPaused = !isPaused;
        if (isPaused) {
            // Store the time when we paused
            pauseStartTime = System.currentTimeMillis();
        } else {
            // Add the duration of this pause to total paused time
            totalPausedTime += System.currentTimeMillis() - pauseStartTime;
        }
    }

    public boolean isPaused() {
        return isPaused;
    }

    // Get elapsed time in seconds, excluding paused time
    public int getElapsedTime() {
        if (isPaused) {
            return (int)((pauseStartTime - startTime - totalPausedTime) / 1000);
        }
        return (int)((System.currentTimeMillis() - startTime - totalPausedTime) / 1000);
    }

    public void drawPauseOverlay(Graphics g) {
        if (!isPaused) return;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Semi-transparent overlay
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(0, 0, 800, 600); // Adjust size to match your game window

        // Draw pause text
        g2d.setFont(new Font("Arial", Font.BOLD, 48));
        String pauseText = "GAME PAUSED";
        String subText = "Press 'P' to Resume";
        
        // Get metrics for text centering
        FontMetrics fm = g2d.getFontMetrics();
        Rectangle2D rect = fm.getStringBounds(pauseText, g2d);
        
        int x = (800 - (int)rect.getWidth()) / 2;
        int y = (600 - (int)rect.getHeight()) / 2;

        // Draw main pause text with outline
        g2d.setColor(Color.BLACK);
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                g2d.drawString(pauseText, x + i, y + j);
            }
        }
        g2d.setColor(Color.WHITE);
        g2d.drawString(pauseText, x, y);

        // Draw subtext
        g2d.setFont(new Font("Arial", Font.PLAIN, 24));
        fm = g2d.getFontMetrics();
        rect = fm.getStringBounds(subText, g2d);
        x = (800 - (int)rect.getWidth()) / 2;
        y += 50;

        g2d.setColor(Color.WHITE);
        g2d.drawString(subText, x, y);
    }
}