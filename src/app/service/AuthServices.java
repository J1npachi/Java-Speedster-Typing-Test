package app.service;

/**
 * AuthServices - handles user session and basic auth logic.
 * For this typing tester, we track guest session and high scores.
 */
public class AuthServices {

    private static AuthServices instance;
    private String currentUser;
    private int highScore; // best WPM ever recorded
    private double bestAccuracy;

    private AuthServices() {
        currentUser = "Guest";
        highScore = 0;
        bestAccuracy = 100.0;
    }

    public static AuthServices getInstance() {
        if (instance == null) {
            instance = new AuthServices();
        }
        return instance;
    }

    public String getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(String name) {
        this.currentUser = (name == null || name.trim().isEmpty()) ? "Guest" : name.trim();
    }

    public int getHighScore() {
        return highScore;
    }

    public double getBestAccuracy() {
        return bestAccuracy;
    }

    /**
     * Save result if it beats the current high score.
     * @return true if a new high score was set
     */
    public boolean saveResult(int wpm, double accuracy) {
        boolean newRecord = false;
        if (wpm > highScore) {
            highScore = wpm;
            newRecord = true;
        }
        if (accuracy > bestAccuracy || highScore == wpm) {
            bestAccuracy = accuracy;
        }
        return newRecord;
    }

    public void reset() {
        highScore = 0;
        bestAccuracy = 100.0;
    }
}
