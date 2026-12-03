package flapibirb.controller;

import javax.swing.*;
import flapibirb.model.Point;

public interface BirdInterface extends GObject {

    boolean jump();

    void updatePhysics(int totalRows);
    void releaseJump();
    boolean isFlying();
    boolean isAlive();

    // Rendering
    ImageIcon getIconAt(Point cellPos);
    ImageIcon getIconAt(int r, int c);
    void setRotationAngle(double angleDegrees);
    double getRotationAngle();
    void setSprite(String imagePath);

    // Position
    int getRow();
    void setRow(int row);
    int getCol();
    void setCol(int col);
    Point getPos();
    void setPos(Point pos);

    // State
    String getName();
    int getScore();
    void setScore(int score);
    double getVelocity();
    void setVelocity(double velocity);
    double getGravity();
    void setGravity(double gravity);
}
