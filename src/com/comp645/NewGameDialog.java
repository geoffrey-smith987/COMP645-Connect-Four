package com.comp645;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class NewGameDialog extends JDialog {
    private static final long serialVersionUID = 1L;
	public enum PlayerType { HUMAN, AI }
    
    private PlayerType yellowType = PlayerType.HUMAN;
    private PlayerType redType = PlayerType.HUMAN;
    
    private Frame parent;

    @SuppressWarnings("unused")
	public NewGameDialog(Frame parent, BoardPanel boardPanel) {
        super(parent, "New Game", true);
        this.parent = parent;
        setUndecorated(false); // Show window decorations
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE); // Allow close button
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                System.exit(0);
            }
        });
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel yellowLabel = new JLabel("Yellow Player:");
        JComboBox<String> yellowCombo = new JComboBox<>(new String[] {"Human", "AI"});
        yellowCombo.setSelectedIndex(0);
        yellowCombo.addActionListener(e -> yellowType = yellowCombo.getSelectedIndex() == 0 ? PlayerType.HUMAN : PlayerType.AI);

        JLabel redLabel = new JLabel("Red Player:");
        JComboBox<String> redCombo = new JComboBox<>(new String[] {"Human", "AI"});
        redCombo.setSelectedIndex(0);
        redCombo.addActionListener(e -> redType = redCombo.getSelectedIndex() == 0 ? PlayerType.HUMAN : PlayerType.AI);

        JButton startButton = new JButton("Start Game");
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
            	boardPanel.resetBoard();
                Player.YELLOW.setAI(yellowType == PlayerType.AI);
                Player.RED.setAI(redType == PlayerType.AI);
                setVisible(false);
                if (Player.YELLOW.isAI()) {
                    boardPanel.handleAIMove();
                }
                boardPanel.setInfoLabelPlayerTurn();
            }
        });

        gbc.gridx = 0; gbc.gridy = 0;
        add(yellowLabel, gbc);
        gbc.gridx = 1;
        add(yellowCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 1;
        add(redLabel, gbc);
        gbc.gridx = 1;
        add(redCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        add(startButton, gbc);

        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }
    
    public void reset() {
        setLocationRelativeTo(parent);
        setVisible(true);
	}

    public PlayerType getYellowType() { return yellowType; }
    public PlayerType getRedType() { return redType; }
}