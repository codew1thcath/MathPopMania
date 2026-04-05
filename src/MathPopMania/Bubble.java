package MathPopMania;

// Import necessary AWT classes for graphics and visual elements
import java.awt.Color;        // For handling colors
import java.awt.Font;         // For text styling
import java.awt.FontMetrics;  // For measuring text dimensions
import java.awt.Graphics;     // For basic drawing operations
import java.awt.Graphics2D;   // For advanced 2D graphics operations
import java.awt.Image;        // For handling images
import java.awt.RenderingHints; // For improving rendering quality

// Defines a class representing a bubble in the math game
class Bubble {
    // Instance variables to store bubble properties
    private int x, y;              // Bubble's position coordinates
    private String mathProblem;    // The math problem displayed in the bubble
    private int solution;          // The correct answer to the math problem
    private Image bubbleImage;     // The image used for the bubble
    private boolean frozen;        // Flag to indicate if bubble movement is frozen
    private int currentLevel;      // Current game level
    
    // Constants for boundary constraints
    private static final int BOUNDARY_LEFT = 50;   // Left boundary limit
    private static final int BOUNDARY_RIGHT = 800; // Right boundary limit

    // Method to update bubble position
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    // Constructor to initialize a new bubble
    public Bubble(int x, int y, String mathProblem, int solution, Image bubbleImage) {
        this.x = x;
        this.y = y;
        this.mathProblem = mathProblem;
        this.solution = solution;
        this.bubbleImage = bubbleImage;
    }

    // Method to move bubble upward with speed adjustment based on level
    public void moveUp(double speedMultiplier, double baseSpeed) {
        if (!frozen) {
            // Calculate effective speed with level-based boost
            double effectiveSpeed = speedMultiplier;
            if (currentLevel >= 3) {
                effectiveSpeed *= 1.2; // 20% speed boost for level 3+
            }
            y -= 2 * effectiveSpeed; // Move bubble upward
        }
    }

    // Method for faster upward movement (power-up effect)
    public void moveUpFaster() {
        y -= 2;  // Move bubble up at increased speed
        constrainPosition(); // Ensure bubble stays within boundaries
    }

    // Helper method to keep bubble within game boundaries
    private void constrainPosition() {
        if (x < BOUNDARY_LEFT) x = BOUNDARY_LEFT;   // Prevent moving past left boundary
        if (x > BOUNDARY_RIGHT) x = BOUNDARY_RIGHT; // Prevent moving past right boundary
    }

    // Method to draw the bubble and its contents
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g; // Cast to Graphics2D for advanced features
        
        // Enable anti-aliasing for smoother graphics
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Define bubble dimensions
        int imageWidth = 240;  // Bubble width
        int imageHeight = 100; // Bubble height

        // Draw the bubble image if available
        if (bubbleImage != null) {
            g2d.drawImage(bubbleImage, x, y, imageWidth, imageHeight, null);
        }

        // Configure text appearance
        g2d.setFont(new Font("Consolas", Font.BOLD, 18));
        FontMetrics fm = g2d.getFontMetrics();
        
        // Calculate text dimensions for centering
        int textWidth = fm.stringWidth(mathProblem);
        int textHeight = fm.getHeight();
        
        // Calculate position to center text in bubble
        double textX = x + (imageWidth - textWidth) / 2;
        double textY = y + (imageHeight + textHeight) / 2.3 - fm.getDescent();
        
        // Define text outline properties
        int outlineThickness = 3; // Thickness of text outline
        
        // Draw text outline
        g2d.setColor(Color.BLACK);
        for (int i = -outlineThickness; i <= outlineThickness; i++) {
            for (int j = -outlineThickness; j <= outlineThickness; j++) {
                if (i != 0 || j != 0) {
                    g2d.drawString(mathProblem, (int) textX + i, (int) textY + j);
                }
            }
        }
        
        // Draw the main text in white
        g2d.setColor(Color.WHITE);
        g2d.drawString(mathProblem, (int) textX, (int) textY);
    }

    // Getter methods for bubble properties
    public int getX() {
        return x;
    }
    
    public int getY() {
        return y;
    }

    public int getSolution() {
        return solution;
    }
}