package flapibirb.view;

import flapibirb.controller.GameFacade;
import flapibirb.controller.GameTime;
import flapibirb.controller.SoundManager;

import flapibirb.controller.BirdFactory;
import flapibirb.controller.BirdType;
import flapibirb.controller.BirdSpriteType;
import flapibirb.controller.BirdInterface;

import flapibirb.model.*;
import flapibirb.model.Point;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

public class Game extends JFrame {

    private JTable gameTable;
    private JPanel mainPanel;
    private JScrollPane mainScrollPane;

    private final Point offset = new Point(0, 0);
    private final int gameRows = 32;
    private int tableRows = 32;
    private int cols = 64;
    private final int cellSize;

    private BirdInterface bird;
    private String playerName;
    private BirdType birdType;
    private BirdSpriteType birdSprite;
    private final ArrayList<Pipe> pipes = new ArrayList<>();
    private final ArrayList<SkyObject> skyObjects = new ArrayList<>();
    private final ArrayList<GroundObject> groundObjects = new ArrayList<>();
    private int groundObjectOffset;
    private int skyObjectOffset;
    private final Point cameraPos = new Point(0, 0);

    private final Scoreboard scoreboard = new Scoreboard();
    private GameTime gameTime;
    private boolean gameOverShown = false;
    private final GameFacade facade;
    private final int selectedBirb;
    private final int selectedSprite;
    private KeyEventDispatcher keyDispatcher;

    private static final Random RANDOM = new Random();

    public Game() {
        this("Player", 1, 0, null);
    }

    public Game(String playerName, int selectedBirb, int selectedSprite, GameFacade facade) {
        this.facade = facade;
        this.selectedBirb = selectedBirb;
        this.selectedSprite = selectedSprite;
        this.playerName = (playerName != null && !playerName.trim().isEmpty()) ? playerName.trim() : "Player";

        Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        cellSize = Math.clamp(Math.min(usable.width / cols, (usable.height - 40) / gameRows), 8, 24);

        birdType = BirdType.getBirdType(selectedBirb);
        birdSprite = BirdSpriteType.getBirdSprite(selectedSprite);

        offset.x = Math.max(0, (double) usable.width / cellSize - cols);
        offset.y = Math.max(0, (double) usable.height / cellSize - gameRows);

        cols += (int) offset.x + 2;
        tableRows = gameRows + (int) offset.y;

        cameraPos.x = -offset.x / 2;
        cameraPos.y = -Math.floor(offset.y / 2);

        loadScoreFont();

        // Initialize the bird (using Point(x=col, y=row)) and game table
        bird = BirdFactory.create(birdType, birdSprite, this.playerName, new Point(8, 14), cellSize);
        initializeTable();
        initializeBackground();

        setTitle("Flappy Birb");
        setContentPane(mainPanel);
        setMinimumSize(new Dimension(1600, 300));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                StartFrame.showExitConfirmation(Game.this);
            }
        });
        setOpacity(1);
        setBackground(new Color(136, 214, 255));
        setMinimumSize(new Dimension(64 * cellSize, gameRows * cellSize));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        gameTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            private ArrayList<ImageIcon> layers;

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                JLabel cell = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                layers = new ArrayList<ImageIcon>();

                // clear cell defaults so previous icons don't repeat on empty cells
                cell.setOpaque(false);
                cell.setBackground(new Color(0, 0, 0, 0));
                cell.setBorder(null);
                cell.setText("");
                cell.setIcon(null);

                int worldCol = column + getCameraX();
                int worldRow = row + getCameraY();

                if (worldRow >= gameRows) {
                    // add your ground ImageIcon to layers here
                    layers.add(Ground.getIconAt(worldRow, gameRows, cellSize));
                    return cell;
                }

                // layer order: BGPhoto (mainPanel) -> Pipe -> Bird
                for (SkyObject object : skyObjects) {
                    ImageIcon icon = object.getIconAt(worldRow, worldCol);
                    if (icon != null) {
                        layers.add(icon);
                        break;
                    }
                }
                for (GroundObject object : groundObjects) {
                    ImageIcon icon = object.getIconAt(worldRow, worldCol);
                    if (icon != null) {
                        layers.add(icon);
                        break;
                    }
                }
                for (Pipe pipe : pipes) {
                    ImageIcon pipeIcon = pipe.getIconAt(worldRow, worldCol);
                    if (pipeIcon != null) {
                        layers.add(pipeIcon);
                        break;
                    }
                }
                ImageIcon birdIcon = bird.getIconAt(new Point(worldCol, worldRow));
                if (birdIcon != null) {
                    layers.add(birdIcon);
                }

                return cell;
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                for (ImageIcon i : layers) {
                    i.paintIcon(this, g, 0, 0);
                }
            }
        });

        // wait for the first jump key press to start GameTime & scoreboard, and require key release between jumps
        keyDispatcher = e -> {
            if (!isActive() || !bird.isAlive()) {
                return false;
            }
            int code = e.getKeyCode();
            if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_UP || code == KeyEvent.VK_W) {
                if (e.getID() == KeyEvent.KEY_PRESSED) {
                    if (!gameTime.isRunning()) {
                        gameTime.start();
                        if (birdSprite == BirdSpriteType.JUSTIN_BIEBIRB) {
                            SoundManager.loop("beibirb-playing");
                        }
                    }
                    bird.jump();
                    return true;
                } else if (e.getID() == KeyEvent.KEY_RELEASED) {
                    bird.releaseJump();
                    return true;
                }
            }
            return false;
        };
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(keyDispatcher);

        MouseAdapter mouseJumpListener = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                boolean isJumpClick = SwingUtilities.isLeftMouseButton(e) || SwingUtilities.isRightMouseButton(e);
                if (!isActive() || !bird.isAlive() || !isJumpClick) {
                    return;
                }
                if (!gameTime.isRunning()) {
                    gameTime.start();
                    if (birdSprite == BirdSpriteType.JUSTIN_BIEBIRB) {
                        SoundManager.loop("beibirb-playing");
                    }
                }
                bird.jump();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) || SwingUtilities.isRightMouseButton(e)) {
                    bird.releaseJump();
                }
            }
        };
        gameTable.addMouseListener(mouseJumpListener);
        mainPanel.addMouseListener(mouseJumpListener);

        // Fallback sound loading when Game is constructed directly without GameFacade
        if (facade == null) {
            SoundManager.load("beibirb-select", "assets/sounds/beibirb-select.wav");
            SoundManager.load("beibirb-playing", "assets/sounds/beibirb-playing.wav");
            SoundManager.load("fly", "assets/sounds/flappy-bird-fly.wav");
            SoundManager.load("point", "assets/sounds/flappy-bird-point.wav");
            SoundManager.load("hit", "assets/sounds/flappy-bird-die-punch.wav");
            SoundManager.load("die", "assets/sounds/flappy-bird-die.wav");
        }
    }

    private void loadScoreFont() {
        try {
            File fontFile = new File("assets/fonts/NumberFont.ttf");
            Font numberFont = null;
            if (fontFile.exists()) {
                numberFont = Font.createFont(Font.TRUETYPE_FONT, fontFile);
            } else {
                try (java.io.InputStream is = Game.class.getResourceAsStream("/NumberFont.ttf")) {
                    if (is != null) {
                        numberFont = Font.createFont(Font.TRUETYPE_FONT, is);
                    }
                }
            }
            if (numberFont != null) {
                GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
                ge.registerFont(numberFont);
            }
        } catch (IOException | FontFormatException e) {
            System.err.println("Could not load score font: " + e.getMessage());
        }
    }

    public void initializeTable() {
        mainPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintChildren(Graphics g) {
                super.paintChildren(g);

                // Draw score overlay at top-center with shadow for readability
                g.setFont(new Font("Flappy Bird", Font.PLAIN, 82));
                String scoreText = scoreboard.getScoreText();
                FontMetrics metrics = g.getFontMetrics();
                int x = (getWidth() - metrics.stringWidth(scoreText)) / 2;
                int y = 100;

                g.setColor(Color.BLACK);
                g.drawString(scoreText, x + 3, y + 3);
                g.setColor(Color.WHITE);
                g.drawString(scoreText, x, y);
            }
        };

        mainPanel.setOpaque(false);

        // 32x64 grid with 24px cells (total size is 1536x768)
        DefaultTableModel model = new DefaultTableModel(tableRows, cols) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        gameTable = new JTable(model);
        gameTable.setRowHeight(cellSize);

        gameTime = new GameTime(this);
        for (int i = 0; i < cols; i++) {
            gameTable.getColumnModel().getColumn(i).setPreferredWidth(cellSize);
            gameTable.getColumnModel().getColumn(i).setMinWidth(cellSize);
            gameTable.getColumnModel().getColumn(i).setMaxWidth(cellSize);
        }

        gameTable.setRowSelectionAllowed(false);
        gameTable.setColumnSelectionAllowed(false);
        gameTable.setCellSelectionEnabled(false);
        gameTable.setIntercellSpacing(new Dimension(0, 0));
        gameTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        gameTable.setShowGrid(false);
        gameTable.setGridColor(Color.GRAY);
        gameTable.setTableHeader(null);
        gameTable.setFocusable(false);
        gameTable.setOpaque(false);
        gameTable.setBackground(new Color(0, 0, 0, 0));

        if (mainScrollPane != null) {
            mainScrollPane.setOpaque(false);
            mainScrollPane.getViewport().setOpaque(false);
            mainScrollPane.getViewport().setBackground(new Color(0, 0, 0, 0));
        }

        gameTable.setPreferredScrollableViewportSize(new Dimension(cols * cellSize, tableRows * cellSize));

        mainPanel.setFocusable(true);
        mainPanel.add(gameTable, new GridBagConstraints());
    }

    public void initializeBackground() {
        int groundPos = (int) -offset.x;
        int skyPos = (int) -offset.x;
        while (groundPos < cols) {
            addGroundObject(groundPos);
            groundPos += groundObjects.getLast().getWidth();
        }
        while (skyPos < cols) {
            addSkyObject(skyPos);
            skyPos += skyObjects.getLast().getWidth() + RANDOM.nextInt(5, 15);
        }
        groundObjectOffset = groundPos - cols;
        skyObjectOffset = skyPos - cols + 2;
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    public JTable getGameTable() {
        return gameTable;
    }

    public BirdInterface getBird() {
        return bird;
    }

    public ArrayList<Pipe> getPipes() {
        return pipes;
    }

    public Scoreboard getScoreboard() {
        return scoreboard;
    }

    public int getRows() {
        return gameRows;
    }

    public int getCols() {
        return cols;
    }

    public int getCameraX() {
        return (int) cameraPos.x;
    }

    public int getCameraY() {
        return (int) cameraPos.y;
    }

    public void setCameraX(int cameraX) {
        cameraPos.x = cameraX;
    }

    public Point getCameraPos() {
        return cameraPos;
    }

    public void handleObjects() {
        pipes.removeIf(pipe -> pipe.getCol() - getCameraX() <= -pipe.getWidth());
        groundObjects.removeIf(
                object -> object.getCol() - getCameraX() <= -object.getWidth()
        );
        skyObjects.removeIf(
                object -> object.getCol() - getCameraX() <= -object.getWidth()
        );
    }

    public GameTime getGameTime() {
        return gameTime;
    }

    public int getSelectedBirb() {
        return selectedBirb;
    }

    public void setPlayerName(String playerName) {
        if (playerName != null && !playerName.trim().isEmpty()) {
            this.playerName = playerName.trim();
        }
    }

    public void stopGameLoop() {
        SoundManager.stop("beibirb-playing");
        if (gameTime != null) {
            gameTime.stop();
        }
    }

    // Stops the game loop, removes the global key listener, and closes the frame
    public void cleanupAndDispose() {
        stopGameLoop();
        if (keyDispatcher != null) {
            KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(keyDispatcher);
            keyDispatcher = null;
        }
        dispose();
    }

    public void onGameOver() {
        if (facade != null) {
            facade.endSession(scoreboard.getCounter());
            return;
        }

        if (gameOverShown) {
            return;
        }
        gameOverShown = true;
        int finalScore = scoreboard.getCounter();
        int previousBest = StartFrame.getBestScore(playerName);
        boolean isNewBest = finalScore > previousBest;
        int bestScore = Math.max(previousBest, finalScore);
        StartFrame.writeScore(playerName, finalScore, selectedBirb, selectedSprite);

        GameOverDialog dialog = new GameOverDialog(playerName, finalScore, bestScore, isNewBest);
        dialog.setOnPlayCallback(() -> resetGame(playerName));
        dialog.setOnBackToMenuCallback(() -> {
            setVisible(false);
            StartFrame startFrame = new StartFrame();
            startFrame.setPlayerName(playerName);
            startFrame.setOnPlayCallback(() -> {
                birdType = BirdType.getBirdType(startFrame.getSelectedBirb());
                resetGame(startFrame.getPlayerName());
                setVisible(true);
            });
            startFrame.setVisible(true);
        });
        dialog.setVisible(true);
    }

    public void resetGame(String newPlayerName) {
        setPlayerName(newPlayerName);
        resetGame();
    }

    private void resetGame() {
        gameOverShown = false;
        bird = BirdFactory.create(birdType, birdSprite, playerName, new Point(8, 14), cellSize);
        pipes.clear();
        skyObjects.clear();
        groundObjects.clear();
        cameraPos.x = -offset.x/2;
        gameTime.resetGameTime();
        scoreboard.reset();
        gameTime.reset();
        mainPanel.repaint();
        initializeBackground();
        toFront();
        requestFocus();
    }

    public void addPipe(int max) {
        pipes.add(new Pipe(cols + 1 + getCameraX(), gameRows, cellSize, max));
    }

    public void addGroundObject() {
        int spawnCol = groundObjects.isEmpty()
                ? cols + getCameraX() + groundObjectOffset
                : groundObjects.getLast().getCol() + groundObjects.getLast().getWidth();
        groundObjects.add(new GroundObject(spawnCol, gameRows, cellSize));
    }

    public void addGroundObject(int x) {
        groundObjects.add(new GroundObject(x, gameRows, cellSize));
    }

    public ArrayList<GroundObject> getGroundObjects() {
        return groundObjects;
    }

    public void addSkyObject() {
        skyObjects.add(new SkyObject(cols + 1 + getCameraX() + skyObjectOffset, gameRows, cellSize));
    }

    public void addSkyObject(int x) {
        skyObjects.add(new SkyObject(x, gameRows, cellSize));
    }

    public ArrayList<SkyObject> getSkyObjects() {
        return skyObjects;
    }

    public static void main(String[] args) {
        new GameFacade().startSession();
    }
}