package flapibirb.controller;

import flapibirb.view.Game;
import flapibirb.view.GameOverDialog;
import flapibirb.view.StartFrame;

import javax.swing.JOptionPane;

// Facade that handles starting the game, loading sounds, saving scores, and game over
public class GameFacade {

    private String playerName;
    private int selectedBirb = 1;
    private int selectedSprite = 0;
    private Game game;
    private boolean soundsLoaded = false;
    private boolean gameEnded = false;

    public void startSession() {
        startSession(null);
    }

    public void startSession(String initialPlayerName) {
        // preload sounds first so the bird-select sound is ready in the start dialog
        preloadSounds();

        // show start menu using Liyah's Singleton and launch game when player clicks Play
        StartFrame dialog = GameInstance.getInstanceOfSLD();
        if (initialPlayerName != null && !initialPlayerName.trim().isEmpty()) {
            dialog.setPlayerName(initialPlayerName);
        }
        dialog.setOnPlayCallback(() -> {
            playerName = dialog.getPlayerName();
            selectedBirb = dialog.getSelectedBirb();
            selectedSprite = dialog.getSelectedBirbSprite();

            if (playerName.isEmpty() || selectedBirb < 1 || selectedBirb > 8) {
                JOptionPane.showMessageDialog(null, "Please enter a valid name and pick a bird.");
                return;
            }

            gameEnded = false;
            game = GameInstance.getInstanceOfGame(playerName, selectedBirb, selectedSprite, this);
            game.setVisible(true);
        });
        dialog.setVisible(true);
        dialog.toFront();
        dialog.requestFocus();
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
        int previousBest = StartFrame.getBestScore(playerName);
        boolean isNewBest = score > previousBest;
        int bestScore = Math.max(previousBest, score);
        StartFrame.writeScore(playerName, score);

        // open Game Over dialog with medal, Play Again, Leaderboard, and Back to Menu buttons
        GameOverDialog dialog = new GameOverDialog(playerName, score, bestScore, isNewBest);
        dialog.setOnPlayCallback(() -> {
            gameEnded = false;
            game.resetGame(playerName);
        });
        dialog.setOnBackToMenuCallback(() -> {
            if (game != null) {
                game.cleanupAndDispose();
                game = null;
            }
            GameInstance.clearGameInstance();
            startSession(playerName);
        });
        dialog.setVisible(true);
        dialog.toFront();
        dialog.requestFocus();
    }

    public void preloadSounds() {
        if (soundsLoaded) {
            return;
        }
        SoundManager.load("select", "assets/sounds/bird-select.wav");
        SoundManager.load("beibirb-select", "assets/sounds/beibirb-select.wav");
        SoundManager.load("beibirb-playing", "assets/sounds/beibirb-playing.wav");
        SoundManager.load("fly", "assets/sounds/flappy-bird-fly.wav");
        SoundManager.load("point", "assets/sounds/flappy-bird-point.wav");
        SoundManager.load("hit", "assets/sounds/flappy-bird-die-punch.wav");
        SoundManager.load("die", "assets/sounds/flappy-bird-die.wav");
        soundsLoaded = true;
    }
}
