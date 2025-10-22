package com.comp645;

public class Board {
    private final Token[][] grid;
    public static final int COLUMNS = 7;
    public static final int ROWS = 6;
    private Player currentPlayer = Player.YELLOW;
    private int lastCol = -1;
    private int lastRow = -1;
    private Player lastPlayer = null;
    
    private int movesLeft;

    public Board() {
        grid = new Token[COLUMNS][ROWS];
        setMovesLeft(COLUMNS * ROWS);
    }

    // Copy constructor for deep copying the board
    public Board(Board other) {
        this.grid = new Token[COLUMNS][ROWS];
        for (int col = 0; col < COLUMNS; col++) {
            for (int row = 0; row < ROWS; row++) {
                this.grid[col][row] = other.grid[col][row];
            }
        }
        this.currentPlayer = other.currentPlayer;
        this.lastCol = other.lastCol;
        this.lastRow = other.lastRow;
        this.lastPlayer = other.lastPlayer;
    }

    /**
     * Places a token for the current player in the given column.
     * @param column The column to place the token in.
     * @return The row where the token was placed, or -1 if not placed.
     */
    public int placeToken(int column) {
        if (column < 0 || column >= COLUMNS) return -1;
        for (int row = ROWS - 1; row >= 0; row--) {
            if (grid[column][row] == null) {
                grid[column][row] = new Token(currentPlayer);
                lastCol = column;
                lastRow = row;
                lastPlayer = currentPlayer;
                // Switch player
                currentPlayer = (currentPlayer == Player.YELLOW) ? Player.RED : Player.YELLOW;
                setMovesLeft(getMovesLeft() - 1);
                return row;
            }
        }
        return -1;
    }

    /**
     * Places a token for a specific player in the given column.
     * @param column The column to place the token in.
     * @param player The player for whom to place the token.
     * @return The row where the token was placed, or -1 if not placed.
     */
    public int placeTokenForPlayer(int column, Player player) {
        if (column < 0 || column >= COLUMNS) return -1;
        for (int row = ROWS - 1; row >= 0; row--) {
            if (grid[column][row] == null) {
                grid[column][row] = new Token(player);
                lastCol = column;
                lastRow = row;
                lastPlayer = player;
                return row;
            }
        }
        return -1;
    }

    /**
     * Checks if the last move resulted in a win for the player who just played.
     * @return true if the last move was a winning move, false otherwise.
     */
    public boolean isGameOver() {
        if (lastCol == -1 || lastRow == -1 || lastPlayer == null) return false;
        return isWinningMove(lastCol, lastRow, lastPlayer) || isDraw();
    }

    public boolean isDraw() {
        for (int col = 0; col < COLUMNS; col++) {
            if (getToken(col, 0) == null) {
                return false; // If any column has space at the top, it's not a draw
            }
        }
        return true;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public Token getToken(int column, int row) {
        if (column < 0 || column >= COLUMNS || row < 0 || row >= ROWS) return null;
        return grid[column][row];
    }

    public int getLastCol() {
        return lastCol;
    }

    public int getLastRow() {
        return lastRow;
    }

    public Player getLastPlayer() {
        return lastPlayer;
    }

    public Token[][] getGrid() {
        return grid;
    }

    // Checks for four in a row from (col, row) for the given player
    private boolean isWinningMove(int col, int row, Player player) {
        int[][] directions = {
            {1, 0},  // Horizontal
            {0, 1},  // Vertical
            {1, 1},  // Diagonal down-right
            {1, -1}  // Diagonal up-right
        };
        for (int[] dir : directions) {
            int count = 1;
            count += countDirection(col, row, dir[0], dir[1], player);
            count += countDirection(col, row, -dir[0], -dir[1], player);
            if (count >= 4) return true;
        }
        return false;
    }

    // Counts consecutive tokens in one direction
    private int countDirection(int col, int row, int dCol, int dRow, Player player) {
        int count = 0;
        int c = col + dCol;
        int r = row + dRow;
        while (c >= 0 && c < COLUMNS && r >= 0 && r < ROWS && grid[c][r] != null && grid[c][r].getPlayer() == player) {
            count++;
            c += dCol;
            r += dRow;
        }
        return count;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                Token token = grid[col][row];
                if (token == null) {
                    sb.append("."); // Empty cell
                } else if (token.getPlayer() == Player.YELLOW) {
                    sb.append("Y"); // Yellow player
                } else {
                    sb.append("R"); // Red player
                }
                sb.append(" ");
            }
            sb.append("\n");
        }
        sb.append("0 1 2 3 4 5 6\n"); // Column indices for reference
        return sb.toString();
    }

	public void reset() {
		// reset the board
		for (int col = 0; col < COLUMNS; col++) {
			for (int row = 0; row < ROWS; row++) {
				grid[col][row] = null;
			}
		}
		setMovesLeft(COLUMNS * ROWS);
		currentPlayer = Player.YELLOW;
	}

	public int getMovesLeft() {
		return movesLeft;
	}

	public void setMovesLeft(int movesLeft) {
		this.movesLeft = movesLeft;
	}
}