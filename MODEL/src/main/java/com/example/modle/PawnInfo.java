package com.example.modle;

public class PawnInfo {
    // Constants representing colors
    public static final int COLOR_BLACK = 0;
    public static final int COLOR_WHITE = 1;

    private int row;
    private int col;
    private int pieceResource;
    private boolean isKing;

    public PawnInfo(int row, int col, int pieceResource, boolean isKing) {
        this.row = row;
        this.col = col;
        this.pieceResource = pieceResource;
        this.isKing = isKing;
    }

    public PawnInfo(int row, int col, int pieceResource) {
        this.row = row;
        this.col = col;
        this.pieceResource = pieceResource;
        this.isKing=false;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public int getPieceResource() {

        return pieceResource;
    }

    public void setPieceResource(int pieceResource) {
        this.pieceResource = pieceResource;
    }

    public boolean isKing() {
        return isKing;
    }

    public void setKing(boolean king) {
        isKing = king;
    }

    // Method to determine the color of the pawn based on its resource ID
    public int getPawnColor() {
        if (pieceResource == R.drawable.dark_piece||pieceResource==R.drawable.dark_king_piece) {
            return 0; // Black
        } else if (pieceResource == R.drawable.light_piece||pieceResource==R.drawable.light_king_piece) {
            return 1; // White
        } else {
            return -1; // Unknown color
        }
    }

}
