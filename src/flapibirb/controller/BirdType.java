package flapibirb.controller;

public enum BirdType {
        ALLIYAH, JOSH, TJ, DOM, TRIN;

    // 1-5 from StartLeaderboardDialog.getSelectedBirb()
    public static BirdType fromChoice(int choice) {
        BirdType[] all = values();
        return (choice >= 1 && choice <= all.length) ? all[choice - 1] : ALLIYAH;
    }
}
