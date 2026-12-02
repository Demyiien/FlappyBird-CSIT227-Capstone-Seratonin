import flapibirb.controller.GameFacade;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameFacade facade = new GameFacade();
            facade.startSession();
        });
    }
}
