package flapibirb.controller;

public enum BirdSpriteType {
    DEFAULT_SKIN,
    JAY_SERATOWL,
    JUSTIN_BIEBIRB;

    public static BirdSpriteType getBirdSprite(int choice) {
        BirdSpriteType[] all = values();
        if (choice >= 0 && choice <= all.length) {
            return all[choice];
        }
        return DEFAULT_SKIN;
    }
}
