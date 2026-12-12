package flapibirb.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.*;

// Dialog displayed when the birb dies, showing Medal, Score, Best, and action buttons
public class Credits extends JDialog {

    private Runnable onPlayCallback;
    private Runnable onBackToMenuCallback;

    // Builds the Game Over UI with the player's medal, score, best score, and 3 buttons
    public Credits() {
        String playerName = "joe";

        String cleanPlayerName = playerName.trim();
        Image bgImage = StartFrame.loadBackgroundImage();
        BufferedImage imgBanner = StartFrame.createSolidFlappyBanner("Credits", StartFrame.flappyBirby105);

        // Main background panel with city backdrop and "Game Over" top banner
        JPanel pnlMain = new JPanel(new GridBagLayout()) {
            // Paints the city backdrop and centers the "Game Over" banner near the top
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                }
                int startX = (getWidth() - imgBanner.getWidth()) / 2;
                g.drawImage(imgBanner, startX, 12, null);
            }
        };
        pnlMain.setBorder(new EmptyBorder(130, 50, 35, 50));

        // Rounded cream panel with credits information
        JPanel pnlCard = new JPanel(new GridBagLayout());
        pnlCard.setPreferredSize(new Dimension(500, 270));
        StartFrame.styleCreamCardPanel(pnlCard, 16, bgImage, pnlMain);
        GridBagConstraints gbcCard = new GridBagConstraints();
        gbcCard.gridy = 0;
        gbcCard.fill = GridBagConstraints.BOTH;
        gbcCard.weighty = 1.0;

        ArrayList<String[]> information = new ArrayList<>();

        information.add(
                new String[] {
                        "Team Members",
                        "Thomas Jacob Dañas",
                        "Josh Damien Diamola",
                        "Dominic Rhowel Embate",
                        "Alliyah Faith Ronulo",
                        "Zhian Trinity Kintanar"
                }
        );
        information.add(
                new String[] {
                        "CSIT227 Instructor",
                        "Jay Vince Serato"
                }
        );
        information.add(
                new String[] {
                        "Game Inspiration",
                        "Flappy Bird"
                }
        );

        // adding information in separate groups to be added to pnlCard
        for (int i = 0; i < information.size(); i++) {
            JPanel pnlGroup = new JPanel(new GridBagLayout());
            GridBagConstraints gbcGroup = new GridBagConstraints();
            gbcGroup.gridx = 0;
            gbcGroup.fill = GridBagConstraints.HORIZONTAL;

            String[] groupMems = information.get(i);

            JLabel lblTitle = new JLabel(information.get(i)[0], SwingConstants.CENTER);
            lblTitle.setFont(StartFrame.pressStart9);
            gbcGroup.gridy = 0;
            gbcGroup.insets = new Insets(2, 0, 5, 0);
            pnlGroup.add(lblTitle, gbcGroup);

            for (int j = 1; j < groupMems.length; j++) {
                JLabel lblMember = new JLabel(groupMems[j].toUpperCase(), SwingConstants.CENTER);
                lblMember.setFont(StartFrame.pressStart12);
                gbcGroup.gridy = j;
                pnlGroup.add(lblMember, gbcGroup);
            }

            gbcCard.gridy = i;
            gbcCard.insets = new Insets(2, 0, 10, 0);
            pnlCard.add(pnlGroup, gbcCard);
        }

        // "Back to Menu" button: closes Credits and returns to StartFrame
        JButton btnBackToMenu = new JButton("Back to Menu");
        StartFrame.styleGoldRoundedButton(btnBackToMenu, StartFrame.pressStart12, new Insets(14, 16, 14, 16));
        btnBackToMenu.addActionListener(e -> {
            dispose();
            if (onBackToMenuCallback != null) {
                onBackToMenuCallback.run();
            }
        });

        // Stacks the credits card above the Back to Menu button inside pnlMain
        GridBagConstraints gbcMain = new GridBagConstraints();
        gbcMain.gridx = 0;
        gbcMain.anchor = GridBagConstraints.CENTER;

        gbcMain.gridy = 0;
        gbcMain.insets = new Insets(0, 0, 22, 0);
        pnlMain.add(pnlCard, gbcMain);

        gbcMain.gridy = 1;
        gbcMain.insets = new Insets(0, 0, 0, 0);
        pnlMain.add(btnBackToMenu, gbcMain);

        // Finalizes dialog properties, keeps it on top, and centers on screen
        setContentPane(pnlMain);
        setAlwaysOnTop(true);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    // Registers callback invoked when "Back to Menu" is clicked
    public void setOnBackToMenuCallback(Runnable onBackToMenuCallback) {
        this.onBackToMenuCallback = onBackToMenuCallback;
    }
}
