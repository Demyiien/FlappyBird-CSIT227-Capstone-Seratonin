package flapibirb.view;

import flapibirb.controller.SoundManager;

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

public class StartFrame extends JFrame implements ActionListener {

    // form contents
    private JPanel pnlMain;
    private JPanel pnlStart;
    private JPanel pnlLeaderboard;
    private JTextField tfName;
    private JRadioButton rbBirb1;
    private JRadioButton rbBirb2;
    private JRadioButton rbBirb3;
    private JRadioButton rbBirb4;
    private JRadioButton rbBirb5;
    private JRadioButton rbBirb6;
    private JButton btnPlay;
    private JButton btnCredits;
    private JLabel lblName;
    private JLabel lblBirbChoice;
    private JLabel lblLeaderboard;
    private JTable tblLeaderboard;

    // colors
    static final Color cardCream = new Color(246, 243, 235);
    static final Color cardDivider = new Color(224, 208, 172);
    static final Color borderNavy = new Color(36, 52, 92);
    private static final Color selectGoldBg = new Color(255, 238, 175);
    static final Color goldBtn = new Color(247, 195, 37);
    private static final Color tblHeaderBg = new Color(184, 196, 245);
    private static final Color rowEven = new Color(239, 236, 228);
    private static final Color rowOdd = new Color(230, 226, 216);
    static final Color sectionOrange = new Color(220, 118, 66);
    static final Color textRed = new Color(200, 50, 40);
    private static final Color textGray = new Color(110, 120, 145);

    // leaderboard colors
    private static final Color rankGoldText = new Color(204, 145, 0);
    private static final Color rankSilverText = new Color(112, 120, 132);
    private static final Color rankBronzeText = new Color(166, 94, 46);

    // fonts
    static final Font flappyBirby105 = loadCustomFont("/FlappyBirdy.ttf", 105f);
    static final Font pressStart18 = loadCustomFont("/PressStart2P-Regular.ttf", 18f);
    static final Font pressStart16 = loadCustomFont("/PressStart2P-Regular.ttf", 16f);
    static final Font pressStart13 = loadCustomFont("/PressStart2P-Regular.ttf", 13f);
    static final Font pressStart14 = loadCustomFont("/PressStart2P-Regular.ttf", 14f);
    static final Font pressStart12 = loadCustomFont("/PressStart2P-Regular.ttf", 12f);
    static final Font pressStart9 = loadCustomFont("/PressStart2P-Regular.ttf", 9f);
    static final Font number40 = loadCustomFont("/NumberFont.ttf", 40f);

    // birb information and buttons
    private final JRadioButton[] rbBirbButtons = {
            rbBirb1,
            rbBirb2,
            rbBirb3,
            rbBirb4,
            rbBirb5,
            rbBirb6
    };
    private static final String[][] birbInformation = {
            {"Birbie", "/birds/preview/birbie.png", "/birds/preview/birbie.png", "Normal", "Normal"},
            {"Liyahkeet", "/birds/preview/liyahkeet.png", "/birds/preview/liyahkeet.png", "Fast", "Low"},
            {"TJ Parrot", "/birds/preview/tjparrot.png", "/birds/preview/tjparrot.png", "Slow", "High"},
            {"Sparrhow", "/birds/preview/sparrhow.png", "/birds/preview/sparrhow.png", "Very Fast", "Normal"},
            {"Damiwren", "/birds/preview/damiwren.png", "/birds/preview/damiwren.png", "Normal", "Very Low"},
            {"Zhitella", "/birds/preview/zhitella.png", "/birds/preview/zhitella.png", "Fast", "High"}
    };
    private static final String[][] specialBirbs = {
            {"Jay Seratowl", "/birds/seratowl.png"},
            {"Justin Biebirb", "/birds/justin.png"}
    };
    private static final String[] jayKeywords = {"jay", "vince", "serato"};
    private static final String[] justinKeywords = {"justin", "bieber", "hummingbird", "songbird", "show you off"};

    // pnlMain bg & banner fields
    private final Image backgroundImage = loadBackgroundImage();
    private BufferedImage cachedBannerImg;

    // ButtonGroup so only one can be picked at a time
    private boolean started = false;
    private Runnable onPlayCallback;

    // for file handling
    private static final String leaderboardFile = "leaderboard.txt";
    private static final int maxEntries = 100;

    private static String lastSelectedBirbName = birbInformation[0][0];
    private int selectedBirbSprite = 0;
    private static final Map<String, ImageIcon> birbTableIcons = new HashMap<>();

    
    // pre-cache 24x24 birb icons for the leaderboard table
    static {
        for (int i = 0; i < birbInformation.length; i++) {
            BufferedImage img = loadSmoothScaledImage(birbInformation[i][1], 24, 24);
            if (img != null) {
                ImageIcon icon = new ImageIcon(img);
                birbTableIcons.put(birbInformation[i][0].toLowerCase(), icon);
                birbTableIcons.put(String.valueOf(i + 1), icon);
            }
        }
        // pre-cache 24x24 icons for the 2 secret birbs (Jay SeratOwl and Justin Biebirb)
        for (int i = 0; i < specialBirbs.length; i++) {
            BufferedImage img = loadSmoothScaledImage(specialBirbs[i][1], 24, 24);
            if (img != null) {
                ImageIcon icon = new ImageIcon(img);
                birbTableIcons.put(specialBirbs[i][0].toLowerCase(), icon);
                birbTableIcons.put(String.valueOf(birbInformation.length + i + 1), icon);
            }
        }
    }

    public StartFrame() {
        // pre-render the Flappy Birb logo image for the start screen
        cachedBannerImg = loadSyncScaledImage("/flappy-birb.png", 255, 135);

        // attach action listeners so picking any birb updates Species, Speed, and Gravity labels
        for (int i = 0; i < rbBirbButtons.length; i++) {
            setupBirbOption(rbBirbButtons[i], birbInformation[i][1], birbInformation[i][2]);
        }

        // pre-render the Flappy Birb logo image for the start screen
        cachedBannerImg = loadSmoothScaledImage("/flappy-birb.png", 255, 135);

        // default selection so a birb is always chosen
        rbBirb1.setSelected(true);

        // add top padding so the big FLAPPY BIRB logo sits cleanly above both panels
        pnlMain.setBorder(new EmptyBorder(155, 40, 30, 40));

        // arrange pnlStart and pnlLeaderboard side-by-side with balanced proportions
        pnlStart.setPreferredSize(new Dimension(430, 460));
        pnlLeaderboard.setPreferredSize(new Dimension(490, 460));
        styleCreamCardPanel(pnlStart, 16);
        styleCreamCardPanel(pnlLeaderboard, 10);

        // rebuild pnlMain with a 2-column GridBagLayout (Start card left, Leaderboard card right)
        pnlMain.removeAll();
        pnlMain.setLayout(new GridBagLayout());
        GridBagConstraints gbcMainLayout = new GridBagConstraints();
        gbcMainLayout.gridy = 0;
        gbcMainLayout.fill = GridBagConstraints.BOTH;
        gbcMainLayout.weighty = 1.0;

        gbcMainLayout.gridx = 0;
        gbcMainLayout.weightx = 0.45;
        gbcMainLayout.insets = new Insets(0, 0, 0, 22);
        pnlMain.add(pnlStart, gbcMainLayout);

        gbcMainLayout.gridx = 1;
        gbcMainLayout.weightx = 0.55;
        gbcMainLayout.insets = new Insets(0, 0, 0, 0);
        pnlMain.add(pnlLeaderboard, gbcMainLayout);

        // style labels and text field with PressStart2P
        lblName.setText("Enter name:");
        lblName.setFont(pressStart16);
        lblName.setForeground(borderNavy);

        lblBirbChoice.setText("Choose your Birb:");
        lblBirbChoice.setFont(pressStart16);
        lblBirbChoice.setForeground(borderNavy);

        lblLeaderboard.setText("Leaderboard");
        lblLeaderboard.setFont(pressStart18);
        lblLeaderboard.setForeground(borderNavy);
        lblLeaderboard.setBorder(new EmptyBorder(0, 0, 12, 0));

        tfName.setFont(pressStart13);
        tfName.setForeground(borderNavy);
        tfName.setBorder(BorderFactory.createEmptyBorder());
        tfName.setOpaque(false);

        // right-aligned live character counter ("0/12") placed inside the name input box
        JLabel lblCharCount = new JLabel("0/12", SwingConstants.RIGHT);
        lblCharCount.setFont(pressStart12);
        lblCharCount.setForeground(new Color(110, 120, 145));
        lblCharCount.setBorder(new EmptyBorder(0, 8, 0, 0));

        // white rounded-border wrapper combining tfName and the character counter
        JPanel pnlNameInput = new JPanel(new BorderLayout());
        pnlNameInput.setBackground(Color.WHITE);
        pnlNameInput.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderNavy, 2, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        pnlNameInput.add(tfName, BorderLayout.CENTER);
        pnlNameInput.add(lblCharCount, BorderLayout.EAST);

        // live input validator: strips invalid characters, caps length at 12, and updates the counter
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
                // dynamically stretch rows to fill the scroll viewport height on layout and resize
        SwingUtilities.invokeLater(() -> {
                    tfName.setText(finalText);
                    int len = finalText.length();
                    lblCharCount.setText(len + "/12");
                    lblCharCount.setForeground(len >= 12 ? textRed : textGray);
                    updatingName[0] = false;
                    if (hasInvalidChar && !showingInvalidAlert[0]) {
                        showingInvalidAlert[0] = true;
                        showThemedAlert(StartFrame.this, "Invalid Character",
                                "Only letters, numbers, spaces, -, _, and ' are allowed!");
                        showingInvalidAlert[0] = false;
                        tfName.requestFocus();
                    }
                });
            } else {
                int len = raw.length();
                lblCharCount.setText(len + "/12");
                lblCharCount.setForeground(len == 12 ? textRed : textGray);
            }
        };
        // attach DocumentListener to run validation on every insert, delete, or change
        tfName.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { handleNameChange.run(); }
            @Override public void removeUpdate(DocumentEvent e) { handleNameChange.run(); }
            @Override public void changedUpdate(DocumentEvent e) { handleNameChange.run(); }
        });

        // style Play button and bind birb selection listeners to update stats
        btnPlay.setText("Start");
        styleGoldRoundedButton(btnPlay, pressStart16, new Insets(14, 136, 14, 136));

        btnCredits.setText("Credits");
        styleGoldRoundedButton(btnCredits, pressStart16, new Insets(14, 120, 14, 120));

        JLabel lblSpeciesVal = new JLabel(birbInformation[0][0], SwingConstants.RIGHT);
        JLabel lblSpeedVal = new JLabel(birbInformation[0][3].toUpperCase(), SwingConstants.RIGHT);
        JLabel lblGravityVal = new JLabel(birbInformation[0][4].toUpperCase(), SwingConstants.RIGHT);

        // Attach action listeners so picking any birb updates Species, Speed, and Gravity labels
        for (int i = 0; i < rbBirbButtons.length; i++) {
            final int idx = i;
            rbBirbButtons[i].addActionListener(e -> {
                lblSpeciesVal.setText(birbInformation[idx][0]);
                lblSpeedVal.setText(birbInformation[idx][3].toUpperCase());
                lblGravityVal.setText(birbInformation[idx][4].toUpperCase());
                lastSelectedBirbName = birbInformation[idx][0];
            });
        }

        // build characteristics panel (Species, Speed, Gravity)
        JPanel pnlStats = new JPanel(new GridBagLayout());
        pnlStats.setOpaque(false);
        String[] statNames = {"Species", "Speed", "Gravity"};
        JLabel[] lblStatValues = {lblSpeciesVal, lblSpeedVal, lblGravityVal};
        GridBagConstraints gbcStats = new GridBagConstraints();
        gbcStats.insets = new Insets(7, 0, 7, 0);
        // populate the 3-row (Species, Speed, Gravity) key-value grid
        for (int r = 0; r < statNames.length; r++) {
            JLabel lblKey = new JLabel(statNames[r], SwingConstants.LEFT);
            lblKey.setFont(pressStart12);
            lblKey.setForeground(borderNavy);
            gbcStats.gridx = 0;
            gbcStats.gridy = r;
            gbcStats.weightx = 0.0;
            gbcStats.anchor = GridBagConstraints.WEST;
            gbcStats.fill = GridBagConstraints.NONE;
            pnlStats.add(lblKey, gbcStats);

            lblStatValues[r].setFont(pressStart12);
            lblStatValues[r].setForeground(borderNavy);
            gbcStats.gridx = 1;
            gbcStats.weightx = 1.0;
            gbcStats.anchor = GridBagConstraints.EAST;
            gbcStats.fill = GridBagConstraints.HORIZONTAL;
            pnlStats.add(lblStatValues[r], gbcStats);
        }

        // arrange pnlStart with birb row + characteristics + Start button (GridLayout keeps all 6 on one row)
        JPanel pnlBirbRow = new JPanel(new GridLayout(1, 6, 4, 0));
        pnlBirbRow.setOpaque(false);
        for (JRadioButton rb : rbBirbButtons) {
            pnlBirbRow.add(rb);
        }

        pnlStart.removeAll();
        pnlStart.setLayout(new GridBagLayout());
        GridBagConstraints gbcStart = new GridBagConstraints();
        gbcStart.gridx = 0;
        gbcStart.weightx = 1.0;

        // top: enter name + text field
        gbcStart.gridy = 0;
        gbcStart.weighty = 0.0;
        gbcStart.fill = GridBagConstraints.NONE;
        gbcStart.anchor = GridBagConstraints.CENTER;
        gbcStart.insets = new Insets(22, 0, 12, 0);
        pnlStart.add(lblName, gbcStart);

        gbcStart.gridy = 1;
        gbcStart.fill = GridBagConstraints.HORIZONTAL;
        gbcStart.insets = new Insets(0, 16, 0, 16);
        pnlStart.add(pnlNameInput, gbcStart);

        // flexible space between name input and birb chooser
        gbcStart.gridy = 2;
        gbcStart.weighty = 1.0;
        gbcStart.fill = GridBagConstraints.VERTICAL;
        gbcStart.insets = new Insets(0, 0, 0, 0);
        pnlStart.add(Box.createVerticalGlue(), gbcStart);

        // middle: choose your birb + 6 birb icons
        gbcStart.gridy = 3;
        gbcStart.weighty = 0.0;
        gbcStart.fill = GridBagConstraints.NONE;
        gbcStart.insets = new Insets(0, 0, 12, 0);
        pnlStart.add(lblBirbChoice, gbcStart);

        gbcStart.gridy = 4;
        gbcStart.insets = new Insets(0, 8, 0, 8);
        pnlStart.add(pnlBirbRow, gbcStart);

        // flexible space between rbBirbButtons and specifications
        gbcStart.gridy = 5;
        gbcStart.weighty = 0.6;
        gbcStart.fill = GridBagConstraints.VERTICAL;
        gbcStart.insets = new Insets(0, 0, 0, 0);
        pnlStart.add(Box.createVerticalGlue(), gbcStart);

        // specifications (Species, Speed, Gravity)
        gbcStart.gridy = 6;
        gbcStart.weighty = 0.0;
        gbcStart.fill = GridBagConstraints.HORIZONTAL;
        gbcStart.insets = new Insets(0, 22, 0, 22);
        pnlStart.add(pnlStats, gbcStart);

        // flexible space pushing Start button lower
        gbcStart.gridy = 7;
        gbcStart.weighty = 1.0;
        gbcStart.fill = GridBagConstraints.VERTICAL;
        gbcStart.insets = new Insets(0, 0, 0, 0);
        pnlStart.add(Box.createVerticalGlue(), gbcStart);

        // bottom: Start button
        gbcStart.gridy = 8;
        gbcStart.weighty = 0.0;
        gbcStart.fill = GridBagConstraints.NONE;
        gbcStart.insets = new Insets(0, 0, 12, 0);
        pnlStart.add(btnPlay, gbcStart);

        gbcStart.gridy = 9;
        gbcStart.weighty = 0.0;
        gbcStart.fill = GridBagConstraints.NONE;
        gbcStart.insets = new Insets(0, 0, 12, 0);
        pnlStart.add(btnCredits, gbcStart);

        // leaderboard table setup (Rank, Birb, Name, Score — non-selectable and non-focusable)
        configureLeaderboardTable(tblLeaderboard);
        loadTop10();

        // assign component names for UI testing and wire button/keyboard actions
        tfName.setName("tfName");
        rbBirb1.setName("rbBirb1");
        rbBirb2.setName("rbBirb2");
        rbBirb3.setName("rbBirb3");
        rbBirb4.setName("rbBirb4");
        rbBirb5.setName("rbBirb5");
        rbBirb6.setName("rbBirb6");
        btnPlay.setName("btnPlay");
        btnCredits.setName("btnCredits");
        lblName.setName("lblName");
        lblBirbChoice.setName("lblBirbChoice");
        lblLeaderboard.setName("lblLeaderboard");
        tblLeaderboard.setName("tblLeaderboard");

        btnPlay.addActionListener(this);
        tfName.addActionListener(e -> btnPlay.doClick());

        btnCredits.addActionListener(this);

        // keyboard navigation: left/right arrows cycle birbs, enter starts the game
        InputMap im = pnlMain.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = pnlMain.getActionMap();
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "prevBirb");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "nextBirb");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "startGame");

        am.put("prevBirb", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int nextIdx = (getSelectedBirb() - 2 + rbBirbButtons.length) % rbBirbButtons.length;
                rbBirbButtons[nextIdx].doClick();
                rbBirbButtons[nextIdx].requestFocusInWindow();
            }
        });
        am.put("nextBirb", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int nextIdx = getSelectedBirb() % rbBirbButtons.length;
                rbBirbButtons[nextIdx].doClick();
                rbBirbButtons[nextIdx].requestFocusInWindow();
            }
        });
        am.put("startGame", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                btnPlay.doClick();
            }
        });

        // configure frame directly inside the constructor so callers (e.g., Game) get a ready window
        setContentPane(pnlMain);
        setTitle("Flappy Birb");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                showExitConfirmation(StartFrame.this);
            }
        });
        pack();
        setLocationRelativeTo(null);
    }

    // returns the display name for a birb index (1..6 normal, 7..8 special)
    public static String getBirbName(int birbIdx, int specialIdx) {
        if (specialIdx != 0) {
            return specialBirbs[specialIdx - 1][0];
        }
        if (birbIdx >= 1 && birbIdx <= birbInformation.length) {
            return birbInformation[birbIdx - 1][0];
        }
        return birbInformation[0][0];
    }

    public String getSelectedBirbName() {
        return getBirbName(getSelectedBirb(), getSelectedBirbSprite());
    }

    // looks up the cached 24x24 birb icon by species name (falls back to default birb)
    private static ImageIcon getBirbIconByName(String birbName) {
        if (birbName != null) {
            String key = birbName.trim().toLowerCase();
            ImageIcon icon = birbTableIcons.get(key);
            if (icon != null) {
                return icon;
            }
        }
        return birbTableIcons.get(birbInformation[0][0].toLowerCase());
    }

    public String getPlayerName() {
        return tfName.getText().trim();
    }

    public void setPlayerName(String name) {
        tfName.setText(name != null ? name.trim() : "");
    }

    // scans leaderboard entries to find the highest overall recorded score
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

    public int getSelectedBirb() {
        if (rbBirb1.isSelected()) return 1;
        if (rbBirb2.isSelected()) return 2;
        if (rbBirb3.isSelected()) return 3;
        if (rbBirb4.isSelected()) return 4;
        if (rbBirb5.isSelected()) return 5;
        if (rbBirb6.isSelected()) return 6;
        return 1;
    }

    public int getSelectedBirbSprite() { return selectedBirbSprite; }

    public boolean isStarted() {
        return started;
    }

    public void setOnPlayCallback(Runnable onPlayCallback) {
        this.onPlayCallback = onPlayCallback;
    }

    @Override
    public void setVisible(boolean visible) {
        if (visible) {
            loadTop10();
        }
        super.setVisible(visible);
    }

    // shows a confirmation dialog asking "Are you sure you want to exit?" with Exit and Cancel buttons.
    public static void showExitConfirmation(Window parent) {
        showThemedDialog(
                parent,
                "Leave Game",
                "Are you sure you want to exit?",
                "Exit",
                () -> System.exit(0),
                "Cancel",
                true);
    }

    // shows a themed alert dialog with a single centered "OK" button.
    private static void showThemedAlert(Window parent, String title, String message) {
        showThemedDialog(parent, title, message, "OK", null, null, false);
    }

    // shared modal dialog builder for themed alerts and confirmation prompts
    static void showThemedDialog(Window parent, String title, String message,
                                 String primaryText, Runnable onPrimary, String secondaryText) {
        showThemedDialog(parent, title, message, primaryText, onPrimary, secondaryText, false);
    }

    private static void showThemedDialog(Window parent, String title, String message,
                                         String primaryText, Runnable onPrimary, String secondaryText,
                                         boolean borderless) {
        JDialog dialog = new JDialog(parent, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(borderless);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel card = new JPanel(new BorderLayout(0, 20));
        card.setBackground(cardCream);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderNavy, 3),
                new EmptyBorder(24, 28, 22, 28)
        ));

        // center message label inside the themed dialog card
        JLabel lblMsg = new JLabel(message, SwingConstants.CENTER);
        lblMsg.setFont(pressStart12);
        lblMsg.setForeground(borderNavy);
        card.add(lblMsg, BorderLayout.CENTER);

        // primary action button (e.g., "OK" or "Exit")
        JButton btnPrimary = new JButton(primaryText);
        styleGoldRoundedButton(btnPrimary, pressStart13, new Insets(12, 22, 12, 22));
        btnPrimary.addActionListener(e -> {
            dialog.dispose();
            if (onPrimary != null) {
                onPrimary.run();
            }
        });

        // bottom button row holding primary (and optional secondary) buttons
        JPanel pnlBtnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        pnlBtnRow.setOpaque(false);
        pnlBtnRow.add(btnPrimary);

        // add optional Cancel/secondary button when provided
        if (secondaryText != null) {
            JButton btnSecondary = new JButton(secondaryText);
            styleGoldRoundedButton(btnSecondary, pressStart13, new Insets(12, 20, 12, 20));
            btnSecondary.addActionListener(e -> dialog.dispose());
            pnlBtnRow.add(btnSecondary);
        }

        card.add(pnlBtnRow, BorderLayout.SOUTH);

        // finalize, size, center, and show the modal dialog
        dialog.setContentPane(card);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    // determines the player rank on the leaderboard (1=gold, 2=silver, 3=bronze, else gray)
    static int getRank(String playerName, int score) {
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

    // writes or updates a player's best score and birb in leaderboard.txt
    public static void writeScore(String playerName, int score) {
        writeScore(playerName, score, lastSelectedBirbName);
    }

    public static void writeScore(String playerName, int score, int selectedBirb, int selectedBirbSprite) {
        writeScore(playerName, score, getBirbName(selectedBirb, selectedBirbSprite));
    }

    public static void writeScore(String playerName, int score, String birbName) {
        String cleanName = playerName.trim().replace(",", " ").replace(":", " ");
        String cleanBirb = (birbName != null && !birbName.trim().isEmpty())
                ? birbName.trim().replace(",", " ").replace(":", " ")
                : lastSelectedBirbName;

        List<String[]> entries = readAllFromFile();

        // update existing player's entry if found, otherwise append a new row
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

        // Write the sorted leaderboard back to leaderboard.txt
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
                String birb = birbInformation[0][0];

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
        populateLeaderboardTable(tblLeaderboard);
    }

    // applies columns, custom rank-colored renderer, and auto-stretched rows to a leaderboard JTable
    static void configureLeaderboardTable(JTable table) {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Rank", "Birb", "Name", "Score"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setModel(model);
        table.setFont(pressStart12);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setForeground(borderNavy);
        table.setBackground(rowOdd);
        table.setFillsViewportHeight(true);
        table.setRowSelectionAllowed(false);
        table.setColumnSelectionAllowed(false);
        table.setCellSelectionEnabled(false);
        table.setFocusable(false);

        JTableHeader header = table.getTableHeader();
        header.setBackground(tblHeaderBg);
        header.setForeground(borderNavy);
        header.setFont(pressStart12);
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);

        // custom cell renderer: applies rank colors (gold/silver/bronze) and centers text or birb icons
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, false, false, row, column);
                lbl.setFont(pressStart12);
                lbl.setBorder(null);

                Object rankVal = tbl.getValueAt(row, 0);
                if (rankVal instanceof Integer) {
                    int rank = (Integer) rankVal;
                    if (rank == 1) {
                        lbl.setForeground(rankGoldText);
                    } else if (rank == 2) {
                        lbl.setForeground(rankSilverText);
                    } else if (rank == 3) {
                        lbl.setForeground(rankBronzeText);
                    } else {
                        lbl.setForeground(borderNavy);
                    }
                } else {
                    lbl.setForeground(borderNavy);
                }

                if (value instanceof ImageIcon) {
                    lbl.setIcon((ImageIcon) value);
                    lbl.setText("");
                } else {
                    lbl.setIcon(null);
                    lbl.setText(value != null ? value.toString() : "");
                }

                lbl.setBackground(row % 2 == 0 ? rowEven : rowOdd);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                return lbl;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(68);
        table.getColumnModel().getColumn(2).setPreferredWidth(185);
        table.getColumnModel().getColumn(3).setPreferredWidth(95);

        // dynamically stretch rows to fill the scroll viewport height on layout and resize
        SwingUtilities.invokeLater(() -> {
            Container parent = table.getParent();
            if (parent instanceof JViewport) {
                fitRowsToViewport(table, (JViewport) parent);
                parent.addComponentListener(new ComponentAdapter() {
                    @Override
                    public void componentResized(ComponentEvent e) {
                        fitRowsToViewport(table, (JViewport) parent);
                    }
                });
            }
        });
    }

    // loads the top 10 leaderboard entries from disk into the table model
    static void populateLeaderboardTable(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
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

        Container parent = table.getParent();
        if (parent instanceof JViewport) {
            fitRowsToViewport(table, (JViewport) parent);
        }
    }

    // original birb selection sizing (40x40 sprite inside 52x60 badge)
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
        rb.addActionListener(e -> SoundManager.play("select"));
    }

    // creates the rounded gold-highlighted badge icon (with top pointer arrow when selected)
    private Icon createBirbBadgeIcon(BufferedImage sprite, boolean selected) {
        int w = 52;
        int h = 60;
        // draw the golden selection box and top arrow when selected, or hover outline on rollover
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int badgeY = y + 10;
                int badgeH = 48;

                if (selected) {
                    g2.setColor(selectGoldBg);
                    g2.fillRoundRect(x + 1, badgeY, w - 2, badgeH, 14, 14);

                    g2.setColor(borderNavy);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(x + 1, badgeY, w - 2, badgeH, 14, 14);

                    int midX = x + w / 2;
                    Polygon arrow = new Polygon(
                            new int[]{midX - 5, midX + 5, midX},
                            new int[]{y + 1, y + 1, y + 7},
                            3
                    );
                    g2.setColor(goldBtn);
                    g2.fillPolygon(arrow);
                    g2.setColor(borderNavy);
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

    // stretches the 10 leaderboard rows evenly to fill the scroll viewport height
    private static void fitRowsToViewport(JTable table, JViewport viewport) {
        int rows = table.getRowCount();
        int availableHeight = viewport.getHeight();
        if (rows > 0 && availableHeight > 0) {
            int baseHeight = Math.max(28, availableHeight / rows);
            int remainder = availableHeight - (baseHeight * rows);
            table.setRowHeight(baseHeight);
            if (remainder > 0) {
                table.setRowHeight(rows - 1, baseHeight + remainder);
            }
        }
    }

    // loads city-bg.png from classpath with filesystem fallback
    static Image loadBackgroundImage() {
        URL url = StartFrame.class.getResource("/city-bg.png");
        if (url != null) {
            return new ImageIcon(url).getImage();
        }
        File fallback = new File("assets/images/sky_objects/city-bg.png");
        return fallback.exists() ? new ImageIcon(fallback.getPath()).getImage() : null;
    }

    // loads and registers a TrueType font from classpath or assets/fonts/
    private static Font loadCustomFont(String path, float size) {
        try {
            InputStream stream = StartFrame.class.getResourceAsStream(path);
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

    // scales an image from classpath or assets/images/ using the given interpolation hint
    static BufferedImage loadSyncScaledImage(String path, int w, int h) {
        return loadScaledImage(path, w, h, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    }

    static BufferedImage loadSmoothScaledImage(String path, int w, int h) {
        return loadScaledImage(path, w, h, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    }

    private static BufferedImage loadScaledImage(String path, int w, int h, Object interpolationHint) {
        try {
            Image img = null;
            URL url = StartFrame.class.getResource(path);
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

    // styles a JButton as a rounded gold pill button with navy border and hover/press states
    public static void styleGoldRoundedButton(JButton btn, Font font, Insets padding) {
        btn.setFont(font);
        btn.setBackground(goldBtn);
        btn.setForeground(borderNavy);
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
                Color fill = b.getModel().isRollover() ? new Color(252, 206, 62) : goldBtn;
                g2.setColor(fill);
                g2.fillRoundRect(1, 1 + yOffset, w - 3, h - 4, arc, arc);

                // navy rounded outline
                g2.setColor(borderNavy);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawRoundRect(1, 1 + yOffset, w - 3, h - 4, arc, arc);

                g2.dispose();
                super.paint(g, c);
            }
        });
    }

    // styles a JPanel as a rounded cream card with navy border and seamless background clipping
    private void styleCreamCardPanel(JPanel panel, int topInset) {
        styleCreamCardPanel(panel, topInset, backgroundImage, pnlMain);
    }

    static void styleCreamCardPanel(JPanel panel, int topInset, Image bgImage, JPanel rootPanel) {
        panel.setOpaque(true);
        panel.setBackground(cardCream);
        panel.setBorder(new AbstractBorder() {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int arc = 26;
                Area outerCorners = new Area(new Rectangle2D.Float(0, 0, w, h));
                outerCorners.subtract(new Area(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, arc, arc)));

                if (bgImage != null && rootPanel != null && rootPanel.getWidth() > 0 && rootPanel.getHeight() > 0) {
                    Point offset = SwingUtilities.convertPoint(c, 0, 0, rootPanel);
                    g2.setClip(outerCorners);
                    g2.drawImage(bgImage, -offset.x, -offset.y, rootPanel.getWidth(), rootPanel.getHeight(), null);
                    g2.setClip(null);
                }

                g2.setColor(borderNavy);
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

    // handles Start button click: validates name, checks for secret birbs, and launches the game
    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == btnPlay) {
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

            selectedBirbSprite = resolveSpecialBirb(playerName);
            if (selectedBirbSprite == 1) {
                showSpecialBirbDialog(this, specialBirbs[0][0], specialBirbs[0][1]);

            } else if (selectedBirbSprite == 2) {
                SoundManager.play("beibirb-select");
                showSpecialBirbDialog(this, specialBirbs[1][0], specialBirbs[1][1]);
            }
            lastSelectedBirbName = getSelectedBirbName();
            started = true;
            loadTop10();
            dispose();
            if (onPlayCallback != null) {
                onPlayCallback.run();
            }
        }
        else if (source == btnCredits) {
            CreditsDialog dialog = new CreditsDialog();
            dialog.setOnBackToMenuCallback(() -> dialog.setVisible(false));
            dialog.setVisible(true);
        }
    }

    // checks if the player's name unlocks Jay SeratOwl (1) or Justin Biebirb (2), preferring whichever appears first
    private int resolveSpecialBirb(String playerName) {
        if (playerName == null) return 0;
        String lower = playerName.toLowerCase();
        int jayIdx = earliestKeywordIndex(lower, jayKeywords);
        int justinIdx = earliestKeywordIndex(lower, justinKeywords);

        if (jayIdx >= 0 && justinIdx >= 0) {
            return (jayIdx <= justinIdx) ? 1 : 2;
        }
        if (jayIdx >= 0) return 1;
        if (justinIdx >= 0) return 2;
        return 0;
    }

    private int earliestKeywordIndex(String text, String[] keywords) {
        int earliest = -1;
        for (String kw : keywords) {
            int idx = text.indexOf(kw);
            if (idx >= 0 && (earliest < 0 || idx < earliest)) {
                earliest = idx;
            }
        }
        return earliest;
    }

    // shows the themed unlock popup displaying "Special Birb Unlocked!", the birb's sprite, and its name
    private void showSpecialBirbDialog(Window parent, String birbName, String spritePath) {
        JDialog dialog = new JDialog(parent, "", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setUndecorated(true);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(cardCream);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderNavy, 3),
                new EmptyBorder(24, 34, 22, 34)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel lblTitle = new JLabel("Special Birb Unlocked!", SwingConstants.CENTER);
        lblTitle.setFont(pressStart14);
        lblTitle.setForeground(sectionOrange);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(lblTitle, gbc);

        BufferedImage sprite = loadSmoothScaledImage(spritePath, 72, 72);
        JLabel lblImg = (sprite != null) ? new JLabel(new ImageIcon(sprite)) : new JLabel();
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(lblImg, gbc);

        JLabel lblBirbName = new JLabel(birbName, SwingConstants.CENTER);
        lblBirbName.setFont(pressStart14);
        lblBirbName.setForeground(borderNavy);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 20, 0);
        card.add(lblBirbName, gbc);

        JButton btnOk = new JButton("Cool!");
        styleGoldRoundedButton(btnOk, pressStart13, new Insets(12, 28, 12, 28));
        btnOk.addActionListener(e -> dialog.dispose());
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(btnOk, gbc);

        dialog.setContentPane(card);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    // custom-painted root panel (called by IntelliJ GUI Designer) drawing the backdrop and top logo
    private void createUIComponents() {
        // Center the top logo/banner above the two cards
        pnlMain = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                }

                if (cachedBannerImg == null) {
                    cachedBannerImg = loadSmoothScaledImage("/flappy-birb.png", 255, 135);
                    if (cachedBannerImg == null) {
                        Font font = (flappyBirby105 != null) ? flappyBirby105 : new Font("Monospaced", Font.BOLD, 105);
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

    // pre-renders a pixel-art banner with drop shadow, solid white fill, and dark outline
    static BufferedImage createSolidFlappyBanner(String text, Font font) {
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
