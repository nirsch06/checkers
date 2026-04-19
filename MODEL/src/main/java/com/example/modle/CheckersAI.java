package com.example.modle;

import android.util.Pair;
import android.widget.ImageView;

import java.util.Random;

public class CheckersAI {
    private Board board;
    private final int currentPlayer;
    private final int depthStrong;
    private final Random random = new Random();
    private final int BOARD_SIZE = 8;

    public CheckersAI(Board board, int currentPlayer, int depth) {
        this.board = board;
        this.currentPlayer = currentPlayer;
        this.depthStrong = depth;
    }

    public Move generateMove(Board board) {
        this.board = board;
        Move[] moves = board.getMoves();
        if (moves.length == 0)
            return null;
        else if (depthStrong == 0)
            return randomMove(moves);
        else {
            GameState boardCopy = new GameState(board);
            Pair<Integer, Move> best = minimax(boardCopy, depthStrong, Integer.MIN_VALUE, Integer.MAX_VALUE, true);
            if (best.second == null) {
                return randomMove(moves);
            }
            return best.second;
        }
    }

    private Pair<Integer, Move> minimax(GameState state, int depth, int alpha, int beta, boolean maximizingPlayer) {
        if (depth == 0 || state.isTerminal() || state.getMoves().length == 0) {
            return new Pair<>(evaluate(state), null);
        }

        Move bestMove = null;
        if (maximizingPlayer) {
            int maxEval = Integer.MIN_VALUE;
            for (Move move : state.getMoves()) {
                GameState newState = state.applyMove(move);
                int eval = minimax(newState, depth - 1, alpha, beta, false).first;
                if (eval > maxEval) {
                    maxEval = eval;
                    bestMove = move;
                }
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break; // α-beta pruning
            }
            return new Pair<>(maxEval, bestMove);
        } else {
            int minEval = Integer.MAX_VALUE;
            for (Move move : state.getMoves()) {
                GameState newState = state.applyMove(move);
                int eval = minimax(newState, depth - 1, alpha, beta, true).first;
                if (eval < minEval) {
                    minEval = eval;
                    bestMove = move;
                }
                beta = Math.min(beta, eval);
                if (beta <= alpha) break; // α-beta pruning
            }
            return new Pair<>(minEval, bestMove);
        }
    }

    private int evaluate(GameState state) {
        // Simple heuristic: Difference in number of pieces
        int player1Count = state.countPawns(0) + state.countKings(0) * 2; // Kings are weighted more
        int player2Count = state.countPawns(1) + state.countKings(1) * 2;
        return player1Count - player2Count; // More pieces is presumed to be better
    }

    private Move randomMove(Move[] moves) {
        int randomIndex = random.nextInt(moves.length);
        return moves[randomIndex];
    }

    public Move generateMoveMustCapture(ImageView cell, Boolean isKing) {
        return getMovesMustCapture(cell, isKing);
    }

    private Move getMovesMustCapture(ImageView cell, Boolean isKing) {
        ImageView captureCell = getCaptureMoves(cell, isKing);
        if (captureCell == null) {
            return null; // No capture moves found
        }
        return new Move(((PawnInfo)cell.getTag()).getRow(), ((PawnInfo)cell.getTag()).getCol(), ((PawnInfo)captureCell.getTag()).getRow(), ((PawnInfo)captureCell.getTag()).getCol());
    }

    private ImageView getCaptureMoves(ImageView cell, boolean king) {
        ImageView[][] cells = board.getCells();
        // Get the position and color of the selected pawn
        PawnInfo selectedPawnInfo = (PawnInfo) cell.getTag();
        int selectedRow = selectedPawnInfo.getRow();
        int selectedCol = selectedPawnInfo.getCol();
        int selectedColor = selectedPawnInfo.getPawnColor();
        int[] deltaRows;
        int[] deltaCols;
        if (king) {
            // Define the delta rows and columns for capturing moves in all diagonal directions
            deltaRows = new int[]{-1, -1, 1, 1};
            deltaCols = new int[]{-1, 1, -1, 1};
        } else {
            int forwardDirection = (selectedColor == 0) ? 1 : -1;
            deltaRows = new int[]{forwardDirection, forwardDirection};
            deltaCols = new int[]{-1, 1};
        }
        // Iterate over possible capture moves
        for (int i = 0; i < deltaRows.length; i++) {
            int captureRow = selectedRow + deltaRows[i];
            int captureCol = selectedCol + deltaCols[i];
            int newRow = captureRow + deltaRows[i];
            int newCol = captureCol + deltaCols[i];

            // Check if the new position and capture positions are within the board bounds
            if (isValidCell(newRow, newCol) && isValidCell(captureRow, captureCol)) {
                ImageView targetCell = cells[newRow][newCol];
                ImageView captureCell = cells[captureRow][captureCol];

                // Check if the target cell contains an opponent's pawn and the capture cell is empty
                if (board.hasPawn(captureCell) && !board.hasPawn(targetCell) && ((PawnInfo) captureCell.getTag()).getPawnColor() != selectedColor) {
                    return targetCell;
                }
            }
        }
        return null;
    }

    private boolean isValidCell(int row, int col) {
        return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE;
    }
}
