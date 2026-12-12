package flapibirb.controller;

import javax.swing.*;
import flapibirb.model.*;
import flapibirb.view.Game;

import java.util.Random;

import static flapibirb.model.Pipe.ObjectStatus.OUT;
import static flapibirb.model.Pipe.ObjectStatus.BETWEEN;

public class GameTime {

    private static final Random RANDOM = new Random();
    private final Timer timer;
    private long ticks = 0;
    private int nextPipe = 0;
    private int nextBldg = 0;
    private int nextCloud = 0;


    public GameTime(Game game) {
        resetGameTime();
        JTable table = game.getGameTable();
        int rows = game.getRows();

        timer = new Timer(5, e -> {
            int score = game.getScoreboard().getCounter();
            int cameraSpeed = getSpeed(score);
            BirdInterface bird = game.getBird(); // when the bird is reset, it will grab a new bird instead of holding onto the dead one
            game.handleObjects();

            if (bird.isAlive()) {
                if (ticks % 2 == 0) {
                    bird.updatePhysics(rows);
                }
                if (ticks % cameraSpeed == 0) {
                    bird.setCol(bird.getCol() + 1);
                    game.setCameraX(game.getCameraX() + 1);
                }
                if (ticks == nextPipe) {
                    game.addPipe(getMaximumWidth(score));
                    nextPipe += RANDOM.nextInt(15, 18) * cameraSpeed;
                }
                if (ticks == nextBldg) {
                    game.addGroundObject();
                    nextBldg += game.getGroundObjects().getLast().getWidth() * cameraSpeed;
                }
                if (ticks == nextCloud) {
                    game.addSkyObject();
                    nextCloud += (
                            game.getSkyObjects().getLast().getWidth() + RANDOM.nextInt(5, 15)
                    ) * cameraSpeed;
                }

                // check floor and pipe collisions every tick so fast falls don't skip past
                if (bird.getPos().y >= rows - 2) {
                    bird.die();
                } else {
                    boolean outOfPipe = true;
                    for (Pipe pipe : game.getPipes()) {
                        if (pipe.inPipe(bird.getPos().x, bird.getPos().y, 2, 2) == Pipe.ObjectStatus.IN) {
                            bird.die();
                            break;
                        } else if (outOfPipe && pipe.inPipe(bird.getPos().x, bird.getPos().y, 2, 2) ==
                                Pipe.ObjectStatus.BETWEEN
                        ) {
                            outOfPipe = false;
                        }
                    }
                    if (bird.isAlive() && !outOfPipe) {
                        bird.setStatus(BETWEEN);
                    } else if (bird.isAlive() && outOfPipe) {
                        if (bird.getStatus() == BETWEEN) {
                            SoundManager.play("point");
                            game.getScoreboard().increment();
                            game.getMainPanel().repaint();
                        }
                        bird.setStatus(OUT);
                    }
                }
            } else if (ticks % 2 == 0) {
                // let the dead bird finish its jump and fall to the floor before showing the dialog
                if (bird.updateDeathFall(rows)) {
                    stop();
                    SwingUtilities.invokeLater(game::onGameOver);
                }
            }

            table.repaint();
            ticks++;
        });
    }

    public void resetGameTime() {
        nextPipe = 0;
        nextBldg = 0;
        nextCloud = 0;
    }

    public void start() {
        if (!timer.isRunning()) {
            timer.start();
        }
    }

    public boolean isRunning() {
        return timer.isRunning();
    }

    public void stop() {
        timer.stop();
    }

    public void reset() {
        timer.stop();
        ticks = 0;
    }

    public int getSpeed(int score) {
        int speed = 7;
        if (score >= 20) speed = 6;
        if (score >= 50) speed = 5;
        if (score >= 100) speed = 4;
        if (score >= 250) speed = 3;

        return speed;
    }

    public int getMaximumWidth(int score) {
        int width = 2;
        if (score >= 20) width = 3;
        if (score >= 50) width = 4;
        if (score >= 100) width = 5;

        return width;
    }
}
