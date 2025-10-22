package com.comp645;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AI {	
	private boolean debug = true;
	
	private int totalNodesEvaluated;
	private int depth;
	private long startTime;
	private long maxTime; // in milliseconds
	
	private MoveWithEval bestCurrentMove;
	
	private ArrayList<MoveWithEval> moveEvaluations;
	
	ExecutorService moveThreads;
	
	private BoardPanel boardPanel;
    
    public AI(BoardPanel boardPanel) {
    	this.boardPanel = boardPanel;
	}

	public int selectMoveMultiThread(Board board, long timeLimitMillis) {
    	startTime = System.currentTimeMillis();
    	maxTime = timeLimitMillis;
    	
    	depth = 0;
    	
        if (debug) {
            System.out.println(board.getCurrentPlayer() + " Players Turn - " + board.getMovesLeft());
        }
        
        moveEvaluations = getValidMovesWithEvals(board);
        
        // deal with special circumstances
        if (moveEvaluations.size() == 1) {
            if (debug) {
            	boardPanel.setInfoLabel("AI Thinking - Only one valid move available: " + moveEvaluations.get(0));
				System.out.println("Only one valid move available: " + moveEvaluations.get(0));
            }
            return moveEvaluations.get(0).getColumn();
        }

        sortMovesForCurrentPlayer(moveEvaluations, board.getCurrentPlayer());
        
        do {
        	totalNodesEvaluated = moveEvaluations.size();
            long depthStartTime = System.currentTimeMillis();
            // get a new cached thread pool for this depth
            moveThreads = Executors.newCachedThreadPool();
            // save the best move found at our current depth
            bestCurrentMove = bestMoveAtGivenDepthWIthThreads(board, depth);
            // sort moves for the current player to optimize search for the next depth
            sortMovesForCurrentPlayer(moveEvaluations, board.getCurrentPlayer());
            
            if (debug) {
                System.out.print("Depth[" + depth + "] - Nodes[" + totalNodesEvaluated + "] - ");

                if (outOfTime()) {
                    System.out.println("Out of Time");
                } else {
                    System.out.println((System.currentTimeMillis() - depthStartTime) + " ms");
                    boardPanel.setInfoLabel("AI Thinking - Depth: " + depth + " - Nodes: " + totalNodesEvaluated + " - Best Move:" + bestCurrentMove);
                    for(MoveWithEval moveWithEval : moveEvaluations) {
                        System.out.println(moveWithEval);
                    }
                }
            }            
            // if any of the moves has a winning evaluation, we can stop searching deeper
            if (Math.abs(bestCurrentMove.score) >= 1000) {
				if (debug) {
					System.out.println("Winning move found at depth " + depth + ". Stopping search.");
				}
				break;
            }            
            // increase our depth one deeper
            depth++;
        	
        } while (!outOfTime() && (depth < board.getMovesLeft()));
        
        if (debug) {
            System.out.println("Elapsed Time = " + (System.currentTimeMillis() - startTime) + " - Moves Left = " + board.getMovesLeft());
            System.out.println("Best Move = " + bestCurrentMove);
            System.out.println();
        }

        return bestCurrentMove.getColumn();
    }
    
    private MoveWithEval bestMoveAtGivenDepthWIthThreads(Board board, int depth) {		
		for (MoveWithEval moveWithEval : moveEvaluations) {
			MoveThread moveThread = new MoveThread(board, moveWithEval, depth);
			moveThreads.execute(moveThread);
		}
		
		// wait for all threads to finish
		moveThreads.shutdown();
		while (!moveThreads.isTerminated()) {
            // if we run out of time, shutdown all threads now and return the bestCurrentMove
            if (outOfTime()) {
                moveThreads.shutdownNow();
                return bestCurrentMove;
            }
		}
		
        // if we've gotten here, all threads completed their search so we return the best move depending on the player
        if (board.getCurrentPlayer() == Player.YELLOW)
            return Collections.max(moveEvaluations);
        else
            return Collections.min(moveEvaluations);
	}
    
    private Double minMaxSearch(Board board, int depth, Double alpha, Double beta) {
        // default recursive state and a check for gameOver and outOfTime    	
		if (depth == 0 || board.isGameOver() || outOfTime()) {
			return evaluateBoard(board);
		}

		ArrayList<MoveWithEval> validMoves = getValidMovesWithEvals(board);
		totalNodesEvaluated += validMoves.size();
		sortMovesForCurrentPlayer(validMoves, board.getCurrentPlayer());

        // yellows turn so we use alpha to try and maximize
		if (board.getCurrentPlayer() == Player.YELLOW) {
			Double maxEval = Double.NEGATIVE_INFINITY;
			for (MoveWithEval moveWithEval : validMoves) {
				Board simulatedBoard = new Board(board);
				simulatedBoard.placeToken(moveWithEval.getColumn());
				maxEval = Math.max(maxEval, minMaxSearch(simulatedBoard, depth - 1, alpha, beta));
				if (maxEval >= beta) {
					break; // Beta cut-off
				}
				alpha = Math.max(alpha, maxEval);
			}
			return maxEval;
        // reds turn so we use alpha to try and minimize
		} else {
			Double minEval = Double.POSITIVE_INFINITY;
			for (MoveWithEval moveWithEval : validMoves) {
				Board simulatedBoard = new Board(board);
				simulatedBoard.placeToken(moveWithEval.getColumn());
				minEval = Math.min(minEval, minMaxSearch(simulatedBoard, depth - 1, alpha, beta));
				if (minEval <= alpha) {
					break; // Alpha cut-off
				}
				beta = Math.min(beta, minEval);
			}
			return minEval;
		}
	}
    
    private boolean outOfTime() {
        if (System.currentTimeMillis() - startTime > maxTime)
            return true;
        return false;
	}
    
    private ArrayList<MoveWithEval> getValidMovesWithEvals(Board board) {
    	Player currentPlayer = board.getCurrentPlayer();
		ArrayList<MoveWithEval> validMoves = new ArrayList<>();		
		for (int col = 0; col < Board.COLUMNS; col++) {
			if (board.getToken(col, 0) == null) { // Check if column is not full
				Board simulatedBoard = new Board(board);
				simulatedBoard.placeTokenForPlayer(col, currentPlayer);	
				Double eval = evaluateBoard(simulatedBoard);	
				
				// Check for instant win
                if (simulatedBoard.isGameOver()) {
                    return new ArrayList<MoveWithEval>(List.of(new MoveWithEval(col, eval)));
                }
				
                // Check if opponent can win next move
				Board simulatedBoardOpponent = new Board(board);
				simulatedBoardOpponent.placeTokenForPlayer(col, board.getCurrentPlayer().getOpponent());
                if (simulatedBoardOpponent.isGameOver()) {
                    return new ArrayList<MoveWithEval>(List.of(new MoveWithEval(col, eval)));
                }				
								
				validMoves.add(new MoveWithEval(col, eval));
			}
		}
		
		return validMoves;
	}
    
    public void sortMovesForCurrentPlayer(ArrayList<MoveWithEval> moves, Player player) {
    	if (player == Player.YELLOW) {
			Collections.sort(moves, Collections.reverseOrder());
    	} else {
    		Collections.sort(moves);
		}
	}

    private Double evaluateBoard(Board board) {        
        double winningMoves = evaluateImmediateWinningMoves(board);       
        // If there's an immediate win/loss, we don't need to evaluate further
        if (Math.abs(winningMoves) >= 1000) {
			return Double.valueOf(winningMoves);
		}
        
        double columnPreference = evaluateColumnPreference(board);
        double potentialConnections = evaluatePotentialConnections(board);
        double possibleConnectFours = evaluatePossibleConnectFours(board);
        
        return Double.valueOf(columnPreference + potentialConnections + possibleConnectFours);
    }

    private double evaluateImmediateWinningMoves(Board board) {
        if (board.isGameOver()) {
        	if(board.isDraw()) {
        		return Double.valueOf(0);
        	}
        	
            if (board.getLastPlayer() == Player.YELLOW) {
                return Double.valueOf(1000);
            } else {
                return Double.valueOf(-1000);
            }
        }
        return Double.valueOf(0);
    }
    
    private int evaluatePossibleConnectFours(Board board) {
        int yellowScore = 7 * 4 + 4 * 7 + 4 * 4 + 4 * 4; // Initial possible connect fours for yellow
        int redScore = yellowScore; // Initial possible connect fours for red

        for (int col = 0; col < Board.COLUMNS; col++) {
            for (int row = 0; row < Board.ROWS; row++) {
                Token token = board.getToken(col, row);
                if (token != null) {
                    Player player = token.getPlayer();

                    // Subtract possible connect fours for the opponent
                    if (player == Player.RED) {
                        yellowScore -= countBlockedConnectFours(board, col, row);
                    } else if (player == Player.YELLOW) {
                        redScore -= countBlockedConnectFours(board, col, row);
                    }
                }
            }
        }
        return yellowScore - redScore; // Return the difference in scores
    }

    private int countBlockedConnectFours(Board board, int col, int row) {
        int blockedCount = 0;

        // Check horizontal
        if (col <= Board.COLUMNS - 4) {
            blockedCount++;
        }

        // Check vertical
        if (row <= Board.ROWS - 4) {
            blockedCount++;
        }

        // Check diagonal down-right
        if (col <= Board.COLUMNS - 4 && row <= Board.ROWS - 4) {
            blockedCount++;
        }

        // Check diagonal up-right
        if (col <= Board.COLUMNS - 4 && row >= 3) {
            blockedCount++;
        }

        return blockedCount;
    }

    private double evaluateColumnPreference(Board board) {
        double[] columnWeights = {-1, 1, 2, 3, 2, 1, -1};
        double score = 0;
        for (int col = 0; col < Board.COLUMNS; col++) {
            for (int row = 0; row < Board.ROWS; row++) {
                if (board.getToken(col, row) != null) {
                    if (board.getToken(col, row).getPlayer() == Player.YELLOW) {
                        score += columnWeights[col];
                    } else {
                        score -= columnWeights[col];
                    }
                }
            }
        }
        return Double.valueOf(score);
    }

    private double evaluatePotentialConnections(Board board) {
        double score = 0;
        for (int col = 0; col < Board.COLUMNS; col++) {
            for (int row = 0; row < Board.ROWS; row++) {
                Token token = board.getToken(col, row);
                if (token != null) {
                    Player player = token.getPlayer();
                    double connectionScore = evaluateConnections(board, col, row, player);
                    if (player == Player.YELLOW) {
                        score += connectionScore;
                    } else {
                        score -= connectionScore;
                    }
                }
            }
        }
        return Double.valueOf(score);
    }

    private double evaluateConnections(Board board, int col, int row, Player player) {
        double score = 0;
        int[][] directions = {
            {1, 0},  // Horizontal
            {0, 1},  // Vertical
            {1, 1},  // Diagonal down-right
            {1, -1}  // Diagonal up-right
        };
        
        Map<Integer, Double> weightMap = new HashMap<>();
        weightMap.put(1, 1.0);
        weightMap.put(2, 3.0);
        weightMap.put(3, 9.0);        

        for (int[] dir : directions) {
            double count = 1;
            count += countDirection(board, col, row, dir[0], dir[1], player);
            count += countDirection(board, col, row, -dir[0], -dir[1], player);
            score += weightMap.getOrDefault((int)count, 0.0);
        }

        return Double.valueOf(score);
    }

    private int countDirection(Board board, int col, int row, int dCol, int dRow, Player player) {
        int count = 0;
        int c = col + dCol;
        int r = row + dRow;
        while (c >= 0 && c < Board.COLUMNS && r >= 0 && r < Board.ROWS &&
               board.getToken(c, r) != null && board.getToken(c, r).getPlayer() == player) {
            count++;
            c += dCol;
            r += dRow;
        }
        return count;
    }

    private class MoveWithEval implements Comparable<MoveWithEval>  {
        private final int column;
        private Double score;

        public MoveWithEval(int column, Double score) {
            this.column = column;
            this.score = score;
        }

        public int getColumn() {
            return column;
        }

        @Override
        public int compareTo(MoveWithEval moveWithEval) {
            return score.compareTo(moveWithEval.score);
        }

        @Override
        public String toString() {
            return column + " (" + score + ")";
        }
    }
    
    public class MoveThread implements Runnable {
    	private Board board;
    	private MoveWithEval moveWithEval;
    	private int depth;
    	
    	public MoveThread(Board board, MoveWithEval moveWithEval, int depth) {
			this.board = new Board(board);
			this.moveWithEval = moveWithEval;
			this.depth = depth;
    	}
    	
		@Override
		public void run() {
			board.placeToken(moveWithEval.getColumn());
			moveWithEval.score = minMaxSearch(board, depth, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
		}
    }
}
