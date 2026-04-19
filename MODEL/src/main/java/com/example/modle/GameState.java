package com.example.modle;

import android.util.Log;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.List;

public class GameState {
    private static final int EMPTY = -1;
    private static final int PLAYER1_PAWN = 1;
    private static final int PLAYER2_PAWN = 2;
    private static final int PLAYER1_KING = 3;
    private static final int PLAYER2_KING = 4;

    private static final int BOARD_SIZE = 8;

    private int[][] cells;
    private int currentPlayer;

    public GameState(Board board) {
        this.cells = new int[BOARD_SIZE][BOARD_SIZE];
        ImageView[][] boardCells = board.getCells();

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                ImageView cell = boardCells[row][col];
                PawnInfo pawnInfo = (PawnInfo) cell.getTag();
                cells[row][col] = EMPTY;

                if (pawnInfo != null) {
                    if (pawnInfo.getPawnColor() == 0) {
                        if (pawnInfo.isKing()) {
                            cells[row][col] = PLAYER1_KING;
                        } else {
                            cells[row][col] = PLAYER1_PAWN;
                        }
                    }
                    else if(pawnInfo.getPawnColor() == 1) {
                        if (pawnInfo.isKing()) {
                            cells[row][col] = PLAYER2_KING;
                        } else {
                            cells[row][col] = PLAYER2_PAWN;
                        }

                    }
                }
            }
        }

        this.currentPlayer = board.getCurrentPlayer();
    }
    public GameState(int[][] board,int currentPlayer) {
        this.cells=copyCells(board);
        this.currentPlayer =currentPlayer;
    }
    public GameState(GameState gs) {
        this.cells = gs.copyCells(gs.getCells());

        this.currentPlayer = gs.getCurrentPlayer();
    }

    public boolean isTerminal() {
        return !hasPawns(currentPlayer) || !hasMoves(currentPlayer) || !hasPawns(currentPlayer ^ 1) || !hasMoves(currentPlayer ^ 1);
    }

    public Move[] getMoves() {
        List<Move> validMoveCells = new ArrayList<>();

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                int cell = cells[row][col];
                if (cell != EMPTY && getPlayerColor(cell) == currentPlayer) {
                    boolean isKing = isKing(cell);

                    // Check for capture moves
                    Move captureMove = getCaptureMove(row, col, isKing);
                    if (captureMove != null) {
                        // Add capture move to the list of moves
                        validMoveCells.add(captureMove);
                    }

                    // Check for valid moves
                    Move validMove = getValidMove(row, col, isKing);
                    if (validMove != null) {
                        // Add valid move to the list of moves
                        validMoveCells.add(validMove);
                    }
                }
            }
        }

        // Convert list of moves to array and return
        return validMoveCells.toArray(new Move[0]);
    }

    public GameState applyMove(Move move) {
        // Clone the current board to create a new board with the move applied

        // Get the source and target cells of the move
        int sourceRow = move.getSourceRow();
        int sourceCol = move.getSourceCol();
        int targetRow = move.getTargetRow();
        int targetCol = move.getTargetCol();

        // Perform the move
        cells[targetRow][targetCol] = cells[sourceRow][sourceCol];
        cells[sourceRow][sourceCol] = EMPTY;
        return new GameState(copyCells(cells),currentPlayer^1);

    }

    private int[][] copyCells(int[][] cells) {
        int[][] copiedCells = new int[cells.length][cells[0].length];

        for (int row = 0; row < cells.length; row++) {
            System.arraycopy(cells[row], 0, copiedCells[row], 0, cells[row].length);
        }

        return copiedCells;
    }

    public boolean hasMoves(int playerColor) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                int cell = cells[row][col];
                if (cell != EMPTY && getPlayerColor(cell) == playerColor) {
                    if (hasValidMove(row, col, isKing(cell))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean hasPawns(int playerColor) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                int cell = cells[row][col];
                if (cell != EMPTY && getPlayerColor(cell) == playerColor) {
                    return true;
                }
            }
        }
        return false;
    }

    // Utility methods to be implemented

    public Move getCaptureMove(int row, int col, boolean king) {
        int selectedPawn = cells[row][col];
        int selectedColor = getPlayerColor(selectedPawn);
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
            int captureRow = row + deltaRows[i];
            int captureCol = col + deltaCols[i];
            int newRow = captureRow + deltaRows[i];
            int newCol = captureCol + deltaCols[i];

            // Check if the new position and capture positions are within the board bounds
            if (isValidCell(newRow, newCol) && isValidCell(captureRow, captureCol)) {
                int targetCell = cells[newRow][newCol];
                int captureCell = cells[captureRow][captureCol];

                // Check if the target cell contains an opponent's pawn and the capture cell is empty
                if (hasPawn(captureCell) && !hasPawn(targetCell) && getPlayerColor(captureCell) != selectedColor) {
                    // Return the capture move
                    return new Move(row, col, newRow, newCol);
                }
            }
        }
        return null;
    }

    public Move getValidMove(int row, int col, boolean king) {
        int[] deltaRows;
        int[] deltaCols;
        if (king) {
            // Define the delta rows and columns for capturing moves in all diagonal directions
            deltaRows = new int[]{-1, -1, 1, 1};
            deltaCols = new int[]{-1, 1, -1, 1};
        } else {
            int selectedPawn = cells[row][col];
            int selectedColor = getPlayerColor(selectedPawn);
            int forwardDirection = (selectedColor == 0) ? 1 : -1;

            deltaRows = new int[]{forwardDirection, forwardDirection};
            deltaCols = new int[]{-1, 1};
        }

        for (int i = 0; i < deltaRows.length; i++) {
            int newRow = row + deltaRows[i];
            int newCol = col + deltaCols[i];

            if (isValidCell(newRow, newCol)) {
                int targetCell = cells[newRow][newCol];

                if (targetCell == EMPTY) {
                    // Return the valid move
                    return new Move(row, col, newRow, newCol);
                }
            }
        }
        return null;
    }
    private boolean isValidCell(int row, int col) {
        return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE;
    }
    public boolean hasPawn(int cell) {
        return cell != EMPTY;
    }


    public boolean hasValidMove(int row, int col, boolean king) {
        int selectedColor = cells[row][col];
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

        for (int i = 0; i < deltaRows.length; i++) {
            int newRow = row + deltaRows[i];
            int newCol = col + deltaCols[i];

            if (isValidCell(newRow, newCol)) {
                int targetCell = cells[newRow][newCol];

                if (targetCell == 0) {
                    return true;
                }
            }
        }
        return hasCaptureMoves(row, col, king);
    }
    public boolean hasCaptureMoves(int row, int col, boolean king) {
        int selectedColor = getPlayerColor(cells[row][col]);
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
            int captureRow = row + deltaRows[i];
            int captureCol = col + deltaCols[i];
            int newRow = captureRow + deltaRows[i];
            int newCol = captureCol + deltaCols[i];

            // Check if the new position and capture positions are within the board bounds
            if (isValidCell(newRow, newCol) && isValidCell(captureRow, captureCol)) {
                int targetCell = cells[newRow][newCol];
                int captureCell = cells[captureRow][captureCol];

                // Check if the target cell contains an opponent's pawn and the capture cell is empty
                if (hasPawn(captureCell) && !hasPawn(targetCell) && (captureCell != selectedColor)) {
                    // Highlight the capture cell in red
                    return true;
                }
            }
        }
        return false;
    }
    public int countPawns(int playerColor) {
        int count = 0;
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                int cellValue = cells[row][col];
                if (cellValue != EMPTY && getColor(cellValue) == playerColor && cellValue != PLAYER1_KING && cellValue != PLAYER2_KING) {
                    count++;
                }
            }
        }
        return count;
    }

    public int countKings(int playerColor) {
        int count = 0;
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                int cellValue = cells[row][col];
                if (cellValue != EMPTY && getColor(cellValue) == playerColor && (cellValue == PLAYER1_KING || cellValue == PLAYER2_KING)) {
                    count++;
                }
            }
        }
        return count;
    }
    public boolean hasCaptureMoves(int playerColor) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                int cell = cells[row][col];
                if (cell != EMPTY && getPlayerColor(cell) == playerColor) {
                    if (hasCaptureMoves(row, col, isKing(cell))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private int getColor(int cellValue) {
        switch (cellValue) {
            case PLAYER1_PAWN:
            case PLAYER1_KING:
                return 0; // Assuming 0 represents color for player 1
            case PLAYER2_PAWN:
            case PLAYER2_KING:
                return 1; // Assuming 1 represents color for player 2
            default:
                return -1; // No color or invalid value
        }
    }

    private boolean isKing(int cell) {
        return cell == PLAYER1_KING || cell == PLAYER2_KING;
    }

    private int getPlayerColor(int cell) {
        return (cell == PLAYER1_PAWN || cell == PLAYER1_KING) ? 0 : 1;
    }
    public void logBoardState() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                int cellValue = cells[row][col];
                    Log.d("BoardState", "Cell [" + row + "][" + col + "]: Pawn Color = " + cellValue);
            }
        }
    }

    public int[][] getCells() {
        return cells;
    }

    public void setCells(int[][] cells) {
        this.cells = cells;
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(int currentPlayer) {
        this.currentPlayer = currentPlayer;
    }
}
