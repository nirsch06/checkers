package com.example.modle;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.List;

public class Board {

    public static final int BOARD_SIZE = 8;
    private boolean mustCapture = false;
    private List<ImageView> validMoveCells = new ArrayList<>();
    boolean CurrentPieceIsking=false;
    private ImageView previousSelectedPawn = null;
    private int currentPlayer;
    private ImageView[][] cells;
    private int[][] cellBackgroundColors = initializeCellBackgroundColors();
    private int winner=10;
    private int diraction;
    public Board(ImageView[][] cells) {
        this.cells=cells;
        currentPlayer = 1;
        diraction=0;
    }
    public Board(ImageView[][] cells,boolean oppisite){
        this.cells=cells;
        currentPlayer = 1;
        if(oppisite)
            diraction=1;
        else
            diraction=0;
    }
    private int[][] initializeCellBackgroundColors() {
        int[][] cellBackgroundColors2 = new int[BOARD_SIZE][BOARD_SIZE];
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                if ((row + col) % 2 == 0) {
                    cellBackgroundColors2[row][col] = Color.BLACK;
                } else {
                    cellBackgroundColors2[row][col] = Color.rgb(255, 228, 181);
                }
            }
        }
        return cellBackgroundColors2;
    }
    public void onClick(ImageView cell) {
        if(mustCapture) {
            PawnInfo previousPawnInfo = (PawnInfo) previousSelectedPawn.getTag();
            if (((ColorDrawable) cell.getBackground()).getColor() == Color.RED) {
                capturePawn(cell, previousPawnInfo.isKing());
                resetAvailableMoves();
                if (hasCaptureMoves(cell,CurrentPieceIsking)){
                    mustCapture = true;
                    highlightCaptureMoves(cell,CurrentPieceIsking);
                    previousSelectedPawn = cell;
                    return;
                }
                mustCapture=false;
                previousSelectedPawn = null;
                switchPlayer();
            }
            return;
        }
        if (hasPawn(cell)) {
            // Check if the pawn is a king
            PawnInfo selectedPawnInfo = (PawnInfo) cell.getTag();
            if (selectedPawnInfo.isKing()) {
                // If the pawn is a king, call selectPawn_KING method
                CurrentPieceIsking=true;
            }
            else{
                CurrentPieceIsking=false;
            }
        }

        if (previousSelectedPawn != null) {
            PawnInfo previousPawnInfo = (PawnInfo) previousSelectedPawn.getTag();
            if (((ColorDrawable) cell.getBackground()).getColor() == Color.RED) {
                capturePawn(cell,previousPawnInfo.isKing());
                resetAvailableMoves();
                if(hasCaptureMoves(cell,CurrentPieceIsking)){
                    mustCapture=true;
                    highlightCaptureMoves(cell,CurrentPieceIsking);
                    previousSelectedPawn = cell;
                    return;
                }
                mustCapture=false;
                previousSelectedPawn = null;
                switchPlayer();
            }
            else if (((ColorDrawable) cell.getBackground()).getColor() == Color.YELLOW) {
                // Move the pawn to the clicked cell
                movePawnToCell(cell,previousPawnInfo.isKing());
                // Reset available moves after moving the pawn
                resetAvailableMoves();
                previousSelectedPawn = null;
                switchPlayer();

            }
            else {
                previousSelectedPawn.setImageResource(previousPawnInfo.getPieceResource());
                resetAvailableMoves();
                if (!hasPawn(cell)||(hasPawn(cell) && ((PawnInfo)cell.getTag()).getPawnColor()!=currentPlayer))
                    return;
                if(CurrentPieceIsking){
                    cell.setImageResource(getPressedKingPieceResource(((PawnInfo) cell.getTag()).getPawnColor()));
                    highlightValidMoves(cell,CurrentPieceIsking);
                }
                else {
                    cell.setImageResource(getPressedPieceResource(((PawnInfo) cell.getTag()).getPawnColor()));
                    highlightValidMoves(cell,CurrentPieceIsking);
                }
                // Set the clicked cell as the previously selected pawn
                previousSelectedPawn = cell;
            }
            // Reset the previously selected pawn
            return;
        }
        if (!hasPawn(cell)||(hasPawn(cell) && ((PawnInfo)cell.getTag()).getPawnColor()!=currentPlayer)) {
            return;
        }
        if(previousSelectedPawn!=null) {
            // Reset the image of the previously selected pawn
            PawnInfo previousPawnInfo = (PawnInfo) previousSelectedPawn.getTag();
            previousSelectedPawn.setImageResource(previousPawnInfo.getPieceResource());
            resetAvailableMoves();
        }
        // Check if the clicked cell contains a pawn
        if (hasPawn(cell)) {
            // Change the image of the clicked pawn to indicate selection
            if(CurrentPieceIsking){
                cell.setImageResource(getPressedKingPieceResource(((PawnInfo) cell.getTag()).getPawnColor()));
                highlightValidMoves(cell,CurrentPieceIsking);
            }
            else {
                cell.setImageResource(getPressedPieceResource(((PawnInfo) cell.getTag()).getPawnColor()));
                highlightValidMoves(cell,CurrentPieceIsking);
            }
            previousSelectedPawn = cell;
        }
    }
    public boolean hasPawns(int playerColor) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                ImageView cell = cells[row][col];
                if (hasPawn(cell) && ((PawnInfo) cell.getTag()).getPawnColor() == playerColor) {
                    return true;
                }
            }
        }
        return false;
    }
    public boolean hasMoves(int playerColor) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                ImageView cell = cells[row][col];
                if (hasPawn(cell) && ((PawnInfo) cell.getTag()).getPawnColor() == playerColor) {
                    if (hasValidMove(cell, ((PawnInfo) cell.getTag()).isKing())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean isValidCell(int row, int col) {
        return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE;
    }
    public boolean hasPawn(ImageView cell) {
        PawnInfo pawnInfo = (PawnInfo) cell.getTag();
        return pawnInfo != null && pawnInfo.getPawnColor() != -1;
    }

    public ImageView[][] getCells() {return cells;
    }
    public boolean hasCaptureMoves(ImageView cell,boolean king)  {
        // Get the position and color of the selected pawn
        PawnInfo selectedPawnInfo = (PawnInfo) cell.getTag();
        int selectedRow = selectedPawnInfo.getRow();
        int selectedCol = selectedPawnInfo.getCol();
        int selectedColor = selectedPawnInfo.getPawnColor();
        int[] deltaRows;
        int[] deltaCols;
        if(king) {
            // Define the delta rows and columns for capturing moves in all diagonal directions
            deltaRows = new int[]{-1, -1, 1, 1};
            deltaCols = new int[]{-1, 1, -1, 1};
        }
        else{
            int forwardDirection = (selectedColor == diraction) ? 1 : -1;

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
                if (hasPawn(captureCell)  && !hasPawn(targetCell) && ((PawnInfo)captureCell.getTag()).getPawnColor() != selectedColor) {
                    // Highlight the capture cell in red
                    return true;
                }
            }
        }
        return false;
    }
    public boolean hasValidMove(ImageView cell, boolean king) {
        PawnInfo selectedPawnInfo = (PawnInfo) cell.getTag();
        int selectedPawnRow = selectedPawnInfo.getRow();
        int selectedPawnCol = selectedPawnInfo.getCol();
        int selectedColor = selectedPawnInfo.getPawnColor();

        int[] deltaRows;
        int[] deltaCols;
        if (king) {
            // Define the delta rows and columns for capturing moves in all diagonal directions
            deltaRows = new int[]{-1, -1, 1, 1};
            deltaCols = new int[]{-1, 1, -1, 1};
        } else {
            int forwardDirection = (selectedColor == diraction) ? 1 : -1;

            deltaRows = new int[]{forwardDirection, forwardDirection};
            deltaCols = new int[]{-1, 1};

        }

        for (int i = 0; i < deltaRows.length; i++) {
            int newRow = selectedPawnRow + deltaRows[i];
            int newCol = selectedPawnCol + deltaCols[i];

            if (isValidCell(newRow, newCol)) {
                ImageView targetCell = cells[newRow][newCol];
                PawnInfo targetPawnInfo = (PawnInfo) targetCell.getTag();

                if (targetPawnInfo != null && targetPawnInfo.getPawnColor() == -1) {
                    return true;
                }
            }
        }
        return hasCaptureMoves(cell,king);
    }
    private void resetAvailableMoves() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                if ((row + col) % 2 == 0) {
                    cells[row][col].setBackgroundColor(cellBackgroundColors[row][col]);
                }
            }
        }
    }
    private void highlightValidMoves(ImageView cell,boolean king) {
        resetAvailableMoves();
        validMoveCells.clear();

        PawnInfo selectedPawnInfo = (PawnInfo) cell.getTag();
        int selectedPawnRow = selectedPawnInfo.getRow();
        int selectedPawnCol = selectedPawnInfo.getCol();
        int selectedColor = selectedPawnInfo.getPawnColor();

        int[] deltaRows;
        int[] deltaCols;
        if(king) {
            // Define the delta rows and columns for capturing moves in all diagonal directions
            deltaRows = new int[]{-1, -1, 1, 1};
            deltaCols = new int[]{-1, 1, -1, 1};
        }
        else{
            int forwardDirection = (selectedColor == diraction) ? 1 : -1;

            deltaRows = new int[]{forwardDirection, forwardDirection};
            deltaCols = new int[]{-1, 1};

        }

        for (int i = 0; i < deltaRows.length; i++) {
            int newRow = selectedPawnRow + deltaRows[i];
            int newCol = selectedPawnCol + deltaCols[i];

            if (isValidCell(newRow, newCol)) {
                ImageView targetCell = cells[newRow][newCol];
                PawnInfo targetPawnInfo = (PawnInfo) targetCell.getTag();

                if (targetPawnInfo != null && targetPawnInfo.getPawnColor() == -1) {
                    targetCell.setBackgroundColor(Color.YELLOW);
                    validMoveCells.add(targetCell);
                }
            }
        }
        highlightCaptureMoves( cell,king);
    }
    private void highlightCaptureMoves(ImageView cell,boolean king)  {
        // Get the position and color of the selected pawn
        PawnInfo selectedPawnInfo = (PawnInfo) cell.getTag();
        int selectedRow = selectedPawnInfo.getRow();
        int selectedCol = selectedPawnInfo.getCol();
        int selectedColor = selectedPawnInfo.getPawnColor();
        int[] deltaRows;
        int[] deltaCols;
        if(king) {
            // Define the delta rows and columns for capturing moves in all diagonal directions
            deltaRows = new int[]{-1, -1, 1, 1};
            deltaCols = new int[]{-1, 1, -1, 1};
        }
        else{
            int forwardDirection = (selectedColor == diraction) ? 1 : -1;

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
                if (hasPawn(captureCell)  && !hasPawn(targetCell) && ((PawnInfo)captureCell.getTag()).getPawnColor() != selectedColor) {
                    // Highlight the capture cell in red
                    targetCell.setBackgroundColor(Color.RED);
                }
            }
        }
    }

    public int getPressedPieceResource(int originalDrawableId) {
        if (originalDrawableId == 0) {
            return R.drawable.dark_piece_pressed;
        } else if (originalDrawableId == 1) {
            return R.drawable.light_piece_pressed;
        }
        return originalDrawableId;
    }
    public int getPressedKingPieceResource(int originalDrawableId) {
        if (originalDrawableId == 0) {
            return R.drawable.dark_king_piece_pressed;
        } else if (originalDrawableId == 1) {
            return R.drawable.light_king_piece_pressed;
        }
        return originalDrawableId;
    }
    public int getKingPieceResource(int originalDrawableId) {
        if (originalDrawableId == 0) {
            return R.drawable.dark_king_piece;
        } else if (originalDrawableId == 1) {
            return R.drawable.light_king_piece;
        }
        return originalDrawableId;
    }
    private void capturePawn(ImageView targetCell,boolean king) {
        // Get the information of the previous and destination cells
        PawnInfo previousPawnInfo = (PawnInfo) previousSelectedPawn.getTag();
        PawnInfo destinationPawnInfo = (PawnInfo) targetCell.getTag();

        if(destinationPawnInfo.getRow()==0||destinationPawnInfo.getRow()==BOARD_SIZE-1||king) {
            destinationPawnInfo.setKing(true);
            targetCell.setImageResource(getKingPieceResource(previousPawnInfo.getPawnColor()));
            destinationPawnInfo.setPieceResource(getKingPieceResource(previousPawnInfo.getPawnColor()));
        }
        else {
            // Update destination cell with the pawn
            targetCell.setImageResource(previousPawnInfo.getPieceResource());
            destinationPawnInfo.setPieceResource(previousPawnInfo.getPieceResource());
        }
        // Reset previous cell to empty
        previousSelectedPawn.setImageResource(android.R.color.transparent);
        previousSelectedPawn.setTag(new PawnInfo(previousPawnInfo.getRow(), previousPawnInfo.getCol(), -1));


        // Calculate the row and column of the pawn to be captured
        int capturedRow = (previousPawnInfo.getRow() + destinationPawnInfo.getRow()) / 2;
        int capturedCol = (previousPawnInfo.getCol() + destinationPawnInfo.getCol()) / 2;

        // Remove the captured pawn from the board
        cells[capturedRow][capturedCol].setImageResource(android.R.color.transparent);
        cells[capturedRow][capturedCol].setTag(new PawnInfo(capturedRow, capturedCol, -1));




        // Update the previously selected pawn
        previousSelectedPawn = null;
    }
    private void movePawnToCell(ImageView targetCell,boolean king) {
        // Get the information of the previous and destination cells
        PawnInfo previousPawnInfo = (PawnInfo) previousSelectedPawn.getTag();
        PawnInfo destinationPawnInfo = (PawnInfo) targetCell.getTag();

        if(destinationPawnInfo.getRow()==0||destinationPawnInfo.getRow()==BOARD_SIZE-1||king) {
            destinationPawnInfo.setKing(true);
            targetCell.setImageResource(getKingPieceResource(previousPawnInfo.getPawnColor()));
            destinationPawnInfo.setPieceResource(getKingPieceResource(previousPawnInfo.getPawnColor()));
        }
        else {
            targetCell.setImageResource(previousPawnInfo.getPieceResource());
            destinationPawnInfo.setPieceResource(previousPawnInfo.getPieceResource());
        }
        // Reset previous cell to empty
        previousSelectedPawn.setImageResource(android.R.color.transparent);
        previousSelectedPawn.setTag(new PawnInfo(previousPawnInfo.getRow(), previousPawnInfo.getCol(), -1));


        // Update reference to previously selected pawn
        previousSelectedPawn = null;
    }
    public void switchPlayer() {
        currentPlayer = (currentPlayer == 0) ? 1 : 0;
        if(!hasPawns(currentPlayer)) {
            setWinner((currentPlayer == 0) ? 1: 0);
        }
        else if(!hasMoves(currentPlayer)) {
            setWinner(-1);
        }

    }

    public Move[] getMoves() {
        List<Move> validMoveCells = new ArrayList<>();
        ImageView[][] board=this.cells;

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                ImageView cell = board[row][col];
                PawnInfo pawnInfo = (PawnInfo) cell.getTag();

                if (pawnInfo != null && pawnInfo.getPawnColor() == currentPlayer) {
                    boolean isKing = pawnInfo.isKing();


                    // Check for capture moves
                    ImageView captureMoveCell = getCaptureMoves(cell, isKing);
                    if (captureMoveCell != null) {
                        // Add capture move to the list of moves
                        validMoveCells.add(new Move(row, col, ((PawnInfo)captureMoveCell.getTag()).getRow(), ((PawnInfo)captureMoveCell.getTag()).getCol()));
                    }

                    // Check for valid moves
                    ImageView validMoveCell = getValidMove(cell, isKing);
                    if (validMoveCell != null) {
                        // Add valid move to the list of moves
                        validMoveCells.add(new Move(row, col, ((PawnInfo)validMoveCell.getTag()).getRow(), ((PawnInfo)validMoveCell.getTag()).getCol()));
                    }

                }
            }
        }

        // Convert list of moves to array and return
        return validMoveCells.toArray(new Move[0]);
    }
    private ImageView getCaptureMoves(ImageView cell,boolean king)  {
        // Get the position and color of the selected pawn
        PawnInfo selectedPawnInfo = (PawnInfo) cell.getTag();
        int selectedRow = selectedPawnInfo.getRow();
        int selectedCol = selectedPawnInfo.getCol();
        int selectedColor = selectedPawnInfo.getPawnColor();
        int[] deltaRows;
        int[] deltaCols;
        if(king) {
            // Define the delta rows and columns for capturing moves in all diagonal directions
            deltaRows = new int[]{-1, -1, 1, 1};
            deltaCols = new int[]{-1, 1, -1, 1};
        }
        else{
            int forwardDirection = (selectedColor == diraction) ? 1 : -1;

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
                if (hasPawn(captureCell)  && !hasPawn(targetCell) && ((PawnInfo)captureCell.getTag()).getPawnColor() != selectedColor) {
                    // Highlight the catpure cell in red
                    return targetCell;
                }
            }

        }
        return null;
    }
    private ImageView getValidMove(ImageView cell, boolean king) {
        PawnInfo selectedPawnInfo = (PawnInfo) cell.getTag();
        int selectedPawnRow = selectedPawnInfo.getRow();
        int selectedPawnCol = selectedPawnInfo.getCol();
        int selectedColor = selectedPawnInfo.getPawnColor();

        int[] deltaRows;
        int[] deltaCols;
        if (king) {
            // Define the delta rows and columns for capturing moves in all diagonal directions
            deltaRows = new int[]{-1, -1, 1, 1};
            deltaCols = new int[]{-1, 1, -1, 1};
        } else {
            int forwardDirection = (selectedColor == diraction) ? 1 : -1;

            deltaRows = new int[]{forwardDirection, forwardDirection};
            deltaCols = new int[]{-1, 1};

        }

        for (int i = 0; i < deltaRows.length; i++) {
            int newRow = selectedPawnRow + deltaRows[i];
            int newCol = selectedPawnCol + deltaCols[i];

            if (isValidCell(newRow, newCol)) {
                ImageView targetCell = cells[newRow][newCol];
                PawnInfo targetPawnInfo = (PawnInfo) targetCell.getTag();

                if (targetPawnInfo != null && targetPawnInfo.getPawnColor() == -1) {
                    return targetCell;
                }
            }
        }
        return null;
    }
    public int getWinner() {
        return winner;
    }

    public void setWinner(int winner) {
        this.winner = winner;
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public boolean isTerminal() {
        return !hasPawns(currentPlayer) || !hasMoves(currentPlayer) || !hasPawns(currentPlayer ^ 1) || !hasMoves(currentPlayer ^ 1);
    }

    public void setCurrentPlayer(int currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public boolean getMustCapture() {
        return mustCapture;
    }

    public void setMustCapture(boolean mustCapture) {
        this.mustCapture = mustCapture;
    }
}

