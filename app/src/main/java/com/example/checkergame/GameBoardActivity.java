package com.example.checkergame;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.modle.Board;
import com.example.modle.PawnInfo;

public class GameBoardActivity extends AppCompatActivity {

    private static final int BOARD_SIZE = 8;

    private ImageView[][] cells = new ImageView[BOARD_SIZE][BOARD_SIZE];
    private Board board;

    @Override
    public void onBackPressed() {
        // Leave this method empty to prevent navigation using the system back button
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_board);

        initializeGame();
        setUpSurrenderButtons();
    }

    private void initializeGame() {
        setUpBoardAndPawns();
        this.board = new Board(cells);
    }

    private void selectPawn(ImageView cell) {
        board.onClick(cell);
        cells = board.getCells();
        if (board.getWinner() != 10)
            gameOver(board.getWinner());
    }

    private void setUpBoardAndPawns() {
        GridLayout gameBoard = findViewById(R.id.gameBoard);
        gameBoard.setColumnCount(BOARD_SIZE);
        gameBoard.setRowCount(BOARD_SIZE);

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                ImageView cell = new ImageView(this);

                int cellSize = getResources().getDisplayMetrics().widthPixels / BOARD_SIZE;
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = cellSize;
                params.height = cellSize;
                cell.setLayoutParams(params);

                if ((row + col) % 2 == 0) {
                    cell.setBackgroundColor(Color.BLACK);
                } else {
                    cell.setBackgroundColor(Color.rgb(255, 228, 181));
                }

                PawnInfo pawnInfo = new PawnInfo(row, col, -1);
                cell.setTag(pawnInfo);
                int pieceResource = -1;
                if ((row < 3 || row > 4) && (row + col) % 2 == 0) {
                    pieceResource = row < 3 ? R.drawable.dark_piece : R.drawable.light_piece;
                    pawnInfo = new PawnInfo(row, col, pieceResource);
                }
                cell.setImageResource(pieceResource);
                cell.setTag(pawnInfo);
                cell.setOnClickListener(v -> selectPawn(cell));

                gameBoard.addView(cell);
                cells[row][col] = cell;
            }
        }
    }

    private void setUpSurrenderButtons() {
        Button surrenderButtonBlack = findViewById(R.id.buttonSurrenderTop);
        Button surrenderButtonWhite = findViewById(R.id.buttonSurrenderBottom);

        surrenderButtonBlack.setOnClickListener(v -> handleSurrender(0));
        surrenderButtonWhite.setOnClickListener(v -> handleSurrender(1));
    }

    private void handleSurrender(int playerColor) {
        showSurrenderConfirmationDialog(playerColor);
    }

    private void showSurrenderConfirmationDialog(int playerColor) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.CheckersDialog);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_confirm_surrender, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        Button btnYes = dialogView.findViewById(R.id.btn_yes);
        Button btnNo = dialogView.findViewById(R.id.btn_no);

        btnYes.setOnClickListener(v -> {
            dialog.dismiss();
            gameOver(playerColor == 0 ? 1 : 0);
        });

        btnNo.setOnClickListener(v -> dialog.dismiss());

        dialog.setOnShowListener(dialogInterface -> {
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.85),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        });

        dialog.setCancelable(false);
        dialog.show();
    }

    private void gameOver(int winner) {
        String message = (winner == 0) ? "Black player wins!" : (winner == 1) ? "White player wins!" : "It's a draw!";
        showGameOverDialog(message);
    }

    private void showGameOverDialog(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.CheckersDialog);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.custom_game_result_dialog, null);
        builder.setView(dialogView);

        TextView tvGameOverMessage = dialogView.findViewById(R.id.tv_result_message);
        tvGameOverMessage.setText(message);

        AlertDialog dialog = builder.create();
        dialogView.findViewById(R.id.btn_ok).setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });

        dialog.setOnShowListener(dialogInterface -> {
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.85),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        });

        dialog.setCancelable(false);
        dialog.show();
    }
}
