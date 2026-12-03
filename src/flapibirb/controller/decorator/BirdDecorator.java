package flapibirb.controller.decorator;

import flapibirb.controller.BirdInterface;
import flapibirb.model.Pipe;
import flapibirb.model.Point;
import javax.swing.*;

// Abstract base of bird decors. The functions are here so that children decorators
// don't have to rewrite the unrelated methods, and only override the ones unique to their purpose

public abstract class BirdDecorator implements BirdInterface {

    protected final BirdInterface bird;

    protected BirdDecorator(BirdInterface bird) {
        this.bird = bird;
    }

    @Override public boolean jump() { return bird.jump(); }
    @Override public void updatePhysics(int totalRows) { bird.updatePhysics(totalRows); }
    @Override public void releaseJump() { bird.releaseJump(); }
    @Override public void die() { bird.die(); }
    @Override public boolean isFlying() { return bird.isFlying(); }
    @Override public boolean isAlive() { return bird.isAlive(); }
    @Override public boolean updateDeathFall(int rows) { return bird.updateDeathFall(rows); }

    @Override public ImageIcon getIconAt(Point cellPos) { return bird.getIconAt(cellPos); }
    @Override public ImageIcon getIconAt(int r, int c) { return bird.getIconAt(r, c); }
    @Override public void setRotationAngle(double a) { bird.setRotationAngle(a); }
    @Override public double getRotationAngle() { return bird.getRotationAngle(); }
    @Override public void setSprite(String imagePath) { bird.setSprite(imagePath); }

    @Override public Pipe.ObjectStatus getStatus() { return bird.getStatus(); }
    @Override  public void setStatus(Pipe.ObjectStatus s) { bird.setStatus(s); }
    @Override public int getRow() { return bird.getRow(); }
    @Override public void setRow(int row) { bird.setRow(row); }
    @Override public int getCol() { return bird.getCol(); }
    @Override public void setCol(int col) { bird.setCol(col); }
    @Override public Point getPos() { return bird.getPos(); }
    @Override public void setPos(Point pos) { bird.setPos(pos); }

    @Override public String getName() { return bird.getName(); }
    @Override public int getScore() { return bird.getScore(); }
    @Override public void setScore(int score) { bird.setScore(score); }
    @Override public double getVelocity() { return bird.getVelocity(); }
    @Override public void setVelocity(double v) { bird.setVelocity(v); }
    @Override public double getGravity() { return bird.getGravity(); }
    @Override public void setGravity(double g) { bird.setGravity(g); }
}
