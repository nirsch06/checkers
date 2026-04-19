package com.example.checkergame;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.modle.Board;
import com.example.modle.CheckersAI;
import com.example.modle.Move;
import com.example.modle.PawnInfo;
import com.google.firebase.firestore.FirebaseFirestore;

public class GameAgainstAi extends AppCompatActivity {
    private static final int BOARD_SIZE = 8;

    private ImageView[][] cells = new ImageView[BOARD_SIZE][BOARD_SIZE];
    private int depth;
    private int currentPlayer;
    private int botColor;
    private Board board;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    @Override
    public void onBackPressed() {
        // Leave this method empty to prevent navigation using the system back button
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_ai_board);

        initializeGame();
        setUpSurrenderButtons();
    }

    private void initializeGame() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("level")) {
            depth = intent.getIntExtra("level", 0);
        }
        String selectedColor = intent.getStringExtra("selectedColor");
        if ("white".equals(selectedColor)) {
            setUpBoardAndPawns();
            this.board = new Board(cells, false);
            currentPlayer = 1;
            botColor = 0;
        } else {
            setUpBoardAndPawnsReverse();
            this.board = new Board(cells, true);
            currentPlayer = 0;
            botColor = 1;
        }
        if (botColor == 1) {
            Handler handler = new Handler(Looper.getMainLooper());
            handler.postDelayed(() -> makeBotMove(), 5000); // 5-second delay
        }

    }

    private void setUpBoardAndPawns() {
        GridLayout gameBoard = findViewById(R.id.gameBoardAi);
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
                cell.setOnClickListener(v -> clickOnAcell(cell));

                gameBoard.addView(cell);
                cells[row][col] = cell;
            }
        }
    }

    private void setUpBoardAndPawnsReverse() {
        GridLayout gameBoard = findViewById(R.id.gameBoardAi);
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
                    pieceResource = row < 3 ? R.drawable.light_piece : R.drawable.dark_piece;
                    pawnInfo = new PawnInfo(row, col, pieceResource);
                }
                cell.setImageResource(pieceResource);
                cell.setTag(pawnInfo);
                cell.setOnClickListener(v -> clickOnAcell(cell));

                gameBoard.addView(cell);
                cells[row][col] = cell;
            }
        }
    }


    private void clickOnAcell(ImageView cell) {
        currentPlayer = board.getCurrentPlayer();

        if (currentPlayer == botColor)
            return;
        selectPawn(cell);
    }

    private void selectPawn(ImageView cell) {
        board.onClick(cell);
        currentPlayer = board.getCurrentPlayer();
        switchPlayerAndHandleDatabase();

        cells = board.getCells();

        if (board.getWinner() != 10)
            gameOver(board.getWinner());
        if (currentPlayer == botColor) {
            makeBotMove();
        }
    }

    private void makeBotMove() {
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                CheckersAI checkersAI = new CheckersAI(board, botColor, depth);

                Move botMove = checkersAI.generateMove(board);

                if (botMove != null) {
                    ImageView sourceCell = board.getCells()[botMove.getSourceRow()][botMove.getSourceCol()];
                    ImageView targetCell = board.getCells()[botMove.getTargetRow()][botMove.getTargetCol()];

                    if (sourceCell != null && targetCell != null) {
                        board.onClick(sourceCell);
                        board.onClick(targetCell);

                        while (board.hasCaptureMoves(targetCell, ((PawnInfo) targetCell.getTag()).isKing())) {
                            Move nextCaptureMove = checkersAI.generateMoveMustCapture(targetCell, ((PawnInfo) targetCell.getTag()).isKing());
                            if (nextCaptureMove != null) {
                                targetCell = cells[nextCaptureMove.getTargetRow()][nextCaptureMove.getTargetCol()];
                                board.onClick(targetCell);
                            } else {
                                break;
                            }
                        }
                    } else {
                        Log.e("BotMove", "Source cell or target cell is null");
                    }
                } else {
                    Log.e("BotMove", "Bot move is null");
                }
                currentPlayer = botColor ^ 1;
                switchPlayerAndHandleDatabase();

            }
        }, 500); // Initial delay before the first move

    }

    private void setUpSurrenderButtons() {
        Button surrenderButtonWhite = findViewById(R.id.buttonSurrenderBottom);

        surrenderButtonWhite.setOnClickListener(v -> handleSurrender(botColor));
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
            gameOver(playerColor); // Handle surrender logic here
        });

        btnNo.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void gameOver(int winner)   {
        String message;
        Intent returnIntent = new Intent();

        if (winner == botColor) {
            message = "The bot won!";
            returnIntent.putExtra("result", "lose");
        } else if (winner == (botColor ^ 1)) {
            message = "You won!";
            returnIntent.putExtra("result", "win");
        } else {
            message = "It's a draw!";
            returnIntent.putExtra("result", "draw");
        }

        setResult(RESULT_OK, returnIntent);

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
            finish(); // Close the activity or perform any other action
        });
        dialog.setCancelable(false); // Make the dialog non-cancelable
        dialog.show();
    }

    private void switchPlayerAndHandleDatabase() {
        updateCurrentPlayerImageView();
    }

    private void updateCurrentPlayerImageView() {
        int currentPlayerDrawable = currentPlayer == 0 ? R.drawable.dark_king_piece : R.drawable.light_king_piece;
        ImageView imageView = findViewById(R.id.imageView);
        imageView.setImageResource(currentPlayerDrawable);
    }
}
