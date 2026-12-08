package flapibirb.model;

import flapibirb.controller.GameBackgroundObject;

import javax.swing.*;
import java.util.ArrayList;
import java.util.Random;

public class Ground implements GameBackgroundObject {

    private static final Random RANDOM = new Random();

    private static int cachedCellSize = -1;
    private final static String[] assets = {
            "assets/images/ground/ground-top.png",
            "assets/images/ground/ground-bottom.png"
    };

    private static final ArrayList<ImageIcon> icons = new ArrayList<>();

    public Ground() {};

    // load and scale all 6 cloud slice sprites once per cell size
    private static void ensureSpritesLoaded(int cellSize) {
        if (cachedCellSize == cellSize) {
            return;
        }
        for (int i = 0; i < assets.length; i++) {
            icons.add(GameBackgroundObject.loadScaledIcon(assets[i], cellSize));
        }
        cachedCellSize = cellSize;
    }

    public static ImageIcon getIconAt(int r, int worldRows, int cellSize) {
        ensureSpritesLoaded(cellSize);

        if (r == worldRows) return icons.get(0);
        return icons.get(1);
    }

    @Override
    public ImageIcon getIconAt(int worldRow, int worldCol) {
        return null;
    }

    @Override
    public int getCol() {
        return 0;
    }

    @Override
    public int getWidth() {
        return 0;
    }
}
