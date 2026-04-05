package MathPopMania;

// Imports necessary Java Swing and AWT libraries for GUI components
import javax.swing.*;  // Provides basic GUI components like JPanel, JButton
import java.awt.*;    // Provides layout managers and basic GUI tools like BorderLayout

// Defines a class named GameUI to handle the game's user interface
class GameUI {
    // Private instance variables - only accessible within this class
    private MathPopManiaGame game;        // Stores reference to main game instance
    private JPanel mainPanel;             // Main container panel for all UI elements
    private static final int BUTTON_SIZE = 130;  // Constant for button dimensions

    // Constructor - initializes GameUI with a game instance
    public GameUI(MathPopManiaGame game) {
        this.game = game;                         // Stores reference to game
        this.mainPanel = new JPanel(new CardLayout());  // Creates main panel with card layout for switching screens
    }

    // Creates and returns the main panel containing all game screens
    public JPanel createMainPanel() {
        ImagePanel startMenu = createStartMenu();          // Creates start menu screen
        mainPanel.add(startMenu, "StartMenu");            // Adds start menu with identifier
        mainPanel.add(game, "Game");                      // Adds game screen with identifier
        return mainPanel;                                 // Returns completed panel
    }

    // Creates the start menu screen with background and buttons
    private ImagePanel createStartMenu() {
        // Loads background image from file
    	Image startMenuBackground = ResourceLoader.loadImage("intro.png");
        // Creates panel with background image
        ImagePanel startMenu = new ImagePanel(startMenuBackground);
        // Creates panel containing buttons
        JPanel buttonPanel = createButtonPanel();
        
        // Sets up layout for start menu
        startMenu.setLayout(new BorderLayout());                  // Uses border layout for positioning
        JPanel centeringPanel = new JPanel(new BorderLayout());  // Creates panel to center buttons
        centeringPanel.setOpaque(false);                         // Makes panel transparent
        centeringPanel.add(buttonPanel, BorderLayout.CENTER);    // Adds buttons in center
        centeringPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 50, 0));  // Adds bottom padding
        startMenu.add(centeringPanel, BorderLayout.SOUTH);       // Adds centered buttons to bottom
        
        return startMenu;  // Returns completed start menu
    }

    // Creates panel containing main menu buttons
    private JPanel createButtonPanel() {
        // Creates new panel for buttons
        JPanel buttonPanel = new JPanel();
        // Sets layout with centered flow and spacing
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 50, 265));
        buttonPanel.setOpaque(false);  // Makes panel transparent

        // Creates three main buttons with icons using ResourceLoader
        JButton settingsButton = Buttons.createIconButton("settings.png", BUTTON_SIZE);
        JButton startButton = Buttons.createIconButton("start.png", BUTTON_SIZE);
        JButton exitButton = Buttons.createIconButton("exit.png", BUTTON_SIZE);

        // Add tooltips for better accessibility
        settingsButton.setToolTipText("Settings");
        startButton.setToolTipText("Start Game");
        exitButton.setToolTipText("Exit Game");

        // Sets up action listeners for buttons
        setupButtonListeners(settingsButton, startButton, exitButton);
        
        // Adds buttons to panel
        buttonPanel.add(settingsButton);
        buttonPanel.add(startButton);
        buttonPanel.add(exitButton);

        return buttonPanel;
    }

    // Sets up action listeners for main menu buttons
    private void setupButtonListeners(JButton settingsButton, JButton startButton, JButton exitButton) {
        // Shows settings dialog when settings button clicked
        settingsButton.addActionListener(e -> new SettingsDialog(game).show());
        // Starts game when start button clicked
        startButton.addActionListener(e -> handleGameStart());
        // Handles exit when exit button clicked
        exitButton.addActionListener(e -> handleExit());
    }

    // Handles game start process
    private void handleGameStart() {
        // Gets card layout and switches to game screen
        CardLayout cl = (CardLayout) mainPanel.getLayout();
        cl.show(mainPanel, "Game");

        // Initializes game state
        game.resetGame();           // Resets game variables
        game.timer.start();         // Starts game timer
        game.initializeBackgroundMusic();  // Sets up music
        game.startMusic();          // Starts playing music
        
        startGameTimer();           // Starts countdown timer
    }

    // Sets up and starts game countdown timer
    private void startGameTimer() {
        // Creates timer that ticks every second (1000ms)
        Timer gameTimer = new Timer(1000, e -> {
            if (!game.isPaused && game.timeLeft > 0) {
                game.timeLeft--;  // Decrements time if game active
            } else if (game.timeLeft <= 0) {
                handleGameOver((Timer) e.getSource());  // Ends game when time runs out
            }
        });
        gameTimer.start();  // Starts the timer
    }

    // Handles game over state
    private void handleGameOver(Timer gameTimer) {
        gameTimer.stop();     // Stops the countdown timer
        game.gameOver = true; // Sets game over state
        game.stopMusic();     // Stops background music
        
        // Shows game over dialog with score and replay option
        int choice = JOptionPane.showConfirmDialog(
            game,
            "Time's up! Your final score is: " + game.score + "\nDo you want to play again?",
            "Game Over",
            JOptionPane.YES_NO_OPTION
        );

        // Handles player's choice
        if (choice == JOptionPane.YES_OPTION) {
            restartGame(gameTimer);  // Restarts game if yes
        } else {
            // Returns to main menu if no
            CardLayout cl = (CardLayout) mainPanel.getLayout();
            cl.show(mainPanel, "StartMenu");
        }
    }

    // Restarts game with fresh state
    private void restartGame(Timer gameTimer) {
        game.resetGame();                 // Resets game variables
        game.timeLeft = 60;               // Resets timer
        game.gameOver = false;            // Clears game over state
        game.timer.start();               // Starts game timer
        game.initializeBackgroundMusic(); // Reinitializes music
        game.startMusic();                // Starts music
        gameTimer.start();                // Starts countdown timer
    }

    // Handles exit button click
    private void handleExit() {
        // Shows confirmation dialog
        int choice = JOptionPane.showConfirmDialog(
            game,
            "Are you sure you want to exit?",
            "Exit Game",
            JOptionPane.YES_NO_OPTION
        );
        // Exits application if confirmed
        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);  // Closes the application
        }
    }
}