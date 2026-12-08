package flapibirb.view;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.List;
import java.util.ArrayList;

public class StartLeaderboardDialog extends JFrame implements ActionListener {

    // form contents
    private JPanel pnlMain;
    private JPanel startPnl;
    private JPanel leaderboardPnl;
    private JTextField tfName;
    private JRadioButton birb1rb;
    private JRadioButton birb2rb;
    private JRadioButton birb3rb;
    private JRadioButton birb4rb;
    private JRadioButton birb5rb;
    private JRadioButton birb6rb;
    private JButton playButton;
    private JLabel nameLabel;
    private JLabel birbChoiceLabel;
    private JLabel leaderboardLabel;
    private JTable leaderboardTbl;

    // colors
    private static final Color CARD_CREAM = new Color(246, 243, 235);
    private static final Color CARD_DIVIDER = new Color(224, 208, 172);
    private static final Color BORDER_NAVY = new Color(36, 52, 92);
    private static final Color SELECT_GOLD_BG = new Color(255, 238, 175);
    private static final Color GOLD_BTN = new Color(247, 195, 37);
    private static final Color TBL_HEADER_BG = new Color(184, 196, 245);
    private static final Color ROW_EVEN = new Color(239, 236, 228);
    private static final Color ROW_ODD = new Color(230, 226, 216);

    // leaderboard colors
    private static final Color RANK_GOLD_TEXT = new Color(204, 145, 0);
    private static final Color RANK_SILVER_TEXT = new Color(112, 120, 132);
    private static final Color RANK_BRONZE_TEXT = new Color(166, 94, 46);

    // fonts
    private static final Font flappyBirdy105 = loadCustomFont("/FlappyBirdy.ttf", 105f);
    private static final Font pressStart18 = loadCustomFont("/PressStart2P-Regular.ttf", 18f);
    private static final Font pressStart16 = loadCustomFont("/PressStart2P-Regular.ttf", 16f);
    private static final Font pressStart13 = loadCustomFont("/PressStart2P-Regular.ttf", 13f);
    private static final Font pressStart12 = loadCustomFont("/PressStart2P-Regular.ttf", 12f);
    private static final Font pressStart14 = loadCustomFont("/PressStart2P-Regular.ttf", 14f);
    private static final Font pressStart9 = loadCustomFont("/PressStart2P-Regular.ttf", 9f);
    private static final Font number40 = loadCustomFont("/NumberFont.ttf", 40f);

    // bird information
    private static final String[][] birdInformation = {
            {"Jay Seratowl", "/birds/seratowl.png", "/birds/seratowl.png", "Normal", "Normal"},
            {"Liyahkeet", "/birds/liyahkeet.png", "/birds/liyahkeet.png", "Fast", "Low"},
            {"TJ Parrot", "/birds/tjparrot.png", "/birds/tjparrot.png", "Slow", "High"},
            {"Sparrhow", "/birds/sparrhow.png", "/birds/sparrhow.png", "Very Fast", "Normal"},
            {"Damiwren", "/birds/damiwren.png", "/birds/damiwren.png", "Normal", "Very Low"},
            {"Zhitella", "/birds/zhitella.png", "/birds/zhitella.png", "Fast", "High"}
    };

    // pnlMain bg & banner fields
    private final Image backgroundImage = loadBackgroundImage();
    private BufferedImage cachedBannerImg;

    // ButtonGroup so only one can be picked at a time
    private boolean started = false;
    private boolean gameOverMode = false;
    private JDialog gameOverDialog;
    private String gameOverPlayerName = "";
    private Runnable onPlayCallback;
    private Runnable onNewGameCallback;

    // for file handling
    private static final String leaderboardFile = "leaderboard.txt";
    private static final int maxEntries = 100;

    private static final String[] BIRB_NAMES = {
            "Jay Seratowl",
            "LiyahKeet",
            "TJ Parrot",
            "SparRhow",
            "DamiWren",
            "ZhiTella"
    };

    private static final String[] BIRB_PATHS = {
            "/birds/seratowl.png",
            "/birds/liyahkeet.png",
            "/birds/tjparrot.png",
            "/birds/sparrhow.png",
            "/birds/damiwren.png",
            "/birds/zhitella.png"
    };

    private static String lastSelectedBirbName = BIRB_NAMES[0];
    private final Map<String, ImageIcon> birbTableIcons = new HashMap<>();

    public StartLeaderboardDialog() {
        // load FlappyBirdy.ttf for the big top sign and PressStart2P-Regular.ttf for all UI text
        bannerFont = loadCustomFont("/FlappyBirdy.ttf", 105f);
        Font titleFont = loadCustomFont("/PressStart2P-Regular.ttf", 18f);
        Font labelFont = loadCustomFont("/PressStart2P-Regular.ttf", 15f);
        Font buttonFont = loadCustomFont("/PressStart2P-Regular.ttf", 16f);
        Font inputFont = loadCustomFont("/PressStart2P-Regular.ttf", 13f);
        Font tableHeaderFont = loadCustomFont("/PressStart2P-Regular.ttf", 11f);
        Font tableBodyFont = loadCustomFont("/PressStart2P-Regular.ttf", 11f);

        // pre-render the Flappy Birb logo image for the start screen
        cachedBannerImg = loadSmoothScaledImage("/flappyBirbLogo.png", 260, 106);
        cachedBannerBirdImg = null;

        // pre-cache 24x24 sprites for the leaderboard Birb column
        for (int i = 0; i < BIRB_NAMES.length; i++) {
            BufferedImage img = loadSmoothScaledImage(BIRB_PATHS[i], 24, 24);
            if (img != null) {
                ImageIcon icon = new ImageIcon(img);
                birbTableIcons.put(BIRB_NAMES[i].toLowerCase(), icon);
                birbTableIcons.put(String.valueOf(i + 1), icon);
            }
        }

        // initialize birbGroup ButtonGroup
        birbGroup = new ButtonGroup();
        birbGroup.add(birb1rb);
        birbGroup.add(birb2rb);
        birbGroup.add(birb3rb);
        birbGroup.add(birb4rb);
        birbGroup.add(birb5rb);
        birbGroup.add(birb6rb);

        // setup birb radio buttons with original 40x40 custom badge icons
        setupBirbOption(birb1rb, BIRB_PATHS[0], BIRB_PATHS[0]);
        setupBirbOption(birb2rb, BIRB_PATHS[1], BIRB_PATHS[1]);
        setupBirbOption(birb3rb, BIRB_PATHS[2], BIRB_PATHS[2]);
        setupBirbOption(birb4rb, BIRB_PATHS[3], BIRB_PATHS[3]);
        setupBirbOption(birb5rb, BIRB_PATHS[4], BIRB_PATHS[4]);
        setupBirbOption(birb6rb, BIRB_PATHS[5], BIRB_PATHS[5]);

        // pre-render the Flappy Birb logo image for the start screen
        cachedBannerImg = loadSmoothScaledImage("/flappy-birb.png", 260, 106);

        // setup birb radio buttons with original 40x40 custom badge icons
        JRadioButton[] birdButtons = {
                birb1rb,
                birb2rb,
                birb3rb,
                birb4rb,
                birb5rb,
                birb6rb,
        };
        for (int i = 0; i < birdInformation.length; i++) {
            setupBirbOption(birdButtons[i], birdInformation[i][1], birdInformation[i][2]);
        }

        // default selection so a birb is always chosen
        birb1rb.setSelected(true);

        // add top padding so the big FLAPPY BIRB logo sits cleanly above both panels
        pnlMain.setBorder(new EmptyBorder(135, 40, 30, 40));

        // arrange startPnl and leaderboardPnl side-by-side with balanced proportions
        startPnl.setPreferredSize(new Dimension(430, 460));
        leaderboardPnl.setPreferredSize(new Dimension(490, 460));
        styleCreamCardPanel(startPnl, 16);
        styleCreamCardPanel(leaderboardPnl, 10);

        pnlMain.removeAll();
        pnlMain.setLayout(new GridBagLayout());
        GridBagConstraints mainLayoutGbc = new GridBagConstraints();
        mainLayoutGbc.gridy = 0;
        mainLayoutGbc.fill = GridBagConstraints.BOTH;
        mainLayoutGbc.weighty = 1.0;

        mainLayoutGbc.gridx = 0;
        mainLayoutGbc.weightx = 0.45;
        mainLayoutGbc.insets = new Insets(0, 0, 0, 22);
        pnlMain.add(startPnl, mainLayoutGbc);

        mainLayoutGbc.gridx = 1;
        mainLayoutGbc.weightx = 0.55;
        mainLayoutGbc.insets = new Insets(0, 0, 0, 0);
        pnlMain.add(leaderboardPnl, mainLayoutGbc);

        // style labels and text field with PressStart2P
        nameLabel.setFont(pressStart16);
        nameLabel.setForeground(BORDER_NAVY);

        birbChoiceLabel.setFont(pressStart16);
        birbChoiceLabel.setForeground(BORDER_NAVY);

        leaderboardLabel.setFont(pressStart18);
        leaderboardLabel.setForeground(BORDER_NAVY);
        leaderboardLabel.setBorder(new EmptyBorder(0, 0, 12, 0));

        tfName.setFont(pressStart13);
        tfName.setForeground(BORDER_NAVY);
        tfName.setBorder(BorderFactory.createEmptyBorder());
        tfName.setOpaque(false);

        JLabel charCountLbl = new JLabel("0/12", SwingConstants.RIGHT);
        charCountLbl.setFont(pressStart12);
        charCountLbl.setForeground(new Color(110, 120, 145));
        charCountLbl.setBorder(new EmptyBorder(0, 8, 0, 0));

        JPanel nameInputPnl = new JPanel(new BorderLayout());
        nameInputPnl.setBackground(Color.WHITE);
        nameInputPnl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_NAVY, 2, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        nameInputPnl.add(tfName, BorderLayout.CENTER);
        nameInputPnl.add(charCountLbl, BorderLayout.EAST);

        final boolean[] updatingName = {false};
        final boolean[] showingInvalidAlert = {false};
        Runnable handleNameChange = () -> {
            if (updatingName[0]) return;
            String raw = tfName.getText();
            String sanitized = raw.replaceAll("[^a-zA-Z0-9 _'-]", "");
            boolean hasInvalidChar = !raw.equals(sanitized);
            boolean tooLong = sanitized.length() > 12;
            String finalText = tooLong ? sanitized.substring(0, 12) : sanitized;

            if (hasInvalidChar || tooLong) {
                updatingName[0] = true;
                SwingUtilities.invokeLater(() -> {
                    tfName.setText(finalText);
                    int len = finalText.length();
                    charCountLbl.setText(len + "/12");
                    charCountLbl.setForeground(len >= 12 ? new Color(200, 50, 40) : new Color(110, 120, 145));
                    updatingName[0] = false;
                    if (hasInvalidChar && !showingInvalidAlert[0]) {
                        showingInvalidAlert[0] = true;
                        showThemedAlert(StartLeaderboardDialog.this, "Invalid Character",
                                "Only letters, numbers, spaces, -, _, and ' are allowed!");
                        showingInvalidAlert[0] = false;
                        tfName.requestFocus();
                    }
                });
            } else {
                int len = raw.length();
                charCountLbl.setText(len + "/12");
                charCountLbl.setForeground(len == 12 ? new Color(200, 50, 40) : new Color(110, 120, 145));
            }
        };
        tfName.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { handleNameChange.run(); }
            @Override public void removeUpdate(DocumentEvent e) { handleNameChange.run(); }
            @Override public void changedUpdate(DocumentEvent e) { handleNameChange.run(); }
        });

        // style playButton as wide gold pill button with PressStart2P
        styleGoldRoundedButton(playButton, pressStart16, new Insets(14, 56, 14, 56));

        // placeholder characteristics for each birb: {Species, Speed, Gravity}
        String[][] birbStats = {
                {"Jay Seratowl", "NORMAL", "NORMAL"},
                {"LiyahKeet", "FAST", "LOW"},
                {"TJ Parrot", "SLOW", "HIGH"},
                {"sparrhow", "VERY FAST", "NORMAL"},
                {"damiwren", "NORMAL", "VERY LOW"},
                {"zhitella", "FAST", "HIGH"}
        };
        JRadioButton[] birbButtons = {birb1rb, birb2rb, birb3rb, birb4rb, birb5rb, birb6rb};

        JLabel speciesValLbl = new JLabel(birdInformation[0][0], SwingConstants.RIGHT);
        JLabel speedValLbl = new JLabel(birdInformation[0][3].toUpperCase(), SwingConstants.RIGHT);
        JLabel gravityValLbl = new JLabel(birdInformation[0][4].toUpperCase(), SwingConstants.RIGHT);

        for (int i = 0; i < birdButtons.length; i++) {
            final int idx = i;
            birbButtons[i].addActionListener(e -> {
                speciesValLbl.setText(birbStats[idx][0]);
                speedValLbl.setText(birbStats[idx][1]);
                gravityValLbl.setText(birbStats[idx][2]);
                lastSelectedBirbName = BIRB_NAMES[idx];
            birdButtons[i].addActionListener(e -> {
                speciesValLbl.setText(birdInformation[idx][0]);
                speedValLbl.setText(birdInformation[idx][3].toUpperCase());
                gravityValLbl.setText(birdInformation[idx][4].toUpperCase());
            });
        }

        // build characteristics panel (Species, Speed, Gravity)
        JPanel statsPnl = new JPanel(new GridBagLayout());
        statsPnl.setOpaque(false);
        String[] statNames = {"Species", "Speed", "Gravity"};
        JLabel[] statValues = {speciesValLbl, speedValLbl, gravityValLbl};
        GridBagConstraints stGbc = new GridBagConstraints();
        stGbc.insets = new Insets(7, 0, 7, 0);
        for (int r = 0; r < statNames.length; r++) {
            JLabel keyLbl = new JLabel(statNames[r], SwingConstants.LEFT);
            keyLbl.setFont(pressStart12);
            keyLbl.setForeground(BORDER_NAVY);
            stGbc.gridx = 0;
            stGbc.gridy = r;
            stGbc.weightx = 0.0;
            stGbc.anchor = GridBagConstraints.WEST;
            stGbc.fill = GridBagConstraints.NONE;
            statsPnl.add(keyLbl, stGbc);

            statValues[r].setFont(pressStart12);
            statValues[r].setForeground(BORDER_NAVY);
            stGbc.gridx = 1;
            stGbc.weightx = 1.0;
            stGbc.anchor = GridBagConstraints.EAST;
            stGbc.fill = GridBagConstraints.HORIZONTAL;
            statsPnl.add(statValues[r], stGbc);
        }

        // arrange startPnl with birb row + characteristics + Start button (GridLayout keeps all 6 on one row)
        JPanel birbRow = new JPanel(new GridLayout(1, 6, 4, 0));
        birbRow.setOpaque(false);
        for (JRadioButton rb : birdButtons) {
            birbRow.add(rb);
        }

        startPnl.removeAll();
        startPnl.setLayout(new GridBagLayout());
        GridBagConstraints sPnlGbc = new GridBagConstraints();
        sPnlGbc.gridx = 0;
        sPnlGbc.weightx = 1.0;

        // Top: Enter name + text field
        sPnlGbc.gridy = 0;
        sPnlGbc.weighty = 0.0;
        sPnlGbc.fill = GridBagConstraints.NONE;
        sPnlGbc.anchor = GridBagConstraints.CENTER;
        sPnlGbc.insets = new Insets(22, 0, 12, 0);
        startPnl.add(nameLabel, sPnlGbc);

        sPnlGbc.gridy = 1;
        sPnlGbc.fill = GridBagConstraints.HORIZONTAL;
        sPnlGbc.insets = new Insets(0, 16, 0, 16);
        startPnl.add(nameInputPnl, sPnlGbc);

        // Flexible space between name input and birb chooser
        sPnlGbc.gridy = 2;
        sPnlGbc.weighty = 1.0;
        sPnlGbc.fill = GridBagConstraints.VERTICAL;
        sPnlGbc.insets = new Insets(0, 0, 0, 0);
        startPnl.add(Box.createVerticalGlue(), sPnlGbc);

        // Middle: Choose your Birb + 6 birb icons
        sPnlGbc.gridy = 3;
        sPnlGbc.weighty = 0.0;
        sPnlGbc.fill = GridBagConstraints.NONE;
        sPnlGbc.insets = new Insets(0, 0, 12, 0);
        startPnl.add(birbChoiceLabel, sPnlGbc);

        sPnlGbc.gridy = 4;
        sPnlGbc.insets = new Insets(0, 8, 0, 8);
        startPnl.add(birbRow, sPnlGbc);

        // Flexible space between birbs and specifications
        sPnlGbc.gridy = 5;
        sPnlGbc.weighty = 0.6;
        sPnlGbc.fill = GridBagConstraints.VERTICAL;
        sPnlGbc.insets = new Insets(0, 0, 0, 0);
        startPnl.add(Box.createVerticalGlue(), sPnlGbc);

        // Specifications (Species, Speed, Gravity)
        sPnlGbc.gridy = 6;
        sPnlGbc.weighty = 0.0;
        sPnlGbc.fill = GridBagConstraints.HORIZONTAL;
        sPnlGbc.insets = new Insets(0, 22, 0, 22);
        startPnl.add(statsPnl, sPnlGbc);

        // Flexible space pushing Start button lower
        sPnlGbc.gridy = 7;
        sPnlGbc.weighty = 1.0;
        sPnlGbc.fill = GridBagConstraints.VERTICAL;
        sPnlGbc.insets = new Insets(0, 0, 0, 0);
        startPnl.add(Box.createVerticalGlue(), sPnlGbc);

        // Bottom: Start button
        sPnlGbc.gridy = 8;
        sPnlGbc.weighty = 0.0;
        sPnlGbc.fill = GridBagConstraints.NONE;
        sPnlGbc.insets = new Insets(0, 0, 12, 0);
        startPnl.add(playButton, sPnlGbc);

        // leaderboard table setup (Rank, Birb, Name, Score — non-selectable and non-focusable)
        DefaultTableModel model = new DefaultTableModel(new String[]{"Rank", "Birb", "Name", "Score"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        leaderboardTbl.setModel(model);

        loadTop10();

        leaderboardTbl.setFont(pressStart12);
        leaderboardTbl.setShowGrid(false);
        leaderboardTbl.setIntercellSpacing(new Dimension(0, 0));
        leaderboardTbl.setForeground(BORDER_NAVY);
        leaderboardTbl.setBackground(ROW_ODD);
        leaderboardTbl.setFillsViewportHeight(true);
        leaderboardTbl.setRowSelectionAllowed(false);
        leaderboardTbl.setColumnSelectionAllowed(false);
        leaderboardTbl.setCellSelectionEnabled(false);
        leaderboardTbl.setFocusable(false);

        JTableHeader header = leaderboardTbl.getTableHeader();
        header.setBackground(TBL_HEADER_BG);
        header.setForeground(BORDER_NAVY);
        header.setFont(pressStart12);
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
                lbl.setFont(tableBodyFont);
                lbl.setBorder(null);
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setFont(pressStart12);

                Object rankVal = table.getValueAt(row, 0);
                if (rankVal instanceof Integer) {
                    int rank = (Integer) rankVal;
                    if (rank == 1) {
                        lbl.setForeground(RANK_GOLD_TEXT);
                    } else if (rank == 2) {
                        lbl.setForeground(RANK_SILVER_TEXT);
                    } else if (rank == 3) {
                        lbl.setForeground(RANK_BRONZE_TEXT);
                    } else {
                        lbl.setForeground(BORDER_NAVY);
                    }
                } else {
                    lbl.setForeground(BORDER_NAVY);
                }

                if (value instanceof ImageIcon) {
                    lbl.setIcon((ImageIcon) value);
                    lbl.setText("");
                } else {
                    lbl.setIcon(null);
                    lbl.setText(value != null ? value.toString() : "");
                }

                lbl.setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                return lbl;
            }
        };

        for (int i = 0; i < leaderboardTbl.getColumnCount(); i++) {
            leaderboardTbl.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
        leaderboardTbl.getColumnModel().getColumn(0).setPreferredWidth(70);
        leaderboardTbl.getColumnModel().getColumn(1).setPreferredWidth(68);
        leaderboardTbl.getColumnModel().getColumn(2).setPreferredWidth(185);
        leaderboardTbl.getColumnModel().getColumn(3).setPreferredWidth(95);

        // stretch the 10 rows dynamically to fill 100% of the scroll pane height
        SwingUtilities.invokeLater(() -> {
            Container parent = leaderboardTbl.getParent();
            if (parent instanceof JViewport) {
                fitRowsToViewport((JViewport) parent);
                parent.addComponentListener(new ComponentAdapter() {
                    @Override
                    public void componentResized(ComponentEvent e) {
                        fitRowsToViewport((JViewport) parent);
                    }
                });
            }
        });

        tfName.setName("tfName");
        birb1rb.setName("birb1rb");
        birb2rb.setName("birb2rb");
        birb3rb.setName("birb3rb");
        birb4rb.setName("birb4rb");
        birb5rb.setName("birb5rb");
        birb6rb.setName("birb6rb");
        playButton.setName("playButton");
        nameLabel.setName("nameLabel");
        birbChoiceLabel.setName("birbChoiceLabel");
        leaderboardLabel.setName("leaderboardLabel");
        leaderboardTbl.setName("leaderboardTbl");

        playButton.addActionListener(this);

        // Configure frame directly inside the constructor so callers (e.g., Game) get a ready window
        setContentPane(pnlMain);
        setTitle("Flappy Birb");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                showExitConfirmation(StartLeaderboardDialog.this);
            }
        });
        pack();
        setLocationRelativeTo(null);
    }

    public static String getBirbName(int birbIndex) {
        if (birbIndex >= 1 && birbIndex <= BIRB_NAMES.length) {
            return BIRB_NAMES[birbIndex - 1];
        }
        return BIRB_NAMES[0];
    }

    public String getSelectedBirbName() {
        return getBirbName(getSelectedBirb());
    }

    private ImageIcon getBirbIconByName(String birbName) {
        if (birbName != null) {
            String key = birbName.trim().toLowerCase();
            ImageIcon icon = birbTableIcons.get(key);
            if (icon != null) {
                return icon;
            }
        }
        return birbTableIcons.get(BIRB_NAMES[0].toLowerCase());
    }

    public String getPlayerName() {
        if (gameOverMode) {
            return gameOverPlayerName;
        }
        return tfName.getText().trim();
    }

    public void setPlayerName(String name) {
        tfName.setText(name != null ? name.trim() : "");
    }

    public static int getBestScore() {
        int best = 0;
        for (String[] entry : readAllFromFile()) {
            try {
                best = Math.max(best, Integer.parseInt(entry[1]));
            } catch (NumberFormatException ignored) {
            }
        }
        return best;
    }

    // reads leaderboard.txt and returns the highest recorded score for the given player (or 0 if none).
    public static int getBestScore(String playerName) {
        if (playerName == null || playerName.trim().isEmpty()) {
            return getBestScore();
        }
        String cleanName = playerName.trim().replace(",", " ").replace(":", " ");
        int best = 0;
        for (String[] entry : readAllFromFile()) {
            if (entry[0].equalsIgnoreCase(cleanName)) {
                try {
                    best = Math.max(best, Integer.parseInt(entry[1]));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return best;
    }

    // switches the dialog to a JDialog Game Over window with uniform 64x80 medals and aligned top/bottom edges
    public void setGameOverMode(String playerName, int score, int bestScore, boolean isNewBest) {
        this.gameOverMode = true;
        this.gameOverPlayerName = (playerName != null && !playerName.trim().isEmpty()) ? playerName.trim() : "Player";
        this.cachedBannerImg = createSolidFlappyBanner("Game Over", flappyBirdy105);

        Color sectionAccent = new Color(220, 118, 66);

        startPnl.removeAll();
        startPnl.setPreferredSize(new Dimension(500, 270));
        startPnl.setLayout(new GridBagLayout());

        GridBagConstraints cardGbc = new GridBagConstraints();
        cardGbc.gridy = 0;
        cardGbc.fill = GridBagConstraints.BOTH;
        cardGbc.weighty = 1.0;

        // Left column: MEDAL header + medal sprite + player name below
        JPanel medalCol = new JPanel(new GridBagLayout());
        medalCol.setOpaque(false);
        medalCol.setPreferredSize(new Dimension(210, 200));
        GridBagConstraints mGbc = new GridBagConstraints();
        mGbc.gridx = 0;
        mGbc.anchor = GridBagConstraints.CENTER;

        JLabel medalTitleLbl = new JLabel("MEDAL", SwingConstants.CENTER);
        medalTitleLbl.setFont(pressStart14);
        medalTitleLbl.setForeground(sectionAccent);
        mGbc.gridy = 0;
        mGbc.insets = new Insets(2, 0, 10, 0);
        medalCol.add(medalTitleLbl, mGbc);

        int rank = getRank(this.gameOverPlayerName, score);
        String medalPath;
        int medalW = 64;
        int medalH = 80;

        if (rank == 1) medalPath = "/medals/gold-medal.png";
        else if (rank == 2) medalPath = "/medals/silver-medal.png";
        else if (rank == 3) medalPath = "/medals/bronze-medal.png";
        else medalPath = "/medals/no-medal.png";

        BufferedImage medalImg = loadSyncScaledImage(medalPath, medalW, medalH);
        JLabel medalLabel = (medalImg != null) ? new JLabel(new ImageIcon(medalImg)) : new JLabel();
        medalLabel.setPreferredSize(new Dimension(medalW, medalH));

        mGbc.gridy = 1;
        mGbc.insets = new Insets(0, 0, 12, 0);
        medalCol.add(medalLabel, mGbc);

        JLabel playerNameLbl = new JLabel(this.gameOverPlayerName, SwingConstants.CENTER);
        playerNameLbl.setFont(pressStart14);
        playerNameLbl.setForeground(BORDER_NAVY);
        mGbc.gridy = 2;
        mGbc.insets = new Insets(0, 0, 2, 0);
        medalCol.add(playerNameLbl, mGbc);

        cardGbc.gridx = 0;
        cardGbc.weightx = 1.0;
        cardGbc.insets = new Insets(4, 10, 4, 10);
        startPnl.add(medalCol, cardGbc);

        // center vertical divider
        JPanel divider = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(CARD_DIVIDER);
                g.fillRect(0, 10, 2, Math.max(0, getHeight() - 20));
            }
        };
        divider.setOpaque(false);
        divider.setPreferredSize(new Dimension(2, 180));
        cardGbc.gridx = 1;
        cardGbc.weightx = 0.0;
        cardGbc.fill = GridBagConstraints.VERTICAL;
        cardGbc.insets = new Insets(4, 0, 4, 0);
        startPnl.add(divider, cardGbc);

        // Right column: centered SCORE and BEST aligned with MEDAL and player name
        JPanel scoreCol = new JPanel(new GridBagLayout());
        scoreCol.setOpaque(false);
        scoreCol.setPreferredSize(new Dimension(210, 200));
        GridBagConstraints sGbc = new GridBagConstraints();
        sGbc.gridx = 0;
        sGbc.anchor = GridBagConstraints.CENTER;

        JLabel scoreTitleLbl = new JLabel("SCORE", SwingConstants.CENTER);
        scoreTitleLbl.setFont(pressStart14);
        scoreTitleLbl.setForeground(sectionAccent);
        sGbc.gridy = 0;
        sGbc.insets = new Insets(2, 0, 12, 0);
        scoreCol.add(scoreTitleLbl, sGbc);

        JLabel scoreValueLbl = new JLabel(String.valueOf(score), SwingConstants.CENTER);
        scoreValueLbl.setFont(number40);
        scoreValueLbl.setForeground(BORDER_NAVY);
        sGbc.gridy = 1;
        sGbc.insets = new Insets(0, 0, 20, 0);
        scoreCol.add(scoreValueLbl, sGbc);

        JPanel bestHeaderPnl = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        bestHeaderPnl.setOpaque(false);
        if (isNewBest) {
            JLabel newBadge = new JLabel("NEW");
            newBadge.setFont(pressStart9);
            newBadge.setForeground(Color.WHITE);
            newBadge.setOpaque(true);
            newBadge.setBackground(new Color(224, 58, 46));
            newBadge.setBorder(new EmptyBorder(3, 5, 3, 5));
            bestHeaderPnl.add(newBadge);
        }
        JLabel bestTitleLbl = new JLabel("BEST");
        bestTitleLbl.setFont(pressStart14);
        bestTitleLbl.setForeground(sectionAccent);
        bestHeaderPnl.add(bestTitleLbl);

        sGbc.gridy = 2;
        sGbc.insets = new Insets(0, 0, 12, 0);
        scoreCol.add(bestHeaderPnl, sGbc);

        JLabel bestValueLbl = new JLabel(String.valueOf(bestScore), SwingConstants.CENTER);
        bestValueLbl.setFont(number40);
        bestValueLbl.setForeground(BORDER_NAVY);
        sGbc.gridy = 3;
        sGbc.insets = new Insets(0, 0, 2, 0);
        scoreCol.add(bestValueLbl, sGbc);

        cardGbc.gridx = 2;
        cardGbc.weightx = 1.0;
        cardGbc.fill = GridBagConstraints.BOTH;
        cardGbc.insets = new Insets(4, 10, 4, 10);
        startPnl.add(scoreCol, cardGbc);

        // three matching rounded gold buttons below the card: "Play Again", podium Leaderboard, and "Back to Menu"
        playButton.setText("Play Again");
        styleGoldRoundedButton(playButton, pressStart12, new Insets(14, 16, 14, 16));

        JButton leaderboardBtn = new JButton(createPodiumIcon());
        leaderboardBtn.setToolTipText("Leaderboard");
        styleGoldRoundedButton(leaderboardBtn, pressStart12, new Insets(12, 16, 12, 16));
        leaderboardBtn.addActionListener(e -> showLeaderboardPopup());

        JButton backToMenuBtn = new JButton("Back to Menu");
        styleGoldRoundedButton(backToMenuBtn, pressStart12, new Insets(14, 16, 14, 16));
        backToMenuBtn.addActionListener(e -> {
            dispose();
            if (onNewGameCallback != null) {
                onNewGameCallback.run();
            }
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnRow.setOpaque(false);
        btnRow.add(playButton);
        btnRow.add(leaderboardBtn);
        btnRow.add(backToMenuBtn);

        pnlMain.removeAll();
        pnlMain.setLayout(new GridBagLayout());
        pnlMain.setBorder(new EmptyBorder(130, 50, 35, 50));

        GridBagConstraints mainGbc = new GridBagConstraints();
        mainGbc.gridx = 0;
        mainGbc.anchor = GridBagConstraints.CENTER;

        mainGbc.gridy = 0;
        mainGbc.insets = new Insets(0, 0, 22, 0);
        pnlMain.add(startPnl, mainGbc);

        mainGbc.gridy = 1;
        mainGbc.insets = new Insets(0, 0, 0, 0);
        pnlMain.add(btnRow, mainGbc);

        pnlMain.revalidate();
        pnlMain.repaint();

        if (gameOverDialog != null) {
            gameOverDialog.dispose();
        }
        gameOverDialog = new JDialog((Frame) null, "Game Over", false);
        gameOverDialog.setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        gameOverDialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                showExitConfirmation(gameOverDialog);
            }
        });
        gameOverDialog.setContentPane(pnlMain);
        gameOverDialog.setResizable(false);
        gameOverDialog.pack();
        gameOverDialog.setLocationRelativeTo(null);
    }

    @Override
    public void setVisible(boolean visible) {
        if (gameOverMode && gameOverDialog != null) {
            gameOverDialog.setVisible(visible);
        } else {
            if (visible) {
                loadTop10();
            }
            super.setVisible(visible);
        }
    }

    @Override
    public void dispose() {
        if (gameOverDialog != null) {
            gameOverDialog.dispose();
            gameOverDialog = null;
        }
        super.dispose();
    }

    private void showLeaderboardPopup() {
        loadTop10();

        Window owner = (gameOverMode && gameOverDialog != null) ? gameOverDialog : this;
        JDialog lbDialog = new JDialog(owner, "Leaderboard", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel wrapper = new JPanel(new BorderLayout(0, 16)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        wrapper.setBorder(new EmptyBorder(24, 28, 24, 28));

        leaderboardPnl.setPreferredSize(new Dimension(520, 420));
        wrapper.add(leaderboardPnl, BorderLayout.CENTER);

        JButton backBtn = new JButton("Back");
        styleGoldRoundedButton(backBtn, StartLeaderboardDialog.pressStart16, new Insets(12, 28, 12, 28));
        backBtn.addActionListener(e -> lbDialog.dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(backBtn);
        wrapper.add(btnPanel, BorderLayout.SOUTH);

        lbDialog.setContentPane(wrapper);
        lbDialog.pack();
        lbDialog.setLocationRelativeTo(owner);
        lbDialog.setVisible(true);
    }

    public int getSelectedBirb() {
        if (birb1rb.isSelected()) return 1;
        if (birb2rb.isSelected()) return 2;
        if (birb3rb.isSelected()) return 3;
        if (birb4rb.isSelected()) return 4;
        if (birb5rb.isSelected()) return 5;
        if (birb6rb.isSelected()) return 6;
        return 1;
    }

    public boolean isStarted() {
        return started;
    }

    public void setOnPlayCallback(Runnable onPlayCallback) {
        this.onPlayCallback = onPlayCallback;
    }

    public void setOnNewGameCallback(Runnable onNewGameCallback) {
        this.onNewGameCallback = onNewGameCallback;
    }

    /**
     * Shows a confirmation dialog asking "Are you sure you want to exit?" with Exit and Cancel buttons.
     */
    public static void showExitConfirmation(Window parent) {
        showThemedDialog(parent, "Leave Game", "Are you sure you want to exit?", "Exit", () -> System.exit(0), "Cancel");
    }

    /**
     * Shows a themed alert dialog with a single "OK" button.
     */
    private static void showThemedAlert(Window parent, String title, String message) {
        showThemedDialog(parent, title, message, "OK", null, null);
    }

    private static void showThemedDialog(Window parent, String title, String message,
                                         String primaryText, Runnable onPrimary, String secondaryText) {
        JDialog dialog = new JDialog(parent, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel card = new JPanel(new BorderLayout(0, 20));
        card.setBackground(CARD_CREAM);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_NAVY, 3),
                new EmptyBorder(24, 28, 22, 28)
        ));

        JLabel msgLbl = new JLabel(message, SwingConstants.CENTER);
        msgLbl.setFont(pressStart12);
        msgLbl.setForeground(BORDER_NAVY);
        card.add(msgLbl, BorderLayout.CENTER);

        JButton primaryBtn = new JButton(primaryText);
        styleGoldRoundedButton(primaryBtn, pressStart13, new Insets(12, 22, 12, 22));
        primaryBtn.addActionListener(e -> {
            dialog.dispose();
            if (onPrimary != null) {
                onPrimary.run();
            }
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        btnRow.setOpaque(false);
        btnRow.add(primaryBtn);

        if (secondaryText != null) {
            JButton secondaryBtn = new JButton(secondaryText);
            styleGoldRoundedButton(secondaryBtn, pressStart13, new Insets(12, 20, 12, 20));
            secondaryBtn.addActionListener(e -> dialog.dispose());
            btnRow.add(secondaryBtn);
        }

        card.add(btnRow, BorderLayout.SOUTH);

        dialog.setContentPane(card);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    private Icon createPodiumIcon() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

                int barW = 26 / 3;
                int h1 = 18;                 // center (1st)
                int h2 = (int) (18 * 0.68);  // right (2nd)
                int h3 = (int) (18 * 0.45);  // left (3rd)

                g2.setColor(BORDER_NAVY);
                // 3rd place (left)
                g2.fillRect(x, y + (18 - h3), barW - 1, h3);
                // 1st place (center)
                g2.fillRect(x + barW, y, barW - 1, h1);
                // 2nd place (right)
                g2.fillRect(x + barW * 2, y + (18 - h2), barW - 1, h2);

                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 26;
            }

            @Override
            public int getIconHeight() {
                return 18;
            }
        };
    }

    // determines the player rank on the leaderboard (1=gold, 2=silver, 3=bronze, else gray)
    private int getRank(String playerName, int score) {
        List<String[]> all = readAllFromFile();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i)[0].equalsIgnoreCase(playerName.trim())) {
                try {
                    if (Integer.parseInt(all.get(i)[1]) == score) {
                        return i + 1;
                    }
                } catch (NumberFormatException ignored) {}
            }
        }
        return 0;
    }

    public static void writeScore(String playerName, int score) {
        writeScore(playerName, score, lastSelectedBirbName);
    }

    public static void writeScore(String playerName, int score, int selectedBirb) {
        writeScore(playerName, score, getBirbName(selectedBirb));
    }

    public static void writeScore(String playerName, int score, String birbName) {
        String cleanName = playerName.trim().replace(",", " ").replace(":", " ");
        String cleanBirb = (birbName != null && !birbName.trim().isEmpty())
                ? birbName.trim().replace(",", " ").replace(":", " ")
                : lastSelectedBirbName;

        List<String[]> entries = readAllFromFile();

        boolean updated = false;
        for (String[] entry : entries) {
            if (entry[0].equalsIgnoreCase(cleanName)) {
                int existingScore = Integer.parseInt(entry[1]);
                if (score >= existingScore) {
                    entry[1] = String.valueOf(score);
                }
                entry[2] = cleanBirb;
                updated = true;
                break;
            }
        }

        if (!updated) {
            entries.add(new String[]{cleanName, String.valueOf(score), cleanBirb});
        }

        // sorts scores descending
        entries.sort((a, b) -> Integer.compare(Integer.parseInt(b[1]), Integer.parseInt(a[1])));

        // limit at 100 entries
        if (entries.size() > maxEntries) {
            entries = new ArrayList<>(entries.subList(0, maxEntries));
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(leaderboardFile))) {
            bw.write("Leaderboard");
            bw.newLine();
            bw.newLine();
            for (String[] entry : entries) {
                bw.write("Player Name: " + entry[0] + ", Score: " + entry[1] + ", Birb: " + entry[2]);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing leaderboard: " + e.getMessage());
        }
    }

    // file reading supporting "Player Name: ..., Score: ..., Birb: ..." and legacy formats
    private static List<String[]> readAllFromFile() {
        List<String[]> entries = new ArrayList<>();
        File file = new File(leaderboardFile);
        if (!file.exists()) {
            return entries;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(leaderboardFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.equalsIgnoreCase("Leaderboard")) continue;

                String name = "";
                String scoreStr = "";
                String birb = BIRB_NAMES[0];

                if (line.startsWith("Player Name:") || line.startsWith("PlayerName:")) {
                    String[] parts = line.split(",");
                    for (String part : parts) {
                        String[] kv = part.split(":", 2);
                        if (kv.length < 2) continue;
                        String key = kv[0].trim();
                        String val = kv[1].trim();
                        if (key.equalsIgnoreCase("Player Name") || key.equalsIgnoreCase("PlayerName")) {
                            name = val;
                        } else if (key.equalsIgnoreCase("Score")) {
                            scoreStr = val;
                        } else if (key.equalsIgnoreCase("Birb")) {
                            birb = val;
                        }
                    }
                } else {
                    String[] parts = line.contains(",") ? line.split(",") : line.split(":");
                    if (parts.length < 2) continue;
                    name = parts[0].trim();
                    scoreStr = parts[1].trim();
                    if (parts.length >= 3 && !parts[2].trim().isEmpty()) {
                        birb = parts[2].trim();
                    }
                }

                if (name.isEmpty()) continue;

                try {
                    int parsedScore = Integer.parseInt(scoreStr);
                    entries.add(new String[]{name, String.valueOf(parsedScore), birb});
                } catch (NumberFormatException ignored) {
                    // skip header lines or malformed rows safely
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading leaderboard: " + e.getMessage());
        }

        return entries;
    }

    // reads top 10 with Rank, Birb sprite icon, Name, and Score
    public void loadTop10() {
        File file = new File(leaderboardFile);
        if (!file.exists()) {
            writeScore("alliyah", 20, "LiyahKeet");
        }
        DefaultTableModel model = (DefaultTableModel) leaderboardTbl.getModel();
        model.setRowCount(0);

        List<String[]> all = readAllFromFile();
        for (int i = 0; i < 10; i++) {
            if (i < all.size()) {
                try {
                    int score = Integer.parseInt(all.get(i)[1]);
                    ImageIcon birbIcon = getBirbIconByName(all.get(i)[2]);
                    model.addRow(new Object[]{i + 1, birbIcon, all.get(i)[0], score});
                } catch (NumberFormatException e) {
                    model.addRow(new Object[]{"", "", "", ""});
                }
            } else {
                model.addRow(new Object[]{"", "", "", ""});
            }
        }

        Container parent = leaderboardTbl.getParent();
        if (parent instanceof JViewport) {
            fitRowsToViewport((JViewport) parent);
        }
    }

    // Original birb selection sizing (40x40 sprite inside 52x60 badge)
    private void setupBirbOption(JRadioButton rb, String defaultPath, String selectedPath) {
        BufferedImage defaultSprite = loadSmoothScaledImage(defaultPath, 40, 40);
        BufferedImage selectedSprite = loadSmoothScaledImage(selectedPath, 40, 40);

        rb.setText("");
        rb.setOpaque(false);
        rb.setContentAreaFilled(false);
        rb.setFocusPainted(false);
        rb.setBorder(new EmptyBorder(2, 2, 2, 2));
        rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        rb.setIcon(createBirbBadgeIcon(defaultSprite, false));
        rb.setSelectedIcon(createBirbBadgeIcon(selectedSprite != null ? selectedSprite : defaultSprite, true));
    }

    private Icon createBirbBadgeIcon(BufferedImage sprite, boolean selected) {
        int w = 52;
        int h = 60;
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int badgeY = y + 10;
                int badgeH = 48;

                if (selected) {
                    g2.setColor(SELECT_GOLD_BG);
                    g2.fillRoundRect(x + 1, badgeY, w - 2, badgeH, 14, 14);

                    g2.setColor(BORDER_NAVY);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(x + 1, badgeY, w - 2, badgeH, 14, 14);

                    int midX = x + w / 2;
                    Polygon arrow = new Polygon(
                            new int[]{midX - 5, midX + 5, midX},
                            new int[]{y + 1, y + 1, y + 7},
                            3
                    );
                    g2.setColor(GOLD_BTN);
                    g2.fillPolygon(arrow);
                    g2.setColor(BORDER_NAVY);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawPolygon(arrow);
                } else if (c instanceof AbstractButton && ((AbstractButton) c).getModel().isRollover()) {
                    g2.setColor(new Color(36, 52, 92, 80));
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(x + 1, badgeY, w - 2, badgeH, 14, 14);
                }

                if (sprite != null) {
                    int spriteX = x + (w - sprite.getWidth()) / 2;
                    int spriteY = badgeY + (badgeH - sprite.getHeight()) / 2;
                    g2.drawImage(sprite, spriteX, spriteY, null);
                }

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

    private void fitRowsToViewport(JViewport viewport) {
        int rows = leaderboardTbl.getRowCount();
        int availableHeight = viewport.getHeight();
        if (rows > 0 && availableHeight > 0) {
            int baseHeight = Math.max(28, availableHeight / rows);
            int remainder = availableHeight - (baseHeight * rows);
            leaderboardTbl.setRowHeight(baseHeight);
            if (remainder > 0) {
                leaderboardTbl.setRowHeight(rows - 1, baseHeight + remainder);
            }
        }
    }

    private Image loadBackgroundImage() {
        URL url = getClass().getResource("/city-bg.png");
        if (url != null) {
            return new ImageIcon(url).getImage();
        }
        File fallback = new File("assets/images/sky_objects/city-bg.png");
        return fallback.exists() ? new ImageIcon(fallback.getPath()).getImage() : null;
    }

    private static Font loadCustomFont(String path, float size) {
        try {
            InputStream stream = StartLeaderboardDialog.class.getResourceAsStream(path);
            if (stream == null) {
                File fallback = new File("assets/fonts" + path);
                if (fallback.exists()) {
                    stream = new FileInputStream(fallback);
                }
            }
            if (stream == null) {
                throw new FileNotFoundException(path + " not found");
            }
            try (InputStream is = stream) {
                Font baseFont = Font.createFont(Font.TRUETYPE_FONT, is);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(baseFont);
                return baseFont.deriveFont(size);
            }
        } catch (Exception e) {
            System.err.println("Error loading font " + path + ": " + e.getMessage());
            return new Font("Monospaced", Font.BOLD, (int) size);
        }
    }

    private BufferedImage loadSyncScaledImage(String path, int w, int h) {
        return loadScaledImage(path, w, h, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    }

    private BufferedImage loadSmoothScaledImage(String path, int w, int h) {
        return loadScaledImage(path, w, h, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    }

    private BufferedImage loadScaledImage(String path, int w, int h, Object interpolationHint) {
        try {
            Image img = null;
            URL url = getClass().getResource(path);
            if (url != null) {
                img = new ImageIcon(url).getImage();
            } else {
                File fallback = new File("assets/images" + path);
                if (fallback.exists()) {
                    img = new ImageIcon(fallback.getPath()).getImage();
                }
            }
            if (img == null || img.getWidth(null) <= 0) {
                throw new FileNotFoundException(path + " not found");
            }

            BufferedImage scaled = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = scaled.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, interpolationHint);
            g2.drawImage(img, 0, 0, w, h, null);
            g2.dispose();
            return scaled;
        } catch (Exception e) {
            System.err.println("Error loading image " + path + ": " + e.getMessage());
            return null;
        }
    }

    public static void styleGoldRoundedButton(JButton btn, Font font, Insets padding) {
        btn.setFont(font);
        btn.setBackground(GOLD_BTN);
        btn.setForeground(BORDER_NAVY);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(padding));

        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                AbstractButton b = (AbstractButton) c;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = c.getWidth();
                int h = c.getHeight();
                int arc = 18;
                int yOffset = b.getModel().isPressed() ? 2 : 0;

                // subtle bottom shadow
                g2.setColor(new Color(36, 52, 92, 70));
                g2.fillRoundRect(1, 3, w - 2, h - 3, arc, arc);

                // button fill (slightly brighter on hover)
                Color fill = b.getModel().isRollover() ? new Color(252, 206, 62) : GOLD_BTN;
                g2.setColor(fill);
                g2.fillRoundRect(1, 1 + yOffset, w - 3, h - 4, arc, arc);

                // navy rounded outline
                g2.setColor(BORDER_NAVY);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawRoundRect(1, 1 + yOffset, w - 3, h - 4, arc, arc);

                g2.dispose();
                super.paint(g, c);
            }
        });
    }

    private void styleCreamCardPanel(JPanel panel, int topInset) {
        panel.setOpaque(true);
        panel.setBackground(CARD_CREAM);
        panel.setBorder(new AbstractBorder() {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int arc = 26;
                Area outerCorners = new Area(new Rectangle2D.Float(0, 0, w, h));
                outerCorners.subtract(new Area(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, arc, arc)));

                if (backgroundImage != null && pnlMain != null && pnlMain.getWidth() > 0 && pnlMain.getHeight() > 0) {
                    Point offset = SwingUtilities.convertPoint(c, 0, 0, pnlMain);
                    g2.setClip(outerCorners);
                    g2.drawImage(backgroundImage, -offset.x, -offset.y, pnlMain.getWidth(), pnlMain.getHeight(), null);
                    g2.setClip(null);
                }

                g2.setColor(BORDER_NAVY);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, arc, arc);
                g2.dispose();
            }

            @Override
            public Insets getBorderInsets(Component c) {
                return new Insets(topInset, 16, 16, 16);
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == playButton) {
            String playerName = getPlayerName();

            if (playerName.isEmpty()) {
                showThemedAlert(this, "Missing Name", "Please enter your name!");
                tfName.requestFocus();
                return;
            }

            if (playerName.length() > 12) {
                showThemedAlert(this, "Name Too Long", "Name must be 12 characters or less!");
                tfName.requestFocus();
                return;
            }

            if (!gameOverMode) {
                lastSelectedBirbName = getSelectedBirbName();
            }
            started = true;
            loadTop10();
            dispose();
            if (onPlayCallback != null) {
                onPlayCallback.run();
            }
        }
    }

    private void createUIComponents() {
        pnlMain = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                }

                if (cachedBannerImg == null) {
                    cachedBannerImg = loadSmoothScaledImage("/flappy_birb.png", 260, 106);
                    if (cachedBannerImg == null) {
                        Font font = (flappyBirdy105 != null) ? flappyBirdy105 : new Font("Monospaced", Font.BOLD, 105);
                        cachedBannerImg = createSolidFlappyBanner("FlappyBirb", font);
                    }
                }

                int startX = (getWidth() - cachedBannerImg.getWidth()) / 2;
                int bannerY = 12;

                // draw the centered top banner/logo
                g.drawImage(cachedBannerImg, startX, bannerY, null);
            }
        };
    }

    private BufferedImage createSolidFlappyBanner(String text, Font font) {
        BufferedImage dummy = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gDummy = dummy.createGraphics();
        gDummy.setFont(font);
        FontMetrics fm = gDummy.getFontMetrics();
        int pad = 20;
        int w = fm.stringWidth(text) + pad * 2;
        int h = fm.getHeight() + pad * 2;
        int baselineY = pad + fm.getAscent();
        gDummy.dispose();

        // draw the raw font outlines
        BufferedImage outlineImg = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gOut = outlineImg.createGraphics();
        gOut.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        gOut.setFont(font);
        gOut.setColor(new Color(55, 48, 56));
        gOut.drawString(text, pad, baselineY);
        gOut.dispose();

        // flood-fill from (0,0) to mark all exterior background pixels
        boolean[][] outside = new boolean[w][h];
        ArrayDeque<Point> queue = new ArrayDeque<>();
        queue.add(new Point(0, 0));
        outside[0][0] = true;

        int[] dirX = {1, -1, 0, 0};
        int[] dirY = {0, 0, 1, -1};

        while (!queue.isEmpty()) {
            Point p = queue.poll();
            for (int i = 0; i < 4; i++) {
                int nx = p.x + dirX[i];
                int ny = p.y + dirY[i];
                if (nx >= 0 && nx < w && ny >= 0 && ny < h && !outside[nx][ny]) {
                    if (((outlineImg.getRGB(nx, ny) >>> 24) & 0xFF) == 0) {
                        outside[nx][ny] = true;
                        queue.add(new Point(nx, ny));
                    }
                }
            }
        }

        // create solid white interior mask
        BufferedImage whiteInterior = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        int whiteRGB = Color.WHITE.getRGB();
        for (int px = 0; px < w; px++) {
            for (int py = 0; py < h; py++) {
                if (!outside[px][py]) {
                    whiteInterior.setRGB(px, py, whiteRGB);
                }
            }
        }

        // composite in exact layer order
        BufferedImage finalImg = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = finalImg.createGraphics();

        // layer a (Back): thin bottom-only drop-shadow
        BufferedImage darkShadow = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        int darkRGB = new Color(55, 48, 56).getRGB();
        for (int px = 0; px < w; px++) {
            for (int py = 0; py < h; py++) {
                if (!outside[px][py]) {
                    darkShadow.setRGB(px, py, darkRGB);
                }
            }
        }
        for (int dy = 1; dy <= 5; dy++) {
            g2.drawImage(darkShadow, 0, dy, null);
        }

        // layer b (Middle): solid white fill inside the letters
        g2.drawImage(whiteInterior, 0, 0, null);

        // layer c (Front): crisp dark inner dividing lines separating each letter
        g2.drawImage(outlineImg, 0, 0, null);

        g2.dispose();
        return finalImg;
    }
}