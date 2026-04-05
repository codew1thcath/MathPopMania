package MathPopMania;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class Buttons {
    public static JButton createIconButton(String iconName, int size) {
        JButton button = new JButton();
        
        // Load image using ResourceLoader
        Image originalIcon = ResourceLoader.loadImage(iconName);
        
        if (originalIcon != null) {
            // Scale the image to the desired size
            Image scaledIcon = originalIcon.getScaledInstance(size, size, Image.SCALE_SMOOTH);
            button.setIcon(new ImageIcon(scaledIcon));
        } else {
            System.err.println("Failed to load button icon: " + iconName);
        }
        
        // Configure button appearance
        button.setPreferredSize(new Dimension(size, size));
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (originalIcon != null) {
                    // Scale up by 10% on hover
                    Image hoveredIcon = originalIcon.getScaledInstance(
                        (int)(size * 1.1), 
                        (int)(size * 1.1), 
                        Image.SCALE_SMOOTH
                    );
                    button.setIcon(new ImageIcon(hoveredIcon));
                }
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (originalIcon != null) {
                    // Return to original size
                    Image normalIcon = originalIcon.getScaledInstance(
                        size, 
                        size, 
                        Image.SCALE_SMOOTH
                    );
                    button.setIcon(new ImageIcon(normalIcon));
                }
            }
        });
        
        return button;
    }
}