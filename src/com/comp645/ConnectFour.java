package com.comp645;

public class ConnectFour {
    public static void main(String[] args) {
        GameFrame gameFrame = new GameFrame();
        gameFrame.setVisible(true);

        gameFrame.getInfoLabel().setText("Welcome to Connect Four!");
        gameFrame.getInfoLabel().setVisible(true);

        gameFrame.getBoardPanel().newGameDialog.setVisible(true);
    }
}