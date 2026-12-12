package flapibirb.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;

// Dialog displayed when the birb dies, showing Medal, Score, Best, and action buttons
public class GameOverDialog extends JDialog {

    private Runnable onPlayCallback;
    private Runnable onBackToMenuCallback;

    // Builds the Game Over UI with the player's medal, score, best score, and 3 buttons
    public GameOverDialog(String playerName, int score, int bestScore, boolean isNewBest) {
        super((Frame) null, "Game Over", false);

        String cleanPlayerName = (playerName != null && !playerName.trim().isEmpty()) ? playerName.trim() : "Player";
        Image bgImage = StartFrame.loadBackgroundImage();
        BufferedImage imgBanner = StartFrame.createSolidFlappyBanner("Game Over", StartFrame.flappyBirby105);

        // Main background panel with city backdrop and "Game Over" top banner
        JPanel pnlMain = new JPanel(new GridBagLayout()) {
            // Paints the city backdrop and centers the "Game Over" banner near the top
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                }
                if (imgBanner != null) {
                    int startX = (getWidth() - imgBanner.getWidth()) / 2;
                    g.drawImage(imgBanner, startX, 12, null);
                }
            }
        };
        pnlMain.setBorder(new EmptyBorder(130, 50, 35, 50));

        // Rounded cream summary card holding MEDAL (left) and SCORE/BEST (right)
        JPanel pnlCard = new JPanel(new GridBagLayout());
        pnlCard.setPreferredSize(new Dimension(500, 270));
        StartFrame.styleCreamCardPanel(pnlCard, 16, bgImage, pnlMain);

        // Shared GridBagConstraints for the 3 columns inside pnlCard
        GridBagConstraints gbcCard = new GridBagConstraints();
        gbcCard.gridy = 0;
        gbcCard.fill = GridBagConstraints.BOTH;
        gbcCard.weighty = 1.0;

        // Left column container holding MEDAL, the medal image, and player name
        JPanel pnlMedalCol = new JPanel(new GridBagLayout());
        pnlMedalCol.setOpaque(false);
        pnlMedalCol.setPreferredSize(new Dimension(210, 200));
        GridBagConstraints gbcMedal = new GridBagConstraints();
        gbcMedal.gridx = 0;
        gbcMedal.anchor = GridBagConstraints.CENTER;

        // "MEDAL" section header at the top of the left column
        JLabel lblMedalTitle = new JLabel("MEDAL", SwingConstants.CENTER);
        lblMedalTitle.setFont(StartFrame.pressStart14);
        lblMedalTitle.setForeground(StartFrame.sectionOrange);
        gbcMedal.gridy = 0;
        gbcMedal.insets = new Insets(2, 0, 10, 0);
        pnlMedalCol.add(lblMedalTitle, gbcMedal);

        // Resolve medal sprite based on the player's leaderboard rank (1=gold, 2=silver, 3=bronze, else gray)
        int rank = StartFrame.getRank(cleanPlayerName, score);
        String medalPath;
        if (rank == 1) medalPath = "/medals/gold-medal.png";
        else if (rank == 2) medalPath = "/medals/silver-medal.png";
        else if (rank == 3) medalPath = "/medals/bronze-medal.png";
        else medalPath = "/medals/no-medal.png";

        // Load and display the 64x80 medal image (or empty label if missing)
        int medalW = 64;
        int medalH = 80;
        BufferedImage imgMedal = StartFrame.loadSyncScaledImage(medalPath, medalW, medalH);
        JLabel lblMedal = (imgMedal != null) ? new JLabel(new ImageIcon(imgMedal)) : new JLabel();
        lblMedal.setPreferredSize(new Dimension(medalW, medalH));
        gbcMedal.gridy = 1;
        gbcMedal.insets = new Insets(0, 0, 12, 0);
        pnlMedalCol.add(lblMedal, gbcMedal);

        // Displays the player's name below the medal
        JLabel lblPlayerName = new JLabel(cleanPlayerName, SwingConstants.CENTER);
        lblPlayerName.setFont(StartFrame.pressStart14);
        lblPlayerName.setForeground(StartFrame.borderNavy);
        gbcMedal.gridy = 2;
        gbcMedal.insets = new Insets(0, 0, 2, 0);
        pnlMedalCol.add(lblPlayerName, gbcMedal);

        // Adds the left medal column to the summary card
        gbcCard.gridx = 0;
        gbcCard.weightx = 1.0;
        gbcCard.insets = new Insets(4, 10, 4, 10);
        pnlCard.add(pnlMedalCol, gbcCard);

        // Center vertical divider separating Medal and Score columns
        JPanel pnlDivider = new JPanel() {
            // Paints a 2px-wide vertical tan line with 10px top/bottom padding
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(StartFrame.cardDivider);
                g.fillRect(0, 10, 2, Math.max(0, getHeight() - 20));
            }
        };
        pnlDivider.setOpaque(false);
        pnlDivider.setPreferredSize(new Dimension(2, 180));

        // Places the divider in the middle column of the summary card
        gbcCard.gridx = 1;
        gbcCard.weightx = 0.0;
        gbcCard.fill = GridBagConstraints.VERTICAL;
        gbcCard.insets = new Insets(4, 0, 4, 0);
        pnlCard.add(pnlDivider, gbcCard);

        // Right column container holding SCORE and BEST
        JPanel pnlScoreCol = new JPanel(new GridBagLayout());
        pnlScoreCol.setOpaque(false);
        pnlScoreCol.setPreferredSize(new Dimension(210, 200));
        GridBagConstraints gbcScore = new GridBagConstraints();
        gbcScore.gridx = 0;
        gbcScore.anchor = GridBagConstraints.CENTER;

        // Current run score header label
        JLabel lblScoreTitle = new JLabel("SCORE", SwingConstants.CENTER);
        lblScoreTitle.setFont(StartFrame.pressStart14);
        lblScoreTitle.setForeground(StartFrame.sectionOrange);
        gbcScore.gridy = 0;
        gbcScore.insets = new Insets(2, 0, 12, 0);
        pnlScoreCol.add(lblScoreTitle, gbcScore);

        // Large number label showing the player's current run score
        JLabel lblScoreValue = new JLabel(String.valueOf(score), SwingConstants.CENTER);
        lblScoreValue.setFont(StartFrame.number40);
        lblScoreValue.setForeground(StartFrame.borderNavy);
        gbcScore.gridy = 1;
        gbcScore.insets = new Insets(0, 0, 20, 0);
        pnlScoreCol.add(lblScoreValue, gbcScore);

        // Container for the optional "NEW" badge + "BEST" label
        JPanel pnlBestHeader = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        pnlBestHeader.setOpaque(false);
        // Shows a red "NEW" badge when the player sets a new personal best
        if (isNewBest) {
            JLabel lblNewBadge = new JLabel("NEW");
            lblNewBadge.setFont(StartFrame.pressStart9);
            lblNewBadge.setForeground(Color.WHITE);
            lblNewBadge.setOpaque(true);
            lblNewBadge.setBackground(StartFrame.textRed);
            lblNewBadge.setBorder(new EmptyBorder(3, 5, 3, 5));
            pnlBestHeader.add(lblNewBadge);
        }

        // "BEST" header label placed above the best score number
        JLabel lblBestTitle = new JLabel("BEST");
        lblBestTitle.setFont(StartFrame.pressStart14);
        lblBestTitle.setForeground(StartFrame.sectionOrange);
        pnlBestHeader.add(lblBestTitle);
        gbcScore.gridy = 2;
        gbcScore.insets = new Insets(0, 0, 12, 0);
        pnlScoreCol.add(pnlBestHeader, gbcScore);

        // Large number label showing the player's all-time best score
        JLabel lblBestValue = new JLabel(String.valueOf(bestScore), SwingConstants.CENTER);
        lblBestValue.setFont(StartFrame.number40);
        lblBestValue.setForeground(StartFrame.borderNavy);
        gbcScore.gridy = 3;
        gbcScore.insets = new Insets(0, 0, 2, 0);
        pnlScoreCol.add(lblBestValue, gbcScore);

        // Adds the right score column to the summary card
        gbcCard.gridx = 2;
        gbcCard.weightx = 1.0;
        gbcCard.fill = GridBagConstraints.BOTH;
        gbcCard.insets = new Insets(4, 10, 4, 10);
        pnlCard.add(pnlScoreCol, gbcCard);

        // "Play Again" button: closes Game Over and restarts the game
        JButton btnPlayAgain = new JButton("Play Again");
        StartFrame.styleGoldRoundedButton(btnPlayAgain, StartFrame.pressStart12, new Insets(14, 16, 14, 16));
        btnPlayAgain.addActionListener(e -> {
            dispose();
            if (onPlayCallback != null) {
                onPlayCallback.run();
            }
        });

        // Podium button: opens the modal LeaderboardDialog
        JButton btnLeaderboard = new JButton(createPodiumIcon());
        btnLeaderboard.setToolTipText("Leaderboard");
        StartFrame.styleGoldRoundedButton(btnLeaderboard, StartFrame.pressStart12, new Insets(12, 16, 12, 16));
        btnLeaderboard.addActionListener(e -> {
            LeaderboardDialog dlgLeaderboard = new LeaderboardDialog(this);
            dlgLeaderboard.setVisible(true);
        });

        // "Back to Menu" button: closes Game Over and returns to StartFrame
        JButton btnBackToMenu = new JButton("Back to Menu");
        StartFrame.styleGoldRoundedButton(btnBackToMenu, StartFrame.pressStart12, new Insets(14, 16, 14, 16));
        btnBackToMenu.addActionListener(e -> {
            dispose();
            if (onBackToMenuCallback != null) {
                onBackToMenuCallback.run();
            }
        });

        // Horizontal row holding the 3 bottom action buttons (non-focusable so Space/Enter triggers restart prompt)
        btnPlayAgain.setFocusable(false);
        btnLeaderboard.setFocusable(false);
        btnBackToMenu.setFocusable(false);
        JPanel pnlBtnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        pnlBtnRow.setOpaque(false);
        pnlBtnRow.add(btnPlayAgain);
        pnlBtnRow.add(btnLeaderboard);
        pnlBtnRow.add(btnBackToMenu);

        // Stacks the summary card above the button row inside pnlMain
        GridBagConstraints gbcMain = new GridBagConstraints();
        gbcMain.gridx = 0;
        gbcMain.anchor = GridBagConstraints.CENTER;

        gbcMain.gridy = 0;
        gbcMain.insets = new Insets(0, 0, 22, 0);
        pnlMain.add(pnlCard, gbcMain);

        gbcMain.gridy = 1;
        gbcMain.insets = new Insets(0, 0, 0, 0);
        pnlMain.add(pnlBtnRow, gbcMain);

        // Window close interception -> themed "Leave Game" confirmation dialog
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                StartFrame.showExitConfirmation(GameOverDialog.this);
            }
        });

        // Keyboard shortcut: pressing Space, W, or Enter asks whether to restart the game
        InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getRootPane().getActionMap();
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "promptRestart");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_W, 0), "promptRestart");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "promptRestart");
        am.put("promptRestart", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                StartFrame.showThemedDialog(
                        GameOverDialog.this,
                        "Restart Game",
                        "Would you like to restart the game?",
                        "Restart",
                        () -> {
                            dispose();
                            if (onPlayCallback != null) {
                                onPlayCallback.run();
                            }
                        },
                        "Cancel"
                );
            }
        });

        // Finalizes dialog properties, keeps it on top, and centers on screen
        setContentPane(pnlMain);
        setAlwaysOnTop(true);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    // Registers callback invoked when "Play Again" is clicked
    public void setOnPlayCallback(Runnable onPlayCallback) {
        this.onPlayCallback = onPlayCallback;
    }

    // Registers callback invoked when "Back to Menu" is clicked
    public void setOnBackToMenuCallback(Runnable onBackToMenuCallback) {
        this.onBackToMenuCallback = onBackToMenuCallback;
    }

    // Draws a 3-step retro podium icon for the Leaderboard button
    private Icon createPodiumIcon() {
        int w = 26;
        int h = 18;
        return new Icon() {
            // Draws 3 navy bars (3rd on left, 1st tallest in center, 2nd on right)
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

                int barW = w / 3;
                int h1 = h;
                int h2 = (int) (h * 0.68);
                int h3 = (int) (h * 0.45);

                g2.setColor(StartFrame.borderNavy);
                g2.fillRect(x, y + (h - h3), barW - 1, h3);
                g2.fillRect(x + barW, y, barW - 1, h1);
                g2.fillRect(x + barW * 2, y + (h - h2), barW - 1, h2);

                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return w;
            }

            @Override
            public int getIconHeight() {
                return h;
            }
        };
    }
}
