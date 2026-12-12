package flapibirb.model;

import flapibirb.controller.BirdInterface;
import flapibirb.controller.SoundManager;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class Bird implements BirdInterface {

    private static final String DEFAULT_SPRITE = "assets/images/birds/birbie.png";

    private Point pos;
    private final String name;
    private int score;
    private boolean isAlive;
    private Pipe.ObjectStatus status = Pipe.ObjectStatus.OUT;
    private double velocity;
    private double gravity;

    private static final double JUMP_VELOCITY = -1.03;
    private static final double DEFAULT_GRAVITY = 0.11;
    private static final double MAX_FALL_VELOCITY = 1.30;

    private static final double JUMP_UP_ANGLE = -25.0;
    private static final double MAX_FALL_ANGLE = 90.0;
    private static final double FALL_ROTATE_THRESHOLD = 0.20;
    private static final double FALL_ROTATE_BASE_SPEED = 7.5;
    private static final double FALL_ROTATE_VEL_SCALE = 7.5;

    private final int cellSize;
    private boolean canJump = true;

    private BufferedImage baseBirdImage;
    private BufferedImage deadBirdImage;
    private double rotationAngle = 0.0;
    private int lastRenderedAngle = Integer.MIN_VALUE;

    private ImageIcon upperLeftIcon;
    private ImageIcon upperRightIcon;
    private ImageIcon lowerLeftIcon;
    private ImageIcon lowerRightIcon;

    public Bird(String name) {
        this(name, new Point(8, 14), 24);
    }

    public Bird(String name, Point startPos, int cellSize) {
        this.name = name;
        this.pos = new Point(startPos.x, startPos.y);
        this.score = 0;
        this.isAlive = true;
        this.velocity = 0.0;
        this.gravity = DEFAULT_GRAVITY;
        this.cellSize = cellSize;

        BufferedImage loaded = loadSprite(DEFAULT_SPRITE);
        this.baseBirdImage = (loaded != null)
                ? loaded
                : new BufferedImage(2 * cellSize, 2 * cellSize, BufferedImage.TYPE_INT_ARGB);

        updateRotatedIcons(0.0);
    }

    private BufferedImage loadSprite(String path) {
        Image original = new ImageIcon(path).getImage();
        int rawW = original.getWidth(null);
        int rawH = original.getHeight(null);
        if (rawW <= 0 || rawH <= 0) {
            return null;
        }

        BufferedImage full = new BufferedImage(rawW, rawH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gRaw = full.createGraphics();
        gRaw.drawImage(original, 0, 0, null);
        gRaw.dispose();

        if (rawW == 377 && rawH == 376) {
            return full.getSubimage(1, 71, 376, 282);
        }
        return full;
    }

    @Override
    public void setSprite(String imagePath) {
        BufferedImage loaded = loadSprite(imagePath);
        if (loaded == null) {
            System.err.println("can't load sprite: " + imagePath);
            return;
        }
        baseBirdImage = loaded;
        lastRenderedAngle = Integer.MIN_VALUE;
        updateRotatedIcons(rotationAngle);
    }

    public void setDeadSprite(String imagePath) {
        BufferedImage loaded = loadSprite(imagePath);
        if (loaded == null) {
            System.err.println("can't load sprite: " + imagePath);
            return;
        }
        deadBirdImage = loaded;
        lastRenderedAngle = Integer.MIN_VALUE;
        updateRotatedIcons(rotationAngle);
    }

    private void updateRotatedIcons(double angleDegrees) {
        int quantized = (int) Math.round(angleDegrees);
        if (quantized == lastRenderedAngle) {
            return;
        }
        lastRenderedAngle = quantized;

        int canvasSize = 2 * cellSize;
        double maxDim = canvasSize * 0.80;
        double srcW = baseBirdImage.getWidth();
        double srcH = baseBirdImage.getHeight();
        double scale = Math.min(maxDim / srcW, maxDim / srcH);
        int drawW = Math.max(1, (int) Math.round(srcW * scale));
        int drawH = Math.max(1, (int) Math.round(srcH * scale));

        BufferedImage rotated = new BufferedImage(canvasSize, canvasSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = rotated.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.rotate(Math.toRadians(quantized), canvasSize / 2.0, canvasSize / 2.0);
        g2d.drawImage(baseBirdImage, (canvasSize - drawW) / 2, (canvasSize - drawH) / 2, drawW, drawH, null);
        g2d.dispose();

        upperLeftIcon = new ImageIcon(rotated.getSubimage(0, 0, cellSize, cellSize));
        upperRightIcon = new ImageIcon(rotated.getSubimage(cellSize, 0, cellSize, cellSize));
        lowerLeftIcon = new ImageIcon(rotated.getSubimage(0, cellSize, cellSize, cellSize));
        lowerRightIcon = new ImageIcon(rotated.getSubimage(cellSize, cellSize, cellSize, cellSize));
    }

    @Override
    public boolean jump() {
        if (!isAlive || !canJump) {
            return false;
        }
        SoundManager.play("fly");
        canJump = false;
        velocity = JUMP_VELOCITY;
        setRotationAngle(JUMP_UP_ANGLE);
        return true;
    }

    @Override
    public void updatePhysics(int totalRows) {
        if (!isAlive) {
            return;
        }

        velocity = Math.min(MAX_FALL_VELOCITY, velocity + gravity);
        pos.y += velocity;

        double maxRow = totalRows - 2;
        if (pos.y >= maxRow) {
            pos.y = maxRow;
            velocity = 0.0;
        }

        if (velocity < FALL_ROTATE_THRESHOLD) {
            setRotationAngle(JUMP_UP_ANGLE);
        } else if (pos.y < maxRow) {
            double rotateStep = FALL_ROTATE_BASE_SPEED + (velocity * FALL_ROTATE_VEL_SCALE);
            setRotationAngle(rotationAngle + rotateStep);
        }
    }

    @Override
    public boolean updateDeathFall(int rows) {
        velocity = Math.min(MAX_FALL_VELOCITY, velocity + gravity);
        pos.y += velocity;

        if (velocity < FALL_ROTATE_THRESHOLD) {
            setRotationAngle(JUMP_UP_ANGLE);
        } else {
            double rotateStep = FALL_ROTATE_BASE_SPEED + (velocity * FALL_ROTATE_VEL_SCALE);
            setRotationAngle(rotationAngle + rotateStep);
        }

        double maxRow = rows - 2;
        if (pos.y >= maxRow) {
            pos.y = maxRow;
            velocity = 0.0;
            return true;
        }

        return false;
    }

    @Override
    public void setRotationAngle(double angleDegrees) {
        rotationAngle = Math.clamp(angleDegrees, JUMP_UP_ANGLE, MAX_FALL_ANGLE);
        updateRotatedIcons(rotationAngle);
    }

    @Override
    public double getRotationAngle() {
        return rotationAngle;
    }

    @Override
    public void die() {
        baseBirdImage = deadBirdImage;
        SoundManager.stop("beibirb-playing");
        SoundManager.play("hit");
        SoundManager.play("die");
        isAlive = false;
        if (velocity >= 0) {
            velocity = JUMP_VELOCITY;
        }
        pos.y = Math.max(pos.y, -2);
        if (pos.y == -2) {
            velocity = 0;
        }
        setRotationAngle(JUMP_UP_ANGLE);
    }

    @Override
    public boolean isFlying() {
        return velocity < 0.0;
    }

    @Override
    public void releaseJump() {
        canJump = true;
    }

    @Override
    public ImageIcon getIconAt(Point cellPos) {
        return getIconAt((int) cellPos.y, (int) cellPos.x);
    }

    @Override
    public ImageIcon getIconAt(int r, int c) {
        int birdRow = (int) Math.round(pos.y);
        int birdCol = (int) pos.x;

        if (r == birdRow && c == birdCol) {
            return upperLeftIcon;
        } else if (r == birdRow && c == birdCol + 1) {
            return upperRightIcon;
        } else if (r == birdRow + 1 && c == birdCol) {
            return lowerLeftIcon;
        } else if (r == birdRow + 1 && c == birdCol + 1) {
            return lowerRightIcon;
        }
        return null;
    }

    @Override
    public Pipe.ObjectStatus getStatus() {
        return status;
    }

    @Override
    public void setStatus(Pipe.ObjectStatus s) {
        status = s;
    }

    @Override
    public int getRow() {
        return (int) Math.round(pos.y);
    }

    @Override
    public void setRow(int row) {
        pos.y = row;
    }

    @Override
    public int getCol() {
        return (int) pos.x;
    }

    @Override
    public void setCol(int col) {
        pos.x = col;
    }

    @Override
    public Point getPos() {
        return pos;
    }

    @Override
    public void setPos(Point pos) {
        this.pos = pos;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getScore() {
        return score;
    }

    @Override
    public void setScore(int score) {
        this.score = score;
    }

    @Override
    public boolean isAlive() {
        return isAlive;
    }

    @Override
    public double getVelocity() {
        return velocity;
    }

    @Override
    public void setVelocity(double velocity) {
        this.velocity = velocity;
    }

    @Override
    public double getGravity() {
        return gravity;
    }

    @Override
    public void setGravity(double gravity) {
        this.gravity = gravity;
    }
}
