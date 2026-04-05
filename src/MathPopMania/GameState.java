package MathPopMania;

// Declares a public class named GameState - computer creates a new class template that other classes can access
public class GameState {
    // Private instance variables - computer allocates memory for each variable, only accessible within this class
    private int score;              // Stores game score as integer
    private int timeLeft;           // Stores remaining time as integer
    private boolean bubblesFrozen;  // Stores freeze state as true/false
    private int scoreMultiplier;    // Stores current score multiplier as integer
    private boolean gameOver;       // Stores game over state as true/false
    private boolean isPaused;       // Stores pause state as true/false
    private int currentLevel;       // Stores current level as integer
    private double currentSpeedMultiplier;  // Stores speed multiplier as decimal number

    // Constructor - computer calls this when creating new GameState object
    public GameState() {
        // Calls resetState method to initialize all variables
        resetState();
    }

    // Public method to reset all game variables - can be called from other classes
    public void resetState() {
        score = 0;                    // Computer sets score to 0
        timeLeft = 60;                // Computer sets time to 60
        bubblesFrozen = false;        // Computer sets freeze state to false
        scoreMultiplier = 1;          // Computer sets multiplier to 1
        gameOver = false;             // Computer sets game over to false
        isPaused = false;             // Computer sets pause state to false
        currentLevel = 1;             // Computer sets level to 1
        currentSpeedMultiplier = 1.0; // Computer sets speed multiplier to 1.0
    }

    // Getter methods - allow other classes to read private variables
    public int getScore() { 
        return score;  // Computer returns current score value
    }
    
    // Setter methods - allow other classes to modify private variables
    public void setScore(int score) { 
        this.score = score;  // Computer updates score with new value ("this" refers to current object)
    }
    
    public int getTimeLeft() { 
        return timeLeft;  // Computer returns remaining time value
    }
    
    public void setTimeLeft(int timeLeft) { 
        this.timeLeft = timeLeft;  // Computer updates remaining time
    }
    
    public boolean isBubblesFrozen() { 
        return bubblesFrozen;  // Computer returns freeze state
    }
    
    public void setBubblesFrozen(boolean frozen) { 
        this.bubblesFrozen = frozen;  // Computer updates freeze state
    }
    
    public int getScoreMultiplier() { 
        return scoreMultiplier;  // Computer returns current multiplier value
    }
    
    public void setScoreMultiplier(int multiplier) { 
        this.scoreMultiplier = multiplier;  // Computer updates score multiplier
    }
    
    public boolean isGameOver() { 
        return gameOver;  // Computer returns game over state
    }
    
    public void setGameOver(boolean gameOver) { 
        this.gameOver = gameOver;  // Computer updates game over state
    }
    
    public boolean isPaused() { 
        return isPaused;  // Computer returns pause state
    }
    
    public void setPaused(boolean paused) { 
        this.isPaused = paused;  // Computer updates pause state
    }
    
    public int getCurrentLevel() { 
        return currentLevel;  // Computer returns current level number
    }
    
    public void setCurrentLevel(int level) { 
        this.currentLevel = level;  // Computer updates current level
    }
    
    public double getCurrentSpeedMultiplier() { 
        return currentSpeedMultiplier;  // Computer returns speed multiplier value
    }
    
    public void setCurrentSpeedMultiplier(double speed) { 
        this.currentSpeedMultiplier = speed;
    }
}