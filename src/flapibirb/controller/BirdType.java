package flapibirb.controller;

public enum BirdType {
    JAY_SERATOWL,
    LIYAHKEET,
    TJPARROT,
    SPARRHOW,
    DAMIWREN,
    ZHINTELLA;

    public static BirdType fromChoice(int choice) {
        BirdType[] all = values();
        if (choice >= 1 && choice <= all.length) {
            return all[choice - 1];
        }
        return JAY_SERATOWL;
    }
}
