package MathPopMania;

// Imports Graphics class from AWT package, used for drawing operations
import java.awt.Graphics;
// Imports Image class from AWT package, used to handle image objects
import java.awt.Image;

// Imports JPanel from Swing package, which we'll extend to create our custom panel
import javax.swing.JPanel;

// Creates a custom JPanel class that can display a background image
class ImagePanel extends JPanel {
    // Unique identifier for serialization, required when extending JPanel
    // Helps maintain version compatibility when serializing the class
    private static final long serialVersionUID = 1L;

    // Instance variable to store the background image that will be displayed
    private Image backgroundImage;

    // Constructor that takes an Image parameter and initializes the panel
    // @param image - The image to be used as background
    public ImagePanel(Image image) {
        this.backgroundImage = image;
    }

    // Overrides the paintComponent method from JPanel
    // This method is called automatically when the panel needs to be redrawn
    // @param g - The Graphics object used for drawing
    @Override
    protected void paintComponent(Graphics g) {
        // Calls the parent class's paintComponent method to ensure proper painting
        super.paintComponent(g);
        
        // Checks if backgroundImage exists to avoid NullPointerException
        if (backgroundImage != null) {
            // Draws the background image starting at coordinates (0,0)
            // and stretches it to fill the entire panel using getWidth() and getHeight()
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}