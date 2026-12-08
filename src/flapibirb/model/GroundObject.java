package flapibirb.model;

import flapibirb.controller.GameBackgroundObject;

import javax.swing.*;
import java.util.ArrayList;
import java.util.Random;

public class GroundObject implements GameBackgroundObject {

    private static final Random RANDOM = new Random();

    // cached building sprites so we don't reload 6 PNGs from disk on every building spawn
    private static int cachedCellSize = -1;
    private final static String[] assets = {
            "assets/images/ground_objects/bldg-5x6.png",
            "assets/images/ground_objects/bldg-5x8.png",
            "assets/images/ground_objects/bldg-6x10.png",
            "assets/images/ground_objects/bldg-6x8.png",
            "assets/images/ground_objects/bldg-9x10.png",
            "assets/images/ground_objects/bush-6x3.png",
            "assets/images/ground_objects/bush-6x3-2.png",
            "assets/images/ground_objects/bridge-10x4.png",
            "assets/images/ground_objects/plains-10x2.png",
            "assets/images/ground_objects/park-10x2.png",
            "assets/images/ground_objects/mountain-10x6.png",
    };
    private final static int[][] dimensions = {
            {5, 6},
            {5, 8},
            {6, 10},
            {6, 8},
            {9, 10},
            {6, 3},
            {6, 3},
            {10, 4},
            {10, 2},
            {10, 2},
            {10, 6},
    };
    private static final ArrayList<ImageIcon[][]> icons = new ArrayList<>();

    private final int x;
    private final int y;
    private final int width;
    private final int height;

    private final ImageIcon[][] buildingIcon;

    public GroundObject(int startCol, int totalRows, int cellSize) {
        int type = RANDOM.nextInt(0, assets.length);

        ensureSpritesLoaded(cellSize);

        width = dimensions[type][0];
        height = dimensions[type][1];
        buildingIcon = icons.get(type);

        x = startCol;
        y = totalRows-height;
    }

    // load and scale all 6 building slice sprites once per cell size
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

        int buildingCol = c - x;
        int buildingRow = r - y;

        return buildingIcon[buildingRow][buildingCol];
    }

    public int getCol() {
        return x;
    }

    public int getWidth() {
        return width;
    }
}
