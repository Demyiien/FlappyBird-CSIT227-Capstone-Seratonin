package flapibirb.model;

import flapibirb.controller.GameBackgroundObject;

import javax.swing.*;
import java.util.ArrayList;
import java.util.Random;

public class SkyObject implements GameBackgroundObject {

    private static final Random RANDOM = new Random();

    // cached cloud sprites so we don't reload 6 PNGs from disk on every cloud spawn
    private static int cachedCellSize = -1;
    private final static String[] assets = {
            "assets/images/sky_objects/cloud-1x1.png",
            "assets/images/sky_objects/cloud-2x1.png",
            "assets/images/sky_objects/cloud-3x2.png",
            "assets/images/sky_objects/cloud-6x3.png",
            "assets/images/sky_objects/cloud-9x3.png",
    };
    private final static int[][] dimensions = {
            {1, 1},
            {2, 1},
            {3, 2},
            {6, 3},
            {9, 3}
    };
    private static final ArrayList<ImageIcon[][]> icons = new ArrayList<>();

    private final int x;
    private final int y;
    private final int width;
    private final int height;

    private final ImageIcon[][] cloudIcon;

    public SkyObject(int startCol, int totalRows, int cellSize) {
        int type = RANDOM.nextInt(0, assets.length);

        ensureSpritesLoaded(cellSize);

        width = dimensions[type][0];
        height = dimensions[type][1];
        cloudIcon = icons.get(type);

        x = startCol;
        y = RANDOM.nextInt(0, 10);
    }

    // load and scale all 6 cloud slice sprites once per cell size
    private static void ensureSpritesLoaded(int cellSize) {
        if (cachedCellSize == cellSize) {
            return;
        }
        for (int i = 0; i < assets.length; i++) {
            icons.add(GameBackgroundObject.loadSplitScaledIcon(
                    assets[i],
                    cellSize,
                    dimensions[i][0],
                    dimensions[i][1]
            ));
        }
        cachedCellSize = cellSize;
    }

    public ImageIcon getIconAt(int r, int c) {
        if (c < x || c >= x + width || r < y || r >= y + height) {
            return null;
        }

        int cloudCol = c - x;
        int cloudRow = r - y;

        return cloudIcon[cloudRow][cloudCol];
    }

    public int getCol() {
        return x;
    }

    public int getWidth() {
        return width;
    }
}
