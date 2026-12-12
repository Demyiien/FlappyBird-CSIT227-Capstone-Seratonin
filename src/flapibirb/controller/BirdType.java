package flapibirb.controller;

public enum BirdType {
    COOL_AND_NORMAL,
    LIYAHKEET,
    TJPARROT,
    SPARRHOW,
    DAMIWREN,
    ZHINTELLA;

    public static BirdType getBirdType(int choice) {
        BirdType[] all = values();
        if (choice >= 1 && choice <= all.length) {
            return all[choice - 1];
        }
        return COOL_AND_NORMAL;
    }
}
