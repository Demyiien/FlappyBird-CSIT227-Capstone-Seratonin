package flapibirb.controller;

import flapibirb.view.Game;
import flapibirb.view.StartLeaderboardDialog;

// Singleton that ensures only one StartLeaderboardDialog and Game instance are created
public class GameInstance {

    private static StartLeaderboardDialog SLDInstance = null;
    private static Game GInstance = null;

    private GameInstance() {
    }

    public static StartLeaderboardDialog getInstanceOfSLD() {
        if (SLDInstance == null) {
            SLDInstance = new StartLeaderboardDialog();
        }
        return SLDInstance;
    }

    public static Game getInstanceOfGame() {
        if (GInstance == null) {
            GInstance = new Game();
        }
        return GInstance;
    }

    public static Game getInstanceOfGame(String playerName, int selectedBirb, GameFacade facade) {
        if (GInstance == null) {
            GInstance = new Game(playerName, selectedBirb, facade);
        }
        return GInstance;
    }

    public static void clearGameInstance() {
        GInstance = null;
    }
}
