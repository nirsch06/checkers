package com.example.modle;
public class Move {
    private int sourceRow;
    private int sourceCol;
    private int targetRow;
    private int targetCol;
    private boolean isCapture;


    public Move(int sourceRow, int sourceCol, int targetRow, int targetCol) {
        this.sourceRow = sourceRow;
        this.sourceCol = sourceCol;
        this.targetRow = targetRow;
        this.targetCol = targetCol;
        if(Math.abs(targetRow-sourceRow)>1)
            isCapture=true;
        else
            isCapture=false;
    }

    public boolean getIsCapture() {
        return isCapture;
    }

    public int getSourceRow() {
        return sourceRow;
    }

    public void setSourceRow(int sourceRow) {
        this.sourceRow = sourceRow;
    }

    public int getSourceCol() {
        return sourceCol;
    }

    public void setSourceCol(int sourceCol) {
        this.sourceCol = sourceCol;
    }

     public int getTargetRow() {
        return targetRow;
    }

    public void setTargetRow(int targetRow) {
        this.targetRow = targetRow;
    }

    public int getTargetCol() {
        return targetCol;
    }

    public void setTargetCol(int targetCol) {
        this.targetCol = targetCol;
    }
    @Override
    public String toString() {
        return "Move{" +
                "sourceRow=" + sourceRow +
                ", sourceCol=" + sourceCol +
                ", targetRow=" + targetRow +
                ", targetCol=" + targetCol +
                ", isCapture=" + isCapture +
                '}';
    }

}
