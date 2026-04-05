package MathPopMania;

import java.awt.event.ActionEvent;      // For handling action events (button clicks, etc.)
import java.util.List;                  // For using List data structure
import java.util.ArrayList;             // For using ArrayList data structure
import java.awt.event.ActionListener;   // For listening to action events
import java.awt.event.KeyEvent;         // For handling keyboard inputs
import java.awt.event.KeyListener;      // For listening to keyboard events
import java.util.Random;                // For generating random numbers

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.Timer;

import javax.swing.*;                   // Main GUI library for creating windows and components
import java.awt.*;                      // For basic graphics operations
import java.awt.event.*;               // For handling various events
import javax.sound.sampled.*;          // For playing audio
import java.io.File;                   // For file operations
import java.io.IOException;            // For handling input/output exceptions
import java.io.InputStream;
import java.net.URL;

public class MathPopManiaGame extends JPanel implements ActionListener, KeyListener {
    private static final long serialVersionUID = 1L;
    private static final String SoundHandler = null;
    private static JComponent soundOffButton;
    private Clip backgroundMusic; // Declare the Clip to hold the background music
    Timer timer;                        // Main game timer for updates
    private ArrayList<Bubble> bubbles;  // List to store active bubbles
    private Random random;              // Random number generator
    int score;                         // Player's current score
    int timeLeft;                      // Time remaining in the game
    private boolean bubblesFrozen;      // Flag for frozen bubble state
    private int scoreMultiplier;        // Current score multiplier
    private Image backgroundImage;      // Game background
    private boolean timeBoostActivated = false;    // Time boost power-up state
    private boolean multiplierActivated = false;   // Score multiplier power-up state
    private boolean freezeActivated = false;       // Freeze power-up state
    private Timer bubbleSpawnTimer;                // Timer for spawning bubbles
    private int bubbleSpawnInterval = 2000;        // Interval between bubble spawns
    private boolean speedBoostActivated = false;   // Speed boost power-up state
    private Image cometImage;
    private Image moonImage;
    private Image ufoImage;
    private Image rocketImage;
    boolean isSoundOn = true;
    private JTextField inputField;
    private int freezePowerUpsUsed = 0; // Add this to track number of freeze power-ups used
    private static final int BUBBLE_WIDTH = 100;  // Width of bubble image
    private static final int BUBBLE_SPACING = 20; // Minimum space between bubbles
    boolean gameOver = false; // Add this field to track game state
    private Timer freezeTimer = null;
    private boolean isProcessingFreeze = false;
    private int lastTimeBoostScore = -1;
    private int lastMultiplierScore = -1;
    private int lastFreezeScore = -1;
    boolean isPaused = false;
    private JLabel pauseLabel;
    private static final int MAX_MATH_NUMBER = 12; // Maximum number for math problems
    private int difficultyLevel = 1;
    private static final double INITIAL_SPEED_MULTIPLIER = 1.0;  // Starting speed
    private static final double SPEED_INCREASE_PER_FREEZE = 0.15; // Speed increase per freeze power-up
    private static final double MAX_SPEED_MULTIPLIER = 3.0;  // Maximum speed cap
    private static final int MAX_BUBBLES_PER_SPAWN = 3;     // Maximum bubbles at once
    private static final int BUBBLE_SPAWN_BASE_INTERVAL = 2500; // Base spawn interval
    private double currentSpeedMultiplier = INITIAL_SPEED_MULTIPLIER;
    private Long musicPosition = null; // Add this field at the class level
    private int currentLevel = 1;
    private float levelTextOpacity = 1.0f;
    private boolean showLevelText = true;
    private Timer fadeTimer;
    private static final int FADE_INTERVAL = 50; // Update every 50ms
    private static final float FADE_STEP = 0.02f; // How much to reduce opacity each step
    private static final double LEVEL_SPEED_MULTIPLIER = 0.2; // Speed increase per level
    private static final double MAX_LEVEL_SPEED = 3.0; // Maximum speed cap
	private static final int MIN_SPAWN_INTERVAL = 0;
    float backgroundMusicVolume = 0.5f;  // Default to 50% volume
    float soundEffectVolume = 0.5f;      // Default to 50% volume
    private FloatControl backgroundMusicGainControl;
    private FloatControl soundEffectGainControl;
    
	public MathPopManiaGame() {
	    // Load game images from files
		backgroundImage = ResourceLoader.loadImage("gamebg.png");
		cometImage = ResourceLoader.loadImage("galaxy.png");
		moonImage = ResourceLoader.loadImage("moon.png");
		ufoImage = ResourceLoader.loadImage("ufo.png");
		rocketImage = ResourceLoader.loadImage("rocket.png");

	    // Set up the game window properties
	    this.setPreferredSize(new Dimension(800, 1000));  // Set window size
	    this.setFocusable(true);                        // Enable keyboard focus
	    this.setLayout(null);                           // Use absolute positioning for components

	    // Initialize game state variables
	    bubbles = new ArrayList<>();                    // Create list to store bubble objects
	    random = new Random();                          // Initialize random number generator
	    score = 0;                                      // Initialize player score
	    timeLeft = 60;                                  // Set game duration to 60 seconds
	    bubblesFrozen = false;                          // Bubbles start unfrozen
	    scoreMultiplier = 1;                            // Initial score multiplier
	    currentLevel = 1;                               // Start at level 1
	    showLevelText = true;                           // Show level text initially
	    levelTextOpacity = 1.0f;                        // Full opacity for level text
	    
	    showInitialLevel();                             // Display the starting level
	    
	    // Create and start the main game timer (updates every 30ms)
	    timer = new Timer(30, this);
	    timer.start();

	    // Create timer to spawn bubbles every 2 seconds
	    new Timer(2000, e -> spawnBubble()).start();

	    // Set up the input text field
	    inputField = new JTextField();
	    inputField.setFont(new Font("Arial", Font.BOLD, 36)); // Set large, bold font
	    inputField.setHorizontalAlignment(JLabel.CENTER); 
	    inputField.setEditable(true);                         // Enable user input
	    inputField.setBounds(20, 900, 760, 80);               // Position at bottom of window
	    this.add(inputField);                                 // Add to game panel

	    // Add input handlers
	    inputField.addKeyListener(this);                       // Handle keyboard input
	    inputField.addActionListener(e -> handleInput("Go"));  // Handle Enter key press

	    // Start background music if enabled
	    if (isSoundOn && backgroundMusic != null) {
	        backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);      // Loop music indefinitely
	    }

	    // Create and start timer for spawning bubbles every 2.5 seconds
	    bubbleSpawnTimer = new Timer(2500, e -> spawnBubble());
	    bubbleSpawnTimer.start();

	    // Set up pause screen label
	    pauseLabel = new JLabel("GAME PAUSED");
	    pauseLabel.setFont(new Font("Consolas", Font.BOLD, 55));    // Set font style
	    pauseLabel.setForeground(Color.WHITE);                      // White text color
	    pauseLabel.setHorizontalAlignment(JLabel.CENTER);           // Center text
	    pauseLabel.setVisible(false);                               // Initially hidden
	    pauseLabel.setBounds(110, 350, 580, 100);                     // Position in middle of screen
	    this.add(pauseLabel);                                       // Add to game panel

	    // Add ESC key handler for pausing
	    this.addKeyListener(new KeyAdapter() {
	        @Override
	        public void keyPressed(KeyEvent e) {
	            if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {         // Listen for ESC key
	                togglePause();                                   // Toggle pause state
	            }
	        }
	    });
	}
	// Method to display the initial level with fade effect
	private void showInitialLevel() {
	    // Enable level text display and set it to full opacity
	    showLevelText = true;                  // Computer sets flag to show the level text
	    levelTextOpacity = 1.0f;               // Computer sets opacity to 100% (fully visible)

	    // Stop any existing fade animation
	    if (fadeTimer != null && fadeTimer.isRunning()) {  // Computer checks if there's an active fade timer
	        fadeTimer.stop();                              // If exists, computer stops it to prevent conflicts
	    }

	    // Create new fade animation timer
	    fadeTimer = new Timer(FADE_INTERVAL, e -> {        // Computer creates timer that triggers every FADE_INTERVAL milliseconds
	        levelTextOpacity -= FADE_STEP;                 // Each tick, computer reduces opacity by FADE_STEP amount
	        if (levelTextOpacity <= 0) {                   // Computer checks if text has become fully transparent
	            levelTextOpacity = 0;                      // Computer ensures opacity doesn't go below 0
	            showLevelText = false;                     // Computer hides the level text
	            ((Timer) e.getSource()).stop();            // Computer stops the fade timer
	        }
	        repaint();                                     // Computer redraws the screen to show changes
	    });
	    fadeTimer.start();                                 // Computer starts the fade animation
	}

	// Alternative implementation of level text display with fade effect
	private void showLevelText() {
	    // Reset text display properties
	    showLevelText = true;                  // Computer enables level text visibility
	    levelTextOpacity = 1.0f;               // Computer sets text to fully visible

	    // Stop any existing fade animation
	    if (fadeTimer != null && fadeTimer.isRunning()) {  // Computer checks for running fade timer
	        fadeTimer.stop();                              // Computer stops existing timer if found
	    }

	    // Create new fade timer with explicit ActionListener
	    fadeTimer = new Timer(FADE_INTERVAL, new ActionListener() {  // Computer creates timer with traditional listener
	        @Override
	        public void actionPerformed(ActionEvent e) {    // Computer defines what happens each tick
	            levelTextOpacity -= FADE_STEP;              // Computer reduces text opacity
	            if (levelTextOpacity <= 0) {                // Computer checks if fully transparent
	                levelTextOpacity = 0;                   // Computer ensures no negative opacity
	                showLevelText = false;                  // Computer hides the text
	                ((Timer) e.getSource()).stop();         // Computer stops the timer
	                fadeTimer = null;                       // Computer removes timer reference
	            }
	            repaint();                                  // Computer redraws the screen
	        }
	    });
	    fadeTimer.start();                                  // Computer starts the fade animation
	}

	// Method to handle game pause functionality
	private void togglePause() {
	    if (!gameOver && timeLeft > 0) {                   // Computer checks if game is active
	        isPaused = !isPaused;                          // Computer toggles pause state
	        pauseLabel.setVisible(isPaused);               // Computer shows/hides pause message

	        if (isPaused) {                                // Computer checks if game is being paused
	            timer.stop();                              // Computer stops game update timer
	            bubbleSpawnTimer.stop();                   // Computer stops bubble spawning
	            if (backgroundMusic != null && isSoundOn) {        // Computer checks if music is playing
	                musicPosition = backgroundMusic.getMicrosecondPosition();  // Computer stores music position
	                backgroundMusic.stop();                        // Computer stops the music
	            }
	        } else {                                       // Computer handles unpausing
	            timer.start();                             // Computer resumes game updates
	            bubbleSpawnTimer.start();                  // Computer resumes bubble spawning
	            if (backgroundMusic != null && isSoundOn && musicPosition != null) {  // Computer checks music state
	                backgroundMusic.setMicrosecondPosition(musicPosition);  // Computer resumes music from saved position
	                backgroundMusic.start();                       // Computer starts playing music
	                if (isSoundOn) {                              // Computer checks if sound is enabled
	                    backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);  // Computer sets music to loop indefinitely
	                }
	            }
	        }

	        repaint();                                     // Computer redraws the screen
	    }
	}

 // Update handleInput method to check additional conditions
	private void handleInput(String command) {
	    // First, check if game is in a state where input should be ignored
	    // If game is over OR time has run out OR game is paused, exit the method immediately
	    if (gameOver || timeLeft <= 0 || isPaused) return;

	    // Use switch expression to handle different types of input commands
	    switch (command) {
	        case "Del" -> {
	            // Handle delete command
	            String text = inputField.getText();      // Get current text from input field
	            if (!text.isEmpty()) {                  // Check if there's text to delete
	                // Remove last character by taking substring from start to (length-1)
	                inputField.setText(text.substring(0, text.length() - 1));
	            }
	        }
	        case "Go" -> {
	            // Handle submission command
	            // If input field is empty, exit this case immediately
	            if (inputField.getText().isEmpty()) return;
	            
	            // Store current input text and clear the input field
	            String answerText = inputField.getText();
	            inputField.setText("");

	            try {
	                // Convert input string to integer
	                int answer = Integer.parseInt(answerText);
	                // Flag to track if we found a matching bubble
	                boolean foundCorrectBubble = false;

	                // Loop through all bubbles to find matching answer
	                for (int i = 0; i < bubbles.size(); i++) {
	                    Bubble bubble = bubbles.get(i);  // Get bubble at current index
	                    if (bubble.getSolution() == answer) {  // Check if bubble's solution matches
	                        bubbles.remove(i);           // Remove the matched bubble
	                        score += 1 * scoreMultiplier;  // Increase score with multiplier
	                        foundCorrectBubble = true;   // Set flag to true
	                        playCorrectAnswerSound();    // Play success sound
	                        
	                        // Check if power-ups should be applied
	                        // Only if this score hasn't already triggered a power-up
	                        if (score != lastTimeBoostScore && 
	                            score != lastMultiplierScore && 
	                            score != lastFreezeScore) {
	                            applyPowerUps();         // Apply any earned power-ups
	                            
	                            // Update the scores at which power-ups were last activated
	                            if (score % 10 == 0) lastTimeBoostScore = score;    // Time boost every 10 points
	                            if (score % 20 == 0) lastMultiplierScore = score;   // Multiplier every 20 points
	                            if (score % 30 == 0) lastFreezeScore = score;       // Freeze every 30 points
	                        }
	                        break;  // Exit loop after finding and handling correct bubble
	                    }
	                }

	                // If no matching bubble was found, decrease score (minimum 0)
	                if (!foundCorrectBubble) {
	                    score = Math.max(0, score - 1);
	                }
	            } catch (NumberFormatException ex) {
	                // If input cannot be converted to integer, silently ignore the error
	            }
	        }
	        // For any other command, append it to the current input text
	        default -> inputField.setText(inputField.getText() + command);
	    }
	}


	private void applyPowerUps() {
	    // PART 1: TIME BOOST POWER-UP
	    // Computer checks if score is divisible by 10 (using modulo %), greater than 0, and time boost isn't already active
	    if ((score % 10 == 0) && score > 0 && !timeBoostActivated) {
	        // If conditions are met, add 5 seconds to remaining time
	        timeLeft += 5;
	        // Set flag to prevent multiple activations
	        timeBoostActivated = true;
	        // Create a timer that will run once after 5000 milliseconds (5 seconds)
	        Timer timeBoostTimer = new Timer(5000, e -> {
	            // After 5 seconds, reset the activation flag
	            timeBoostActivated = false;
	            // Stop this timer to free up resources
	            ((Timer)e.getSource()).stop();
	        });
	        // Configure timer to run only once
	        timeBoostTimer.setRepeats(false);
	        // Begin the countdown
	        timeBoostTimer.start();
	    }

	    // PART 2: SCORE MULTIPLIER POWER-UP
	    // Computer checks if score is divisible by 20, greater than 0, and multiplier isn't already active
	    if ((score % 20 == 0) && score > 0 && !multiplierActivated) {
	        // Double the score multiplier
	        scoreMultiplier = 2;
	        // Set flag to prevent multiple activations
	        multiplierActivated = true;
	        // Create a timer that will run once after 8000 milliseconds (8 seconds)
	        Timer multiplierTimer = new Timer(8000, e -> {
	            // After 8 seconds, reset multiplier to normal
	            scoreMultiplier = 1;
	            // Reset the activation flag
	            multiplierActivated = false;
	            // Stop this timer to free up resources
	            ((Timer)e.getSource()).stop();
	        });
	        // Configure timer to run only once
	        multiplierTimer.setRepeats(false);
	        // Begin the countdown
	        multiplierTimer.start();
	    }

	    // PART 3: FREEZE POWER-UP
	    // Computer checks if score is divisible by 30, greater than 0, freeze isn't active, and not currently processing a freeze
	    if ((score % 30 == 0) && score > 0 && !freezeActivated && !isProcessingFreeze) {
	        // Set processing flag to prevent concurrent freeze operations
	        isProcessingFreeze = true;
	        
	        // If there's an existing freeze timer running, stop it
	        if (freezeTimer != null && freezeTimer.isRunning()) {
	            freezeTimer.stop();
	        }

	        // Activate freeze effect
	        bubblesFrozen = true;
	        freezeActivated = true;
	        // Increment counter for number of freeze power-ups used
	        freezePowerUpsUsed++;
	        
	        // Increment level and prepare level transition effects
	        currentLevel++;
	        showLevelText = true;
	        levelTextOpacity = 1.0f;
	        
	        // Calculate speed increase based on current level (capped at MAX_LEVEL_SPEED)
	        double levelSpeedBonus = Math.min((currentLevel - 1) * LEVEL_SPEED_MULTIPLIER, MAX_LEVEL_SPEED);
	        
	        // Calculate new overall speed multiplier combining various factors
	        currentSpeedMultiplier = Math.min(
	            INITIAL_SPEED_MULTIPLIER + 
	            (SPEED_INCREASE_PER_FREEZE * freezePowerUpsUsed) +
	            levelSpeedBonus,
	            MAX_SPEED_MULTIPLIER
	        );

	        // Apply extra speed boost for level 3 and higher
	        if (currentLevel >= 3) {
	            currentSpeedMultiplier = Math.min(currentSpeedMultiplier * 1.2, MAX_SPEED_MULTIPLIER);
	        }

	        // Calculate and set new bubble spawn interval based on speed
	        int newInterval = (int)(BUBBLE_SPAWN_BASE_INTERVAL / currentSpeedMultiplier);
	        bubbleSpawnTimer.setDelay(Math.max(newInterval, MIN_SPAWN_INTERVAL));

	        // Stop existing fade effect if running
	        if (fadeTimer != null && fadeTimer.isRunning()) {
	            fadeTimer.stop();
	        }
	        
	        // Create new timer for fade effect
	        fadeTimer = new Timer(FADE_INTERVAL, e -> {
	            // Gradually reduce opacity of level text
	            levelTextOpacity -= FADE_STEP;
	            if (levelTextOpacity <= 0) {
	                // When fully transparent, hide text and clean up
	                levelTextOpacity = 0;
	                showLevelText = false;
	                ((Timer)e.getSource()).stop();
	                fadeTimer = null;
	            }
	            // Request screen update
	            repaint();
	        });
	        // Start fade effect
	        fadeTimer.start();

	        // Create timer for freeze duration
	        freezeTimer = new Timer(5000, e -> {
	            // After 5 seconds, deactivate freeze effect
	            bubblesFrozen = false;
	            freezeActivated = false;
	            isProcessingFreeze = false;
	            // Spawn new bubble when freeze ends
	            spawnBubble();
	            // Stop this timer
	            ((Timer)e.getSource()).stop();
	        });
	        // Configure timer to run only once
	        freezeTimer.setRepeats(false);
	        // Begin the countdown
	        freezeTimer.start();
	    }
	}

    // Update the spawnBubble method for consistent difficulty
	private void spawnBubble() {
	    // First, computer checks if game is over, bubbles are frozen, or game is paused
	    // If any condition is true, method exits immediately with no action
	    if (gameOver || bubblesFrozen || isPaused) return;

	    // Calculate usable game width by subtracting bubble width from total width
	    // This ensures bubbles don't spawn outside game boundaries
	    int gameWidth = getWidth() - BUBBLE_WIDTH;

	    // Create empty list to track x-positions of spawned bubbles
	    // This prevents bubbles from overlapping
	    List<Integer> usedXPositions = new ArrayList<>();

	    // Calculate how many bubbles to spawn based on difficulty level
	    // Math.min ensures number doesn't exceed MAX_BUBBLES_PER_SPAWN
	    int currentBubblesPerSpawn = Math.min(1 + (difficultyLevel / 2), MAX_BUBBLES_PER_SPAWN);

	    // Calculate width available for bubbles, accounting for spacing between them
	    int usableWidth = gameWidth - (BUBBLE_SPACING * (currentBubblesPerSpawn - 1));

	    // Loop to create specified number of bubbles
	    for (int i = 0; i < currentBubblesPerSpawn; i++) {
	        // Generate x-position for bubble
	        int x;
	        do {
	            // Random x position within game width, adjusted to center bubble
	            x = random.nextInt(gameWidth - BUBBLE_WIDTH) + BUBBLE_WIDTH / 2;
	        } while (isPositionTooClose(x, usedXPositions));  // Keep trying until valid position found
	        
	        // Record this position to avoid future overlaps
	        usedXPositions.add(x);

	        // Set y position with slight random variation for visual interest
	        // 600 is base height, varies by ±10 pixels
	        int y = 600 + random.nextInt(20) - 10;

	        // Generate numbers for math problem based on difficulty
	        // Higher difficulty = larger numbers, capped at MAX_MATH_NUMBER
	        int maxNum = Math.min(5 + difficultyLevel, MAX_MATH_NUMBER);
	        int num1 = random.nextInt(maxNum) + 1;  // +1 ensures no zero values
	        int num2 = random.nextInt(maxNum) + 1;

	        // Define possible math operations
	        String[] operations = {"+", "-", "*", "/"};
	        // Randomly select one operation
	        String operation = operations[random.nextInt(operations.length)];

	        // Variables to store the problem text and answer
	        String mathProblem;
	        int solution;
	        Image bubbleImage = null;

	        // Create math problem based on selected operation
	        switch (operation) {
	            case "-" -> {
	                // For subtraction, ensure first number is larger
	                // to avoid negative results
	                if (num1 < num2) {
	                    int temp = num1;
	                    num1 = num2;
	                    num2 = temp;
	                }
	                mathProblem = num1 + " - " + num2;
	                solution = num1 - num2;
	                bubbleImage = moonImage;
	            }
	            case "*" -> {
	                // Multiplication uses numbers as-is
	                mathProblem = num1 + " * " + num2;
	                solution = num1 * num2;
	                bubbleImage = ufoImage;
	            }
	            case "/" -> {
	                // For division, multiply numbers first then divide
	                // This ensures clean division with no remainders
	                num1 = num1 * num2;
	                mathProblem = num1 + " / " + num2;
	                solution = num1 / num2;
	                bubbleImage = rocketImage;
	            }
	            default -> {
	                // Addition is the default operation
	                mathProblem = num1 + " + " + num2;
	                solution = num1 + num2;
	                bubbleImage = cometImage;
	            }
	        }

	        // Create new bubble object with calculated values
	        Bubble bubble = new Bubble(x, y, mathProblem, solution, bubbleImage);
	        // Add bubble to game's collection of active bubbles
	        bubbles.add(bubble);
	    }
	}

	//  Position Checking
	private boolean isPositionTooClose(int newX, List<Integer> usedPositions) {
	    // Computer first defines minimum allowed distance between bubbles
	    // by adding bubble width and required spacing
	    int minDistance = BUBBLE_WIDTH + BUBBLE_SPACING;

	    // Computer loops through each X position that's already being used
	    for (int usedX : usedPositions) {
	        // For each position, calculate absolute difference between new and used position
	        // Math.abs ensures we get positive distance regardless of which position is larger
	        if (Math.abs(newX - usedX) < minDistance) {
	            // If distance is less than minimum, immediately return true (too close)
	            return true;
	        }
	    }
	    // If we checked all positions and found none too close, return false
	    return false;
	}

	//  Graphics Rendering
	@Override
	protected void paintComponent(Graphics g) {
	    // First, call parent class's paint method to handle basic component drawing
	    super.paintComponent(g);
	    
	    // Draw background image, stretching it to fill the entire component
	    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);

	    // BUBBLE DRAWING SECTION
	    // Loop through collection of bubbles and tell each to draw itself
	    for (Bubble bubble : bubbles) {
	        bubble.draw(g);
	    }

	    // SCORE AND TIMER DISPLAY SECTION
	    // Set text color to white and configure font
	    g.setColor(Color.WHITE);
	    g.setFont(new Font("Consolas", Font.BOLD, 34));
	    
	    // Load and draw score and timer icons
	    Image scoreIcon = ResourceLoader.loadImage("check.png");
	    Image timerIcon = ResourceLoader.loadImage("timer.png");
	    
	    // Draw score section on left side
        g.drawImage(scoreIcon, 10, 10, 60, 60, this);
	    g.drawString("" + score, 70, 50);
	    
	    // Draw timer section on right side
	    String timeText = "" + timeLeft + "s";
	    // Calculate width of timer text to position it correctly
	    int textWidth = g.getFontMetrics().stringWidth(timeText);
        g.drawImage(timerIcon, getWidth() - textWidth - 50, 15, 45, 50, this);
	    g.drawString(timeText, getWidth() - textWidth - 8, 50);

	    // LEVEL TEXT SECTION
	    // Only process if text should be shown and is still visible
	    if (showLevelText && levelTextOpacity > 0) {
	        // Create new graphics context for advanced rendering
	        Graphics2D g2d = (Graphics2D) g.create();
	        try {
	            // Enable anti-aliasing for smoother text
	            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
	                               RenderingHints.VALUE_ANTIALIAS_ON);
	            
	            // Set up large bold font for level text
	            Font levelFont = new Font("Consolas", Font.BOLD, 90);
	            g2d.setFont(levelFont);
	            
	            // Create semi-transparent white color based on current opacity
	            Color textColor = new Color(1f, 1f, 1f, levelTextOpacity);
	            
	            // Calculate position to center the text
	            String levelText = "LEVEL " + currentLevel;
	            FontMetrics fm = g2d.getFontMetrics();
	            int levelTextWidth = fm.stringWidth(levelText);
	            int x = (getWidth() - levelTextWidth) / 2;
	            int y = getHeight() / 2;
	            
	            // Draw shadow effect slightly offset
	            g2d.setColor(new Color(0, 0, 0, levelTextOpacity * 0.5f));
	            g2d.drawString(levelText, x + 2, y + 2);
	            
	            // Draw main text
	            g2d.setColor(textColor);
	            g2d.drawString(levelText, x, y);
	        } finally {
	            // Clean up graphics context to prevent memory leaks
	            g2d.dispose();
	        }
	    }
	}
	
    @Override
 // Method that runs on each game tick
 // This method is automatically called by the game timer on each "tick" of the game loop
    public void actionPerformed(ActionEvent e) {
        // Computer first checks three boolean conditions using logical AND (&&) to ensure game is in playable state
        // If any condition is false, the code block is skipped
        if (!gameOver && !bubblesFrozen && !isPaused) {
            // Creates a counting loop that will process each bubble in the ArrayList
            // Computer starts at 0 and continues until it reaches the last bubble index
            for (int i = 0; i < bubbles.size(); i++) {
                // Retrieves the bubble object at current index i and stores it in a temporary variable
                // This makes it easier to work with the bubble's properties
                Bubble bubble = bubbles.get(i);
                
                // Checks if there's still time remaining in the game round
                // Only processes bubble movement if time is greater than 0
                if (timeLeft > 0) {
                    // Creates a local variable to store the current speed, which might be modified by power-ups
                    // Computer uses this for calculations instead of directly modifying the base speed
                    double effectiveSpeed = currentSpeedMultiplier;
                    
                    // Checks if speed boost power-up is currently active
                    if (speedBoostActivated) {
                        // Multiplies the effective speed by 1.2, increasing it by 20%
                        // Computer performs floating-point multiplication
                        effectiveSpeed *= 1.2;
                    }
                    
                    // Calls the bubble's movement method with both the calculated speed and base speed
                    // Computer uses these values to update the bubble's position
                    bubble.moveUp(effectiveSpeed, currentSpeedMultiplier);

                    // Checks if bubble has moved above the visible screen (-50 pixels)
                    if (bubble.getY() < -50) {
                        // Removes the bubble from the ArrayList if it's off screen
                        bubbles.remove(i);
                        // Decrements the loop counter since the list is now shorter
                        // This prevents skipping the next bubble after removal
                        i--;
                    }
                }
            }
        }
        // Tells the computer to redraw the game screen with updated positions
        // This creates smooth animation by refreshing the display
        repaint();
    }

    public void setBackgroundMusicVolume(float volume) {
        this.backgroundMusicVolume = volume;
        if (backgroundMusic != null && backgroundMusic.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            backgroundMusicGainControl = (FloatControl) backgroundMusic.getControl(FloatControl.Type.MASTER_GAIN);
            // Reduce the background music range to be quieter overall
            float dB = (float) (Math.log(volume) / Math.log(10.0) * 20.0);
            // Limit maximum volume and reduce the overall range
            dB = Math.min(dB, 0.0f); // Cap at 0 dB
            dB -= 10.0f; // Reduce by additional 10 dB
            backgroundMusicGainControl.setValue(Math.max(-80.0f, Math.min(dB, 0.0f)));
        }
    }

    // Updated method to control sound effect volume
    public void setSoundEffectVolume(float volume) {
        this.soundEffectVolume = volume;
    }
    
    // Method to set up the background music system when the game starts
    void initializeBackgroundMusic() {
        try {
            backgroundMusic = ResourceLoader.loadAudio("Music (2).wav");
            if (backgroundMusic != null) {
                setBackgroundMusicVolume(backgroundMusicVolume);
                if (isSoundOn) {
                    backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // Method that switches the sound state between on and off
    public void toggleSound() {
        // Inverts the current sound state using logical NOT operator
        isSoundOn = !isSoundOn;
        // Verifies that the background music clip exists before trying to use it
        if (backgroundMusic != null) {
            // Checks if sound is being turned on
            if (isSoundOn) {
                // Resets playback position to start of audio
                backgroundMusic.setFramePosition(0);
                // Starts playing music in loop
                backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            } else {
                // Stops music playback if sound is being turned off
                backgroundMusic.stop();
            }
        }
    }

    // Method to completely stop music and release resources
    public void stopMusic() {
        // Checks if music clip exists before attempting to stop it
        if (backgroundMusic != null) {
            // Stops the current playback
            backgroundMusic.stop();
            // Releases system resources used by the clip
            backgroundMusic.close();
        }
    }

    // Method to safely start playing background music
    public void startMusic() {
        // Verifies all required conditions are met before starting music
        if (backgroundMusic != null && isSoundOn && !isPaused) {
            // Uses try-catch to handle potential audio playback errors
            try {
                // Resets to beginning of audio file
                backgroundMusic.setFramePosition(0);
                // Starts continuous loop playback
                backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            } catch (Exception e) {
                // Logs any errors that occur during playback
                System.err.println("Error starting music: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // Method to play a sound effect when player answers correctly
    private void playCorrectAnswerSound() {
        if (!isSoundOn) return;
        
        try {
            Clip clip = ResourceLoader.loadAudio("pop.wav");
            if (clip != null) {
                // Apply volume control for sound effects
                if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    soundEffectGainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                    float dB = (float) (Math.log(soundEffectVolume) / Math.log(10.0) * 20.0);
                    dB = Math.min(dB + 5.0f, 6.0f);
                    soundEffectGainControl.setValue(Math.max(-80.0f, dB));
                }
                
                clip.start();
                clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
            }
        } catch (Exception e) {
            System.err.println("Error playing correct answer sound: " + e.getMessage());
            e.printStackTrace();
        }
    }


    // Required method for KeyListener interface - handles typed characters
    @Override
    public void keyTyped(KeyEvent e) {
        // Left empty as typed characters aren't used in game
    }

    // Required method for KeyListener interface - handles key press events
    @Override
    public void keyPressed(KeyEvent e) {
        // Checks if ESC key was pressed
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            // Toggles game pause state
            togglePause();
        } 
        // Checks if right arrow key was pressed
        else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            // Initiates game exit sequence
            handleExitAttempt();
        }
    }

    // Required method for KeyListener interface - handles key release events
    @Override
    public void keyReleased(KeyEvent e) {
        // Left empty as key releases aren't used in game
    }

    // Method to handle player attempts to exit the game
    private void handleExitAttempt() {
        // Pauses game if it isn't already paused
        if (!isPaused) {
            togglePause();
        }
        
        // Shows dialog box asking player to confirm exit
        // Stores player's choice (Yes/No) in variable
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to exit?",
            "Exit Game",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        // Processes player's choice
        if (choice == JOptionPane.YES_OPTION) {
            // Gets parent container (main game window)
            Container parent = this.getParent();
            if (parent != null) {
                // Gets layout manager for switching screens
                CardLayout cl = (CardLayout) parent.getLayout();
                // Shows main menu screen
                cl.show(parent, "StartMenu");
                
                // Resets all game state variables
                resetGame();
                // Stops background music
                stopMusic();
            }
        } else {
            // If player chooses not to exit, unpauses game
            togglePause();
        }
    }

    // Method to reset all game variables to starting values
    public void resetGame() {
        // Resets score to 0
        score = 0;
        // Resets game timer to 60 seconds
        timeLeft = 60;
        // Removes all bubbles from game
        bubbles.clear();
        // Resets frozen state
        bubblesFrozen = false;
        // Resets score multiplier to 1
        scoreMultiplier = 1;
        // Resets bubble movement speed
        currentSpeedMultiplier = INITIAL_SPEED_MULTIPLIER;
        // Resets power-up usage counter
        freezePowerUpsUsed = 0;
        // Deactivates all power-ups
        timeBoostActivated = false;
        multiplierActivated = false;
        freezeActivated = false;
        speedBoostActivated = false;
        // Resets game state flags
        gameOver = false;
        isProcessingFreeze = false;
        // Resets power-up tracking variables
        lastTimeBoostScore = -1;
        lastMultiplierScore = -1;
        lastFreezeScore = -1;
        // Resets pause state
        isPaused = false;
        pauseLabel.setVisible(false);
        // Resets level information
        currentLevel = 1;
        showLevelText = true;
        levelTextOpacity = 1.0f;
        
        // Shows level indicator
        showLevelText();
        
        // Stops freeze effect timer if running
        if (freezeTimer != null && freezeTimer.isRunning()) {
            freezeTimer.stop();
        }
        
        // Resets bubble spawn timer to initial interval
        bubbleSpawnTimer.setDelay(BUBBLE_SPAWN_BASE_INTERVAL);
        bubbleSpawnTimer.restart();
        
        // Clears any text in input field
        inputField.setText("");
    }

    // Main method - program entry point
    public static void main(String[] args) {
        try {
            // Creates instance of game logic class
            MathPopManiaGame game = new MathPopManiaGame();
            // Creates instance of game user interface
            GameUI gameUI = new GameUI(game);
            
            // Creates main game window
            JFrame frame = new JFrame("Math Pop Mania");
            // Sets window to close program when X button clicked
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            // Prevents window resizing
            frame.setResizable(false);
            // Adds game interface to window
            frame.add(gameUI.createMainPanel());
            
            // Try to load and set the icon
            try {
                Image iconImage = ResourceLoader.loadImage("logo.png");
                if (iconImage != null) {
                    frame.setIconImage(iconImage);
                }
            } catch (Exception e) {
                System.err.println("Note: Could not load window icon");
            }
            
            // Sizes window to fit contents
            frame.pack();
            // Centers window on screen
            frame.setLocationRelativeTo(null);
            // Makes window visible
            frame.setVisible(true);
            
        } catch (Exception e) {
            System.err.println("Error starting game: " + e.getMessage());
            e.printStackTrace();
        }
    }
}