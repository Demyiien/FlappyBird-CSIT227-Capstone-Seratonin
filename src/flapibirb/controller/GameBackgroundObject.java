package flapibirb.controller;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public interface GameBackgroundObject {
    static ImageIcon loadScaledIcon(String path, int cellSize) {
        Image raw = new ImageIcon(path).getImage();
        BufferedImage buf = new BufferedImage(cellSize, cellSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = buf.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(raw, 0, 0, cellSize, cellSize, null);
        g2.dispose();
        return new ImageIcon(buf);
    }
    static ImageIcon[][] loadSplitScaledIcon(String path, int cellSize, int width, int height) {
        ImageIcon[][] splitAssets = new ImageIcon[height][width];

        Image raw = new ImageIcon(path).getImage();
        BufferedImage buf = new BufferedImage(
                width * cellSize, height * cellSize, BufferedImage.TYPE_INT_ARGB
        );
        Graphics2D g2 = buf.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(raw, 0, 0, width * cellSize, height * cellSize, null);
        g2.dispose();

        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                splitAssets[i][j] = new ImageIcon(buf.getSubimage(
                        j*cellSize, i*cellSize, cellSize, cellSize
                ));
            }
        }

        return splitAssets;
    }

    ImageIcon getIconAt(int worldRow, int worldCol);

    int getCol();

    int getWidth();
}
