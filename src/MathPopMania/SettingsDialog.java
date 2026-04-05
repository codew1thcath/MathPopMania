package MathPopMania;

// Imports necessary Java AWT and Swing classes for GUI components
import java.awt.Color;           // For color management
import java.awt.Component;       // For component handling
import java.awt.Dimension;       // For size management
import java.awt.Font;           // For text styling
import java.awt.event.ActionListener;  // For button click handling

import javax.swing.Box;          // For spacing components
import javax.swing.BoxLayout;    // For layout management
import javax.swing.JButton;      // For buttons
import javax.swing.JOptionPane;  // For dialog windows
import javax.swing.JPanel;       // For containers
import javax.swing.border.EmptyBorder;  // For padding

// Defines the settings dialog class
class SettingsDialog {
    // Instance variables - store dialog state and references
    private final MathPopManiaGame game;  // Reference to main game
    private JPanel mainContentPanel;      // Main panel for settings
    private boolean isSoundVisible = false;  // Tracks if sound controls are showing
    
    // Constants for UI dimensions
    private static final int PANEL_WIDTH = 400;     // Width of settings panel
    private static final int PANEL_HEIGHT = 300;    // Height of settings panel
    private static final int BUTTON_WIDTH = 230;    // Width of buttons
    private static final int BUTTON_HEIGHT = 140;    // Height of buttons
    private static final int VERTICAL_GAP = 30;     // Spacing between elements

    // Constructor - initializes dialog with game reference
    public SettingsDialog(MathPopManiaGame game) {
        this.game = game;  // Stores game reference
        mainContentPanel = createMainContentPanel();  // Creates main panel
    }

    // Shows the settings dialog
    public void show() {
        // Creates option pane with main content
        JOptionPane optionPane = new JOptionPane(mainContentPanel, JOptionPane.PLAIN_MESSAGE);
        // Sets dialog size
        optionPane.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        // Displays dialog
        JOptionPane.showMessageDialog(game, mainContentPanel, "Settings", JOptionPane.PLAIN_MESSAGE);
    }

    // Creates main panel with settings buttons
    private JPanel createMainContentPanel() {
        // Creates new panel
        JPanel panel = new JPanel();
        // Sets vertical box layout
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.BLACK);  // Sets black background
        panel.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));  // Sets size
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));  // Adds padding

        // Creates settings buttons with their actions
        JButton tutorialButton = createSettingsButton("How to Play", e -> showTutorial());
        JButton soundButton = createSettingsButton("Sound", e -> toggleSoundControls());
        JButton aboutButton = createSettingsButton("About", e -> showAbout());

        // Adds buttons with vertical spacing
        panel.add(Box.createVerticalStrut(VERTICAL_GAP));  // Adds space
        panel.add(tutorialButton);                         // Adds tutorial button
        panel.add(Box.createVerticalStrut(VERTICAL_GAP));  // Adds space
        panel.add(soundButton);                            // Adds sound button
        panel.add(Box.createVerticalStrut(VERTICAL_GAP));  // Adds space
        panel.add(aboutButton);                            // Adds about button
        panel.add(Box.createVerticalStrut(VERTICAL_GAP));  // Adds space

        return panel;  // Returns completed panel
    }

    // Toggles between main settings and sound controls
    private void toggleSoundControls() {
        mainContentPanel.removeAll();
        
        if (!isSoundVisible) {
            // Add volume controls panel
            JPanel volumePanel = AudioSettings.createVolumeControls();
            mainContentPanel.add(volumePanel);
            
            // Sound On/Off buttons
            JButton soundOnButton = createSettingsButton("Sound On", e -> {
                if (!game.isSoundOn) {
                    game.isSoundOn = true;
                    game.startMusic();
                    ((JButton)e.getSource()).setForeground(Color.GREEN);
                    for (Component c : mainContentPanel.getComponents()) {
                        if (c instanceof JButton && ((JButton)c).getText().equals("Sound Off")) {
                            ((JButton)c).setForeground(Color.WHITE);
                        }
                    }
                }
            });

            JButton soundOffButton = createSettingsButton("Sound Off", e -> {
                if (game.isSoundOn) {
                    game.isSoundOn = false;
                    game.stopMusic();
                    ((JButton)e.getSource()).setForeground(Color.RED);
                    for (Component c : mainContentPanel.getComponents()) {
                        if (c instanceof JButton && ((JButton)c).getText().equals("Sound On")) {
                            ((JButton)c).setForeground(Color.WHITE);
                        }
                    }
                }
            });

            if (game.isSoundOn) {
                soundOnButton.setForeground(Color.GREEN);
                soundOffButton.setForeground(Color.WHITE);
            } else {
                soundOnButton.setForeground(Color.WHITE);
                soundOffButton.setForeground(Color.RED);
            }

            JButton backButton = createSettingsButton("Back", e -> toggleSoundControls());

            mainContentPanel.add(Box.createVerticalStrut(VERTICAL_GAP));
            mainContentPanel.add(soundOnButton);
            mainContentPanel.add(Box.createVerticalStrut(VERTICAL_GAP));
            mainContentPanel.add(soundOffButton);
            mainContentPanel.add(Box.createVerticalStrut(VERTICAL_GAP));
            mainContentPanel.add(backButton);
            mainContentPanel.add(Box.createVerticalStrut(VERTICAL_GAP));
        } else {
            mainContentPanel.add(Box.createVerticalStrut(VERTICAL_GAP));
            mainContentPanel.add(createSettingsButton("How to Play", e -> showTutorial()));
            mainContentPanel.add(Box.createVerticalStrut(VERTICAL_GAP));
            mainContentPanel.add(createSettingsButton("Sound", e -> toggleSoundControls()));
            mainContentPanel.add(Box.createVerticalStrut(VERTICAL_GAP));
            mainContentPanel.add(createSettingsButton("About", e -> showAbout()));
            mainContentPanel.add(Box.createVerticalStrut(VERTICAL_GAP));
        }

        isSoundVisible = !isSoundVisible;
        mainContentPanel.revalidate();
        mainContentPanel.repaint();
    }

    // Creates a styled settings button
    private JButton createSettingsButton(String text, ActionListener listener) {
        JButton button = new JButton(text);  // Creates button with text
        button.setBackground(Color.BLACK);   // Sets black background
        button.setForeground(Color.WHITE);   // Sets white text
        button.setAlignmentX(Component.CENTER_ALIGNMENT);  // Centers horizontally
        button.setPreferredSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT));  // Sets size
        button.setMaximumSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT));    // Limits size
        button.setFont(new Font("Consolas", Font.BOLD, 24));  // Sets font
        button.addActionListener(listener);  // Adds click handler
        return button;  // Returns styled button
    }

    private void showTutorial() {
        JOptionPane tutorialPane = new JOptionPane();  // Creates dialog
        tutorialPane.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));  // Sets size
        
        String tutorialText = "<html><div style='width: 360px;'><h2>How to Play Math Pop Mania</h2><br>" +
            "<strong>Objective:</strong> Enhance your math skills and improve your speed in solving math problems!<br><br>" +
            "<strong>Gameplay:</strong><br>" +
            "1. Each level presents a math question (addition, subtraction, multiplication, and division).<br>" +
            "2. Type the correct answer to pop it and earn 1 point.<br>" +
            "3. If you type the wrong answer, you will lose 1 point.<br>" +
            "4. As you answer questions correctly, a multiplier will increase your score and make the game more exciting.<br>" +
            "5. Collect power-ups to help you along the way and maximize your score!<br><br>" +
            "<strong>Tips:</strong><br>" +
            "1. Think quickly, but carefully—some levels have time limits.<br>" +
            "2. Use the sound and visuals to help with timing and focus.<br>" +
            "3. Keep practicing to improve your speed and accuracy as you level up!<br><br>" +
            "<strong>Good Luck and Have fun while enhancing your math skills!</strong></div></html>";
        JOptionPane.showMessageDialog(game, tutorialText, "How to Play", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAbout() {
        JOptionPane aboutPane = new JOptionPane();
        aboutPane.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        
        String aboutText = "<html><div style='width: 360px;'><h2>About Math Pop Mania</h2><br>" +
            "Math Pop Mania is a fun and engaging math puzzle game for players start at 7 years ages!<br><br>" +
            "Solve math problems, pop bubbles, and collect points while activating various power-ups.<br><br>" +
            "Game Development: Ms. Jennyrose Marinas and Ms. Cathlea Talagon<br>" +
            "Music: Stardew Valley OST by Summer (Nature's Cresendo)</div></html>";
        JOptionPane.showMessageDialog(game, aboutText, "About the Game", JOptionPane.INFORMATION_MESSAGE);
    }
}