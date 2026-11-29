//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.

import flapibirb.view.Game;
import flapibirb.view.StartLeaderboardDialog;

import javax.swing.*;

class GameInstance {

    private static StartLeaderboardDialog SLDInstance= null;
    private static Game GInstance = null;
    private GameInstance() {
    }

    public static StartLeaderboardDialog getInstanceOfSLD() {
        if (SLDInstance == null) {
            SLDInstance = new StartLeaderboardDialog();
            SLDInstance.setModal(true);
        }

        return SLDInstance;
    }

    public static Game getInstanceOfGame() {
        if (GInstance == null) {
            GInstance = new Game();
        }

        return GInstance;
    }

}


public class Main {
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            StartLeaderboardDialog sld = GameInstance.getInstanceOfSLD();
            sld.setVisible(true); // blocks until player clicks play or closes

            if (sld.isStarted()) {
                Game game = GameInstance.getInstanceOfGame();
                game.setPlayerName(sld.getPlayerName());
                game.setVisible(true);
            }
        });
    }
}