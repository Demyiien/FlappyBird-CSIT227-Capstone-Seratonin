package flapibirb.controller;

import flapibirb.view.Game;
import flapibirb.view.StartLeaderboardDialog;

import javax.swing.JOptionPane;

// Facade that handles starting the game, loading sounds, saving scores, and game over
public class GameFacade {

    private String playerName;
    private int selectedBirb = 1;
    private Game game;
    private boolean soundsLoaded = false;
    private boolean gameEnded = false;

    public void startSession() {
        // show start menu and launch game when player clicks Play
        StartLeaderboardDialog dialog = new StartLeaderboardDialog();
        dialog.setOnPlayCallback(() -> {
            playerName = dialog.getPlayerName();
            selectedBirb = dialog.getSelectedBirb();

            if (playerName.isEmpty() || selectedBirb < 1 || selectedBirb > 5) {
                JOptionPane.showMessageDialog(null, "Please enter a valid name and pick a bird.");
                return;
            }

            gameEnded = false;
            preloadSounds();

            game = new Game(playerName, selectedBirb, this);
            game.setVisible(true);
        });
        dialog.setVisible(true);
    }

    public void endSession(int score) {
        if (gameEnded) {
            return;
        }
        gameEnded = true;

        // stop game loop and make sure death sound plays if bird is still alive
        if (game != null) {
            game.stopGameLoop();
            if (game.getBird().isAlive()) {
                game.getBird().die();
            }
        }

        // save score to leaderboard.txt
        int previousBest = StartLeaderboardDialog.getBestScore(playerName);
        boolean isNewBest = score > previousBest;
        int bestScore = Math.max(previousBest, score);
        StartLeaderboardDialog.writeScore(playerName, score);

        // open Game Over frame with medal, Play Again, Leaderboard, and New Game buttons
        StartLeaderboardDialog dialog = new StartLeaderboardDialog();
        dialog.setGameOverMode(playerName, score, bestScore, isNewBest);
        dialog.setOnPlayCallback(() -> {
            playerName = dialog.getPlayerName();
            gameEnded = false;
            game.resetGame(playerName);
        });
        dialog.setOnNewGameCallback(() -> {
            if (game != null) {
                game.cleanupAndDispose();
                game = null;
            }
            startSession();
        });
        dialog.setVisible(true);
    }

    public void preloadSounds() {
        if (soundsLoaded) {
            return;
        }
        SoundManager.load("fly", "assets/sounds/flappy-bird-fly.wav");
        SoundManager.load("point", "assets/sounds/flappy-bird-point.wav");
        SoundManager.load("hit", "assets/sounds/flappy-bird-die-punch.wav");
        SoundManager.load("die", "assets/sounds/flappy-bird-die.wav");
        soundsLoaded = true;
    }
}
