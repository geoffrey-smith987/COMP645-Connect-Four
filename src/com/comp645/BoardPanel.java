package com.comp645;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

public class BoardPanel extends JPanel {
    private static final long serialVersionUID = 1L;
	private Board board;
    private final int cellSize = 120;
    private final int padding = 10;
    private final int boardWidth = Board.COLUMNS * cellSize + 2 * padding;
    private final int boardHeight = Board.ROWS * cellSize + 2 * padding;
    private int hoveredColumn = -1;

    NewGameDialog newGameDialog;

    private boolean isAnimating = false;
    private int animatedColumn = -1;
    private int animatedRow = -1;
    private int animatedTargetRow = -1;
    private Player animatedPlayer = null;
    private Timer dropTimer;
    
    private GameFrame parent;

    private AI ai;

    public BoardPanel(GameFrame parent) {
		this.parent = parent;
        this.board = new Board();
        this.ai = new AI(this);
        setPreferredSize(new Dimension(boardWidth, boardHeight));

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int xOffset = (getWidth() - boardWidth) / 2 + padding;
                int yOffset = (getHeight() - boardHeight) / 2;
                int mouseX = e.getX() - xOffset;
                int mouseY = e.getY();
                int col = mouseX / cellSize;
                // Only show preview if mouse is above the board horizontally and vertically
                if (col >= 0 && col < Board.COLUMNS && mouseY < yOffset + padding) {
                    hoveredColumn = col;
                } else {
                    hoveredColumn = -1;
                }
                repaint();
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isAnimating) return; // Prevent clicks during animation

                if (board.getCurrentPlayer().isAI()) {
                    handleAIMove();
                } else if (hoveredColumn >= 0 && hoveredColumn < Board.COLUMNS) {
                    handlePlayerMove(hoveredColumn);
                }
            }
        });
        // Show New Game dialog before starting
        newGameDialog = new NewGameDialog(parent, this);
    }
    
    public void resetBoard() {
    	board.reset();
		hoveredColumn = -1;
		isAnimating = false;
		animatedColumn = -1;
		animatedRow = -1;
		animatedPlayer = null;
		animatedTargetRow = -1;
		if (dropTimer != null && dropTimer.isRunning()) {
			dropTimer.stop();
		}
		this.paintImmediately(this.getVisibleRect());
    }

    private void handlePlayerMove(int column) {
        int targetRow = -1;
        for (int row = Board.ROWS - 1; row >= 0; row--) {
            if (board.getToken(column, row) == null) {
                targetRow = row;
                break;
            }
        }
        if (targetRow != -1) {
            animateMove(column, targetRow);
        }
    }

    public void handleAIMove() {
        handlePlayerMove(ai.selectMoveMultiThread(board, 5000));
    }

    @SuppressWarnings("unused")
	private void animateMove(int column, int targetRow) {
        animatedColumn = column;
        animatedRow = 0;
        animatedPlayer = board.getCurrentPlayer();
        animatedTargetRow = targetRow;
        isAnimating = true;
        repaint(); // Ensure first frame is drawn at row 0
        dropTimer = new Timer(150, evt -> {
            if (animatedRow < animatedTargetRow) {
                repaint();
                animatedRow++;
            } else {
                dropTimer.stop();
                board.placeToken(animatedColumn);
                isAnimating = false;
                animatedColumn = -1;
                animatedRow = -1;
                animatedPlayer = null;
                animatedTargetRow = -1;
                repaint();
                if (board.isGameOver()) {
                    if (board.isDraw()) {
						setInfoLabel("It's a draw!");
					} else {
						setInforLabelPlayerWin();
					}
                    hoveredColumn = -1;
                    newGameDialog = new NewGameDialog(parent, this);
                    newGameDialog.setVisible(true);
                } else if (board.getCurrentPlayer().isAI()) {
                    handleAIMove();
                } else {
                	setInfoLabelPlayerTurn();
                }
            }
        });
        dropTimer.setRepeats(true);
        dropTimer.start();
    }
    
    public void setInforLabelPlayerWin() {
        Player winner = board.getCurrentPlayer() == Player.RED ? Player.YELLOW : Player.RED;
        setInfoLabel((winner == Player.RED ? "Red" : "Yellow") + " Player wins!");    	
    }
    
    public void setInfoLabelPlayerTurn() {
		setInfoLabel((board.getCurrentPlayer() == Player.RED ? "Red" : "Yellow") + " Player's turn");
    }
    
    public void setInfoLabel(String text) {
		parent.getInfoLabel().setText(text);
		parent.getInfoLabel().setVisible(true);
        parent.getInfoLabel().paintImmediately(parent.getInfoLabel().getVisibleRect());
	}

    public Board getBoard() {
        return board;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        Color boardBlue = new Color(30, 144, 255);

        int xOffset = (getWidth() - boardWidth) / 2;
        int yOffset = (getHeight() - boardHeight) / 2;

        // Draw preview token above the board (only if not animating)
        if (!isAnimating && hoveredColumn >= 0 && hoveredColumn < Board.COLUMNS) {
            int previewX = xOffset + hoveredColumn * cellSize + padding;
            int previewY = yOffset + padding - cellSize;
            int circleDiameter = cellSize - 2 * padding;
            Player currentPlayer = board.getCurrentPlayer();
            g2d.setColor(currentPlayer.getColor());
            g2d.fillOval(previewX + padding, previewY, circleDiameter, circleDiameter);
            g2d.setColor(Color.BLACK);
            g2d.drawOval(previewX + padding, previewY, circleDiameter, circleDiameter);
        }

        g2d.setColor(boardBlue);
        g2d.fillRoundRect(xOffset, yOffset, boardWidth, boardHeight, 20, 20);
        for (int col = 0; col < Board.COLUMNS; col++) {
            for (int row = 0; row < Board.ROWS; row++) {
                int x = xOffset + col * cellSize + padding;
                int y = yOffset + row * cellSize + padding;
                int circleDiameter = cellSize - 2 * padding;
                g2d.setColor(boardBlue);
                g2d.fillRect(x, y, cellSize, cellSize);
                g2d.setColor(boardBlue.darker());
                g2d.fillOval(x + padding - 7, y + padding - 7, circleDiameter + 14, circleDiameter + 14);

                Token token = board.getToken(col, row);
                if (token == null) {
                    g2d.setColor(Color.WHITE);
                } else {
                    g2d.setColor(token.getPlayer().getColor());
                }

                g2d.fillOval(x + padding, y + padding, circleDiameter, circleDiameter);
                g2d.setColor(Color.BLACK);
                g2d.drawOval(x + padding, y + padding, circleDiameter, circleDiameter);
                g2d.drawOval(x + padding - 7, y + padding - 7, circleDiameter + 14, circleDiameter + 14);
            }
        }
        g2d.setColor(Color.BLACK);
        g2d.drawRoundRect(xOffset, yOffset, boardWidth, boardHeight, 20, 20);
        // Draw blue rectangles on the left and right sides of the board
        int sideRectWidth = cellSize / 4;
        int sideRectHeight = boardHeight + cellSize / 2; // Extend above and below the board
        int sideRectYOffset = yOffset - cellSize / 8; // Adjust to extend above the board

        g2d.setColor(boardBlue);
        // Left rectangle
        g2d.fillRoundRect(xOffset - sideRectWidth, sideRectYOffset, sideRectWidth, sideRectHeight, 10, 10);
        // Right rectangle
        g2d.fillRoundRect(xOffset + boardWidth, sideRectYOffset, sideRectWidth, sideRectHeight, 10, 10);
        
        g2d.setColor(Color.BLACK);
        // Left rectangle
        g2d.drawRoundRect(xOffset - sideRectWidth, sideRectYOffset, sideRectWidth, sideRectHeight, 10, 10);
        // Right rectangle
        g2d.drawRoundRect(xOffset + boardWidth, sideRectYOffset, sideRectWidth, sideRectHeight, 10, 10);

        // Draw animated dropping token
        if (isAnimating && animatedColumn >= 0 && animatedRow >= 0 && animatedPlayer != null) {
            int animX = xOffset + animatedColumn * cellSize + padding;
            int animY = yOffset + animatedRow * cellSize + padding;
            int circleDiameter = cellSize - 2 * padding;
            g2d.setColor(animatedPlayer.getColor());
            g2d.fillOval(animX + padding, animY + padding, circleDiameter, circleDiameter);
            g2d.setColor(Color.BLACK);
            g2d.drawOval(animX + padding, animY + padding, circleDiameter, circleDiameter);
        }
        
    }
}
