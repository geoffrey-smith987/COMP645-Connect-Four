package com.comp645;

import java.awt.Color;

public enum Player {
    RED(Color.RED),
    YELLOW(Color.YELLOW);

    private final Color color;
    private boolean isAI;

    Player(Color color) {
        this.color = color;
        this.isAI = false; // Default to human player
    }

    public Color getColor() {
        return color;
    }

    public boolean isAI() {
        return isAI;
    }

    public void setAI(boolean isAI) {
        this.isAI = isAI;
    }

    public Player getOpponent() {
        return this == Player.YELLOW ? Player.RED : Player.YELLOW;
    }
}