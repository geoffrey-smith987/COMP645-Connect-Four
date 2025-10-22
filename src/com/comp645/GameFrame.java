package com.comp645;

import javax.swing.*;
import java.awt.*;

public class GameFrame extends JFrame {
    private static final long serialVersionUID = 1L;
	private BoardPanel boardPanel;
    private JLabel infoLabel;

    public GameFrame() {
        super("Connect Four");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 1000);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Initialize BoardPanel
        boardPanel = new BoardPanel(this);
        boardPanel.setLayout(new BorderLayout());
        // Initialize Info Label
        infoLabel = new JLabel("", SwingConstants.CENTER);
        infoLabel.setVisible(false);
        infoLabel.setFont(new Font("Arial", Font.BOLD, 28)); // Set larger font size
        infoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 35, 0)); // Add padding to move it up slightly

        boardPanel.add(infoLabel, BorderLayout.SOUTH);
        
        add(boardPanel, BorderLayout.CENTER);
    }

    public BoardPanel getBoardPanel() {
        return boardPanel;
    }

    public JLabel getInfoLabel() {
        return infoLabel;
    }
}