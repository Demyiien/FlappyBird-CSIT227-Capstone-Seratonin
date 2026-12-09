package flapibirb.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;

public class GameOverDialog extends JDialog {

    private Runnable onPlayCallback;
    private Runnable onBackToMenuCallback;

    public GameOverDialog(String playerName, int score, int bestScore, boolean isNewBest) {
        super((Frame) null, "Game Over", false);

        String cleanPlayerName = (playerName != null && !playerName.trim().isEmpty()) ? playerName.trim() : "Player";
        Image backgroundImage = StartFrame.loadBackgroundImage();
        BufferedImage bannerImg = StartFrame.createSolidFlappyBanner("Game Over", StartFrame.flappyBirby105);

        JPanel pnlMain = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                }
                if (bannerImg != null) {
                    int startX = (getWidth() - bannerImg.getWidth()) / 2;
                    g.drawImage(bannerImg, startX, 12, null);
                }
            }
        };
        pnlMain.setBorder(new EmptyBorder(130, 50, 35, 50));

        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setPreferredSize(new Dimension(500, 270));
        StartFrame.styleCreamCardPanel(cardPanel, 16, backgroundImage, pnlMain);

        GridBagConstraints cardGbc = new GridBagConstraints();
        cardGbc.gridy = 0;
        cardGbc.fill = GridBagConstraints.BOTH;
        cardGbc.weighty = 1.0;

        // Left column: MEDAL header + medal sprite + player name
        JPanel medalCol = new JPanel(new GridBagLayout());
        medalCol.setOpaque(false);
        medalCol.setPreferredSize(new Dimension(210, 200));
        GridBagConstraints mGbc = new GridBagConstraints();
        mGbc.gridx = 0;
        mGbc.anchor = GridBagConstraints.CENTER;

        JLabel medalTitleLbl = new JLabel("MEDAL", SwingConstants.CENTER);
        medalTitleLbl.setFont(StartFrame.pressStart14);
        medalTitleLbl.setForeground(StartFrame.SECTION_ORANGE);
        mGbc.gridy = 0;
        mGbc.insets = new Insets(2, 0, 10, 0);
        medalCol.add(medalTitleLbl, mGbc);

        int rank = StartFrame.getRank(cleanPlayerName, score);
        String medalPath;
        if (rank == 1) medalPath = "/medals/gold-medal.png";
        else if (rank == 2) medalPath = "/medals/silver-medal.png";
        else if (rank == 3) medalPath = "/medals/bronze-medal.png";
        else medalPath = "/medals/no-medal.png";

        int medalW = 64;
        int medalH = 80;
        BufferedImage medalImg = StartFrame.loadSyncScaledImage(medalPath, medalW, medalH);
        JLabel medalLabel = (medalImg != null) ? new JLabel(new ImageIcon(medalImg)) : new JLabel();
        medalLabel.setPreferredSize(new Dimension(medalW, medalH));
        mGbc.gridy = 1;
        mGbc.insets = new Insets(0, 0, 12, 0);
        medalCol.add(medalLabel, mGbc);

        JLabel playerNameLbl = new JLabel(cleanPlayerName, SwingConstants.CENTER);
        playerNameLbl.setFont(StartFrame.pressStart14);
        playerNameLbl.setForeground(StartFrame.BORDER_NAVY);
        mGbc.gridy = 2;
        mGbc.insets = new Insets(0, 0, 2, 0);
        medalCol.add(playerNameLbl, mGbc);

        cardGbc.gridx = 0;
        cardGbc.weightx = 1.0;
        cardGbc.insets = new Insets(4, 10, 4, 10);
        cardPanel.add(medalCol, cardGbc);

        // Center vertical divider
        JPanel divider = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(StartFrame.CARD_DIVIDER);
                g.fillRect(0, 10, 2, Math.max(0, getHeight() - 20));
            }
        };
        divider.setOpaque(false);
        divider.setPreferredSize(new Dimension(2, 180));
        cardGbc.gridx = 1;
        cardGbc.weightx = 0.0;
        cardGbc.fill = GridBagConstraints.VERTICAL;
        cardGbc.insets = new Insets(4, 0, 4, 0);
        cardPanel.add(divider, cardGbc);

        // Right column: SCORE and BEST
        JPanel scoreCol = new JPanel(new GridBagLayout());
        scoreCol.setOpaque(false);
        scoreCol.setPreferredSize(new Dimension(210, 200));
        GridBagConstraints sGbc = new GridBagConstraints();
        sGbc.gridx = 0;
        sGbc.anchor = GridBagConstraints.CENTER;

        JLabel scoreTitleLbl = new JLabel("SCORE", SwingConstants.CENTER);
        scoreTitleLbl.setFont(StartFrame.pressStart14);
        scoreTitleLbl.setForeground(StartFrame.SECTION_ORANGE);
        sGbc.gridy = 0;
        sGbc.insets = new Insets(2, 0, 12, 0);
        scoreCol.add(scoreTitleLbl, sGbc);

        JLabel scoreValueLbl = new JLabel(String.valueOf(score), SwingConstants.CENTER);
        scoreValueLbl.setFont(StartFrame.number40);
        scoreValueLbl.setForeground(StartFrame.BORDER_NAVY);
        sGbc.gridy = 1;
        sGbc.insets = new Insets(0, 0, 20, 0);
        scoreCol.add(scoreValueLbl, sGbc);

        JPanel bestHeaderPnl = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        bestHeaderPnl.setOpaque(false);
        if (isNewBest) {
            JLabel newBadge = new JLabel("NEW");
            newBadge.setFont(StartFrame.pressStart9);
            newBadge.setForeground(Color.WHITE);
            newBadge.setOpaque(true);
            newBadge.setBackground(StartFrame.TEXT_RED);
            newBadge.setBorder(new EmptyBorder(3, 5, 3, 5));
            bestHeaderPnl.add(newBadge);
        }
        JLabel bestTitleLbl = new JLabel("BEST");
        bestTitleLbl.setFont(StartFrame.pressStart14);
        bestTitleLbl.setForeground(StartFrame.SECTION_ORANGE);
        bestHeaderPnl.add(bestTitleLbl);

        sGbc.gridy = 2;
        sGbc.insets = new Insets(0, 0, 12, 0);
        scoreCol.add(bestHeaderPnl, sGbc);

        JLabel bestValueLbl = new JLabel(String.valueOf(bestScore), SwingConstants.CENTER);
        bestValueLbl.setFont(StartFrame.number40);
        bestValueLbl.setForeground(StartFrame.BORDER_NAVY);
        sGbc.gridy = 3;
        sGbc.insets = new Insets(0, 0, 2, 0);
        scoreCol.add(bestValueLbl, sGbc);

        cardGbc.gridx = 2;
        cardGbc.weightx = 1.0;
        cardGbc.fill = GridBagConstraints.BOTH;
        cardGbc.insets = new Insets(4, 10, 4, 10);
        cardPanel.add(scoreCol, cardGbc);

        // Bottom row: "Play Again", podium Leaderboard button, "Back to Menu"
        JButton playAgainBtn = new JButton("Play Again");
        StartFrame.styleGoldRoundedButton(playAgainBtn, StartFrame.pressStart12, new Insets(14, 16, 14, 16));
        playAgainBtn.addActionListener(e -> {
            dispose();
            if (onPlayCallback != null) {
                onPlayCallback.run();
            }
        });

        JButton leaderboardBtn = new JButton(createPodiumIcon());
        leaderboardBtn.setToolTipText("Leaderboard");
        StartFrame.styleGoldRoundedButton(leaderboardBtn, StartFrame.pressStart12, new Insets(12, 16, 12, 16));
        leaderboardBtn.addActionListener(e -> {
            LeaderboardDialog lbDialog = new LeaderboardDialog(this);
            lbDialog.setVisible(true);
        });

        JButton backToMenuBtn = new JButton("Back to Menu");
        StartFrame.styleGoldRoundedButton(backToMenuBtn, StartFrame.pressStart12, new Insets(14, 16, 14, 16));
        backToMenuBtn.addActionListener(e -> {
            dispose();
            if (onBackToMenuCallback != null) {
                onBackToMenuCallback.run();
            }
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnRow.setOpaque(false);
        btnRow.add(playAgainBtn);
        btnRow.add(leaderboardBtn);
        btnRow.add(backToMenuBtn);

        GridBagConstraints mainGbc = new GridBagConstraints();
        mainGbc.gridx = 0;
        mainGbc.anchor = GridBagConstraints.CENTER;

        mainGbc.gridy = 0;
        mainGbc.insets = new Insets(0, 0, 22, 0);
        pnlMain.add(cardPanel, mainGbc);

        mainGbc.gridy = 1;
        mainGbc.insets = new Insets(0, 0, 0, 0);
        pnlMain.add(btnRow, mainGbc);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                StartFrame.showExitConfirmation(GameOverDialog.this);
            }
        });
        setContentPane(pnlMain);
        setAlwaysOnTop(true);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    public void setOnPlayCallback(Runnable onPlayCallback) {
        this.onPlayCallback = onPlayCallback;
    }

    public void setOnBackToMenuCallback(Runnable onBackToMenuCallback) {
        this.onBackToMenuCallback = onBackToMenuCallback;
    }

    private Icon createPodiumIcon() {
        int w = 26;
        int h = 18;
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

                int barW = w / 3;
                int h1 = h;
                int h2 = (int) (h * 0.68);
                int h3 = (int) (h * 0.45);

                g2.setColor(StartFrame.BORDER_NAVY);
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
