package flapibirb.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LeaderboardDialog extends JDialog {

    public LeaderboardDialog(Window owner) {
        super(owner, "Leaderboard", Dialog.ModalityType.APPLICATION_MODAL);

        Image backgroundImage = StartFrame.loadBackgroundImage();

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

        JPanel leaderboardCard = new JPanel(new BorderLayout(0, 12));
        leaderboardCard.setPreferredSize(new Dimension(520, 420));
        StartFrame.styleCreamCardPanel(leaderboardCard, 10, backgroundImage, wrapper);

        JLabel titleLbl = new JLabel("Leaderboard", SwingConstants.CENTER);
        titleLbl.setFont(StartFrame.pressStart18);
        titleLbl.setForeground(StartFrame.BORDER_NAVY);
        titleLbl.setBorder(new EmptyBorder(6, 0, 6, 0));
        leaderboardCard.add(titleLbl, BorderLayout.NORTH);

        JTable table = new JTable();
        StartFrame.configureLeaderboardTable(table);
        StartFrame.populateLeaderboardTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(StartFrame.BORDER_NAVY, 1));
        leaderboardCard.add(scrollPane, BorderLayout.CENTER);

        wrapper.add(leaderboardCard, BorderLayout.CENTER);

        JButton backBtn = new JButton("Back");
        StartFrame.styleGoldRoundedButton(backBtn, StartFrame.pressStart16, new Insets(12, 28, 12, 28));
        backBtn.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(backBtn);
        wrapper.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(wrapper);
        setResizable(false);
        pack();
        setLocationRelativeTo(owner);
    }
}
