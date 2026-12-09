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

public class StartFrame extends JFrame implements ActionListener {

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
    static final Color CARD_CREAM = new Color(246, 243, 235);
    static final Color CARD_DIVIDER = new Color(224, 208, 172);
    static final Color BORDER_NAVY = new Color(36, 52, 92);
    private static final Color SELECT_GOLD_BG = new Color(255, 238, 175);
    static final Color GOLD_BTN = new Color(247, 195, 37);
    private static final Color TBL_HEADER_BG = new Color(184, 196, 245);
    private static final Color ROW_EVEN = new Color(239, 236, 228);
    private static final Color ROW_ODD = new Color(230, 226, 216);
    static final Color SECTION_ORANGE = new Color(220, 118, 66);
    static final Color TEXT_RED = new Color(200, 50, 40);
    private static final Color TEXT_GRAY = new Color(110, 120, 145);

    // leaderboard colors
    private static final Color RANK_GOLD_TEXT = new Color(204, 145, 0);
    private static final Color RANK_SILVER_TEXT = new Color(112, 120, 132);
    private static final Color RANK_BRONZE_TEXT = new Color(166, 94, 46);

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
    private final JRadioButton[] BIRB_BUTTONS = {
            birb1rb,
            birb2rb,
            birb3rb,
            birb4rb,
            birb5rb,
            birb6rb
    };
    private static final String[][] BIRB_INFORMATION = {
            {"Birbie", "/birds/preview/birbie.png", "/birds/preview/birbie.png", "Normal", "Normal"},
            {"Liyahkeet", "/birds/preview/liyahkeet.png", "/birds/preview/liyahkeet.png", "Fast", "Low"},
            {"TJ Parrot", "/birds/preview/tjparrot.png", "/birds/preview/tjparrot.png", "Slow", "High"},
            {"Sparrhow", "/birds/preview/sparrhow.png", "/birds/preview/sparrhow.png", "Very Fast", "Normal"},
            {"Damiwren", "/birds/preview/damiwren.png", "/birds/preview/damiwren.png", "Normal", "Very Low"},
            {"Zhitella", "/birds/preview/zhitella.png", "/birds/preview/zhitella.png", "Fast", "High"}
    };
    private static final String[][] SPECIAL_BIRBS = {
            {"Jay Seratowl", "/birds/preview/seratowl.png"},
            {"Justin Biebirb", "/birds/preview/justin.png"}
    };
    private static final String[] JAY_KEYWORDS = {"jay", "vince", "serato"};
    private static final String[] JUSTIN_KEYWORDS = {"justin", "bieber", "hummingbird", "songbird", "show you off"};

    // pnlMain bg & banner fields
    private final Image backgroundImage = loadBackgroundImage();
    private BufferedImage cachedBannerImg;

    // ButtonGroup so only one can be picked at a time
    private boolean started = false;
    private Runnable onPlayCallback;

    // for file handling
    private static final String leaderboardFile = "leaderboard.txt";
    private static final int maxEntries = 100;

    private static String lastSelectedBirbName = BIRB_INFORMATION[0][0];
    private int activeSpecialBirb = 0;
    private static final Map<String, ImageIcon> birbTableIcons = new HashMap<>();

    static {
        for (int i = 0; i < BIRB_INFORMATION.length; i++) {
            BufferedImage img = loadSmoothScaledImage(BIRB_INFORMATION[i][1], 24, 24);
            if (img != null) {
                ImageIcon icon = new ImageIcon(img);
                birbTableIcons.put(BIRB_INFORMATION[i][0].toLowerCase(), icon);
                birbTableIcons.put(String.valueOf(i + 1), icon);
            }
        }
        for (int i = 0; i < SPECIAL_BIRBS.length; i++) {
            BufferedImage img = loadSmoothScaledImage(SPECIAL_BIRBS[i][1], 24, 24);
            if (img != null) {
                ImageIcon icon = new ImageIcon(img);
                birbTableIcons.put(SPECIAL_BIRBS[i][0].toLowerCase(), icon);
                birbTableIcons.put(String.valueOf(BIRB_INFORMATION.length + i + 1), icon);
            }
        }
    }

    public StartFrame() {
        // pre-render the Flappy Birb logo image for the start screen
        cachedBannerImg = loadSyncScaledImage("/flappy-birb.png", 255, 135);

        for (int i = 0; i < BIRB_BUTTONS.length; i++) {
            setupBirbOption(BIRB_BUTTONS[i], BIRB_INFORMATION[i][1], BIRB_INFORMATION[i][2]);
        }

        // pre-render the Flappy Birb logo image for the start screen
        cachedBannerImg = loadSmoothScaledImage("/flappy-birb.png", 255, 135);

        // default selection so a birb is always chosen
        birb1rb.setSelected(true);

        // add top padding so the big FLAPPY BIRB logo sits cleanly above both panels
        pnlMain.setBorder(new EmptyBorder(155, 40, 30, 40));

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
                    charCountLbl.setForeground(len >= 12 ? TEXT_RED : TEXT_GRAY);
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
                charCountLbl.setText(len + "/12");
                charCountLbl.setForeground(len == 12 ? TEXT_RED : TEXT_GRAY);
            }
        };
        tfName.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { handleNameChange.run(); }
            @Override public void removeUpdate(DocumentEvent e) { handleNameChange.run(); }
            @Override public void changedUpdate(DocumentEvent e) { handleNameChange.run(); }
        });

        // style playButton as wide gold pill button with PressStart2P
        styleGoldRoundedButton(playButton, pressStart16, new Insets(14, 56, 14, 56));

        JRadioButton[] birbButtons = {birb1rb, birb2rb, birb3rb, birb4rb, birb5rb, birb6rb};

        JLabel speciesValLbl = new JLabel(BIRB_INFORMATION[0][0], SwingConstants.RIGHT);
        JLabel speedValLbl = new JLabel(BIRB_INFORMATION[0][3].toUpperCase(), SwingConstants.RIGHT);
        JLabel gravityValLbl = new JLabel(BIRB_INFORMATION[0][4].toUpperCase(), SwingConstants.RIGHT);

        for (int i = 0; i < BIRB_BUTTONS.length; i++) {
            final int idx = i;
            birbButtons[i].addActionListener(e -> {
                speciesValLbl.setText(BIRB_INFORMATION[idx][0]);
                speedValLbl.setText(BIRB_INFORMATION[idx][3].toUpperCase());
                gravityValLbl.setText(BIRB_INFORMATION[idx][4].toUpperCase());
                lastSelectedBirbName = BIRB_INFORMATION[idx][0];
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
        for (JRadioButton rb : birbButtons) {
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

        // Flexible space between BIRB_BUTTONS and specifications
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
        configureLeaderboardTable(leaderboardTbl);
        loadTop10();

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
        tfName.addActionListener(e -> playButton.doClick());

        InputMap im = pnlMain.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = pnlMain.getActionMap();
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "prevBirb");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "nextBirb");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "startGame");

        am.put("prevBirb", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int nextIdx = (getSelectedBirb() - 2 + birbButtons.length) % birbButtons.length;
                birbButtons[nextIdx].doClick();
                birbButtons[nextIdx].requestFocusInWindow();
            }
        });
        am.put("nextBirb", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int nextIdx = getSelectedBirb() % birbButtons.length;
                birbButtons[nextIdx].doClick();
                birbButtons[nextIdx].requestFocusInWindow();
            }
        });
        am.put("startGame", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                playButton.doClick();
            }
        });

        // Configure frame directly inside the constructor so callers (e.g., Game) get a ready window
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

    public static String getBirbName(int birbIndex) {
        if (birbIndex >= 1 && birbIndex <= BIRB_INFORMATION.length) {
            return BIRB_INFORMATION[birbIndex - 1][0];
        }
        int specialIdx = birbIndex - BIRB_INFORMATION.length - 1;
        if (specialIdx >= 0 && specialIdx < SPECIAL_BIRBS.length) {
            return SPECIAL_BIRBS[specialIdx][0];
        }
        return BIRB_INFORMATION[0][0];
    }

    public String getSelectedBirbName() {
        return getBirbName(getSelectedBirb());
    }

    private static ImageIcon getBirbIconByName(String birbName) {
        if (birbName != null) {
            String key = birbName.trim().toLowerCase();
            ImageIcon icon = birbTableIcons.get(key);
            if (icon != null) {
                return icon;
            }
        }
        return birbTableIcons.get(BIRB_INFORMATION[0][0].toLowerCase());
    }

    public String getPlayerName() {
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

    public int getSelectedBirb() {
        if (activeSpecialBirb != 0) return activeSpecialBirb;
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

    @Override
    public void setVisible(boolean visible) {
        if (visible) {
            loadTop10();
        }
        super.setVisible(visible);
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
        showThemedDialog(parent, title, message, "Ok    ", null, null);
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
                String birb = BIRB_INFORMATION[0][0];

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
        populateLeaderboardTable(leaderboardTbl);
    }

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
        table.setForeground(BORDER_NAVY);
        table.setBackground(ROW_ODD);
        table.setFillsViewportHeight(true);
        table.setRowSelectionAllowed(false);
        table.setColumnSelectionAllowed(false);
        table.setCellSelectionEnabled(false);
        table.setFocusable(false);

        JTableHeader header = table.getTableHeader();
        header.setBackground(TBL_HEADER_BG);
        header.setForeground(BORDER_NAVY);
        header.setFont(pressStart12);
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);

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

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(68);
        table.getColumnModel().getColumn(2).setPreferredWidth(185);
        table.getColumnModel().getColumn(3).setPreferredWidth(95);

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

    static Image loadBackgroundImage() {
        URL url = StartFrame.class.getResource("/city-bg.png");
        if (url != null) {
            return new ImageIcon(url).getImage();
        }
        File fallback = new File("assets/images/sky_objects/city-bg.png");
        return fallback.exists() ? new ImageIcon(fallback.getPath()).getImage() : null;
    }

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
        styleCreamCardPanel(panel, topInset, backgroundImage, pnlMain);
    }

    static void styleCreamCardPanel(JPanel panel, int topInset, Image bgImage, JPanel rootPanel) {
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

                if (bgImage != null && rootPanel != null && rootPanel.getWidth() > 0 && rootPanel.getHeight() > 0) {
                    Point offset = SwingUtilities.convertPoint(c, 0, 0, rootPanel);
                    g2.setClip(outerCorners);
                    g2.drawImage(bgImage, -offset.x, -offset.y, rootPanel.getWidth(), rootPanel.getHeight(), null);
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

            activeSpecialBirb = resolveSpecialBirb(playerName);
            if (activeSpecialBirb == 7) {
                showSpecialBirbDialog(this, SPECIAL_BIRBS[0][0], SPECIAL_BIRBS[0][1]);
            } else if (activeSpecialBirb == 8) {
                showSpecialBirbDialog(this, SPECIAL_BIRBS[1][0], SPECIAL_BIRBS[1][1]);
            }
            lastSelectedBirbName = getSelectedBirbName();
            started = true;
            loadTop10();
            dispose();
            if (onPlayCallback != null) {
                onPlayCallback.run();
            }
        }
    }

    private int resolveSpecialBirb(String playerName) {
        if (playerName == null) return 0;
        String lower = playerName.toLowerCase();
        int jayIdx = earliestKeywordIndex(lower, JAY_KEYWORDS);
        int justinIdx = earliestKeywordIndex(lower, JUSTIN_KEYWORDS);

        if (jayIdx >= 0 && justinIdx >= 0) {
            return (jayIdx <= justinIdx) ? 7 : 8;
        }
        if (jayIdx >= 0) return 7;
        if (justinIdx >= 0) return 8;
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

    private void showSpecialBirbDialog(Window parent, String birbName, String spritePath) {
        JDialog dialog = new JDialog(parent, "Secret Birb Unlocked!", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD_CREAM);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_NAVY, 3),
                new EmptyBorder(24, 34, 22, 34)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        BufferedImage sprite = loadSmoothScaledImage(spritePath, 72, 72);
        JLabel imgLbl = (sprite != null) ? new JLabel(new ImageIcon(sprite)) : new JLabel();
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(imgLbl, gbc);

        JLabel nameLbl = new JLabel(birbName, SwingConstants.CENTER);
        nameLbl.setFont(pressStart14);
        nameLbl.setForeground(BORDER_NAVY);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        card.add(nameLbl, gbc);

        JButton okBtn = new JButton("Cool!");
        styleGoldRoundedButton(okBtn, pressStart13, new Insets(12, 28, 12, 28));
        okBtn.addActionListener(e -> dialog.dispose());
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(okBtn, gbc);

        dialog.setContentPane(card);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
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
