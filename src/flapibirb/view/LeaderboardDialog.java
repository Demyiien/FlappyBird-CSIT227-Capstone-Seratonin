package flapibirb.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Modal dialog showing the top-10 leaderboard when the podium button is clicked
public class LeaderboardDialog extends JDialog {

    // Builds and displays the themed Leaderboard dialog centered on its owner window
    public LeaderboardDialog(Window owner) {
        super(owner, "Leaderboard", Dialog.ModalityType.APPLICATION_MODAL);

        Image bgImage = StartFrame.loadBackgroundImage();

        // Main background panel with city backdrop
        JPanel pnlWrapper = new JPanel(new BorderLayout(0, 16)) {
            // Draws the city background stretched to fill the dialog
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        pnlWrapper.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Rounded cream card with Leaderboard title and top-10 table
        JPanel pnlLeaderboardCard = new JPanel(new BorderLayout(0, 12));
        pnlLeaderboardCard.setPreferredSize(new Dimension(520, 420));
        StartFrame.styleCreamCardPanel(pnlLeaderboardCard, 10, bgImage, pnlWrapper);

        // Centered "Leaderboard" title at the top of the card
        JLabel lblTitle = new JLabel("Leaderboard", SwingConstants.CENTER);
        lblTitle.setFont(StartFrame.pressStart18);
        lblTitle.setForeground(StartFrame.borderNavy);
        lblTitle.setBorder(new EmptyBorder(6, 0, 6, 0));
        pnlLeaderboardCard.add(lblTitle, BorderLayout.NORTH);

        // Configure and populate the 4-column top-10 leaderboard table
        JTable tblLeaderboard = new JTable();
        StartFrame.configureLeaderboardTable(tblLeaderboard);
        StartFrame.populateLeaderboardTable(tblLeaderboard);

        // Scrollable container with a navy border holding the leaderboard table
        JScrollPane spLeaderboard = new JScrollPane(tblLeaderboard);
        spLeaderboard.setBorder(BorderFactory.createLineBorder(StartFrame.borderNavy, 1));
        pnlLeaderboardCard.add(spLeaderboard, BorderLayout.CENTER);

        pnlWrapper.add(pnlLeaderboardCard, BorderLayout.CENTER);

        // Bottom "Back" button to return to the Game Over dialog
        JButton btnBack = new JButton("Back");
        StartFrame.styleGoldRoundedButton(btnBack, StartFrame.pressStart16, new Insets(12, 28, 12, 28));
        btnBack.addActionListener(e -> dispose());

        // Centered container for the bottom Back button
        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        pnlBtn.setOpaque(false);
        pnlBtn.add(btnBack);
        pnlWrapper.add(pnlBtn, BorderLayout.SOUTH);

        // Finalizes dialog size, disables resizing, and centers on the owner window
        setContentPane(pnlWrapper);
        setResizable(false);
        pack();
        setLocationRelativeTo(owner);
    }
}
