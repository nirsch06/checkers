package com.example.checkergame;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.modle.Board;
import com.example.modle.Move;
import com.example.modle.PawnInfo;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OnlineGameScreen extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String gameCode;
    private DocumentReference gameRef;
    private boolean isEditing = false;
    private boolean playerLeft = false;
    private String playerKey;
    private ListenerRegistration gameListener;

    private static final int BOARD_SIZE = 8;
    private int thisDevicePlayer;
    private ImageView[][] cells = new ImageView[BOARD_SIZE][BOARD_SIZE];
    private Board board;
    private int currentPlayer = 1;
    private int rivalPlayer;

    private Move move;
    private int fromRow;
    private int fromCol;
    private int toRow;
    private int toCol;

    private String userName;
    private long totalGames = 0;
    private long totalWins = 0;
    private long totalLosses = 0;
    private long draws = 0;
    private long winsInBlack = 0;
    private long winsInWhite = 0;
    private double winPercentage = 0.0;

    private long gamesAsBlack = 0;
    private long gamesAsWhite = 0;
    private long currentWinStreak = 0;
    private long highestWinStreak = 0;
    private String favoriteColor;
    private List<String> gameHistory = new ArrayList<>();
    private boolean shownDialog=false;

    @Override
    public void onBackPressed() {
        // Leave this method empty to prevent navigation using the system back button
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_board_online);
        initializeView();
    }

    private void initializeView() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Get game code from intent
        gameCode = getIntent().getStringExtra("gameCode");

        // Initialize Firestore reference
        gameRef = db.collection("games").document(gameCode);

        fetchUserProfile();
        fetchPlayerInfo();

        gameListener = gameRef.addSnapshotListener((documentSnapshot, e) -> {
            if (e != null) {
                Log.w("TAG", "Listen failed.", e);
                return;
            }

            if (documentSnapshot != null && documentSnapshot.exists()) {
                handleGameStateChange(documentSnapshot);
            } else {
                Log.d("TAG", "Current data: null");
            }
        });

        gameRef.get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Long playerCount = documentSnapshot.getLong("playerCount");
                        if (playerCount != null) {
                            if (playerCount == 1) {
                                playerKey = "player1";
                                thisDevicePlayer = 1;
                                rivalPlayer = 0;
                                initializeGame();
                            } else {
                                playerKey = "player2";
                                thisDevicePlayer = 0;
                                rivalPlayer = 1;
                                initializeGame();
                            }
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    // Handle failure
                });


        setUpSurrenderButtons();

    }

    private void fetchUserProfile() {
        String userId = mAuth.getCurrentUser().getUid();
        if (userId == null) {
            returnToLogin();
            return;
        }

        db.collection("users").document(userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            userName = document.getString("name");
                            totalGames = document.getLong("totalGames") != null ? document.getLong("totalGames") : 0L;
                            totalWins = document.getLong("totalWins") != null ? document.getLong("totalWins") : 0L;
                            totalLosses = document.getLong("totalLosses") != null ? document.getLong("totalLosses") : 0L;
                            draws = document.getLong("draws") != null ? document.getLong("draws") : 0L;
                            winsInBlack = document.getLong("winsInBlack") != null ? document.getLong("winsInBlack") : 0L;
                            winsInWhite = document.getLong("winsInWhite") != null ? document.getLong("winsInWhite") : 0L;
                            gamesAsBlack = document.getLong("gamesAsBlack") != null ? document.getLong("gamesAsBlack") : 0L;
                            gamesAsWhite = document.getLong("gamesAsWhite") != null ? document.getLong("gamesAsWhite") : 0L;
                            winPercentage = (totalGames != 0) ? (totalWins * 100.0 / totalGames) : 0.0;

                            currentWinStreak = document.getLong("currentWinStreak") != null ? document.getLong("currentWinStreak") : 0L;
                            highestWinStreak = document.getLong("highestWinStreak") != null ? document.getLong("highestWinStreak") : 0L;
                            favoriteColor = document.getString("favoriteColor") != null ? document.getString("favoriteColor") : "Unknown";
                            gameHistory = document.get("gameHistory") != null ? (List<String>) document.get("gameHistory") : new ArrayList<>();
                        }
                    } else {
                        // Handle error
                    }
                });
    }

    private void fetchPlayerInfo() {
        gameRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String player1Id = documentSnapshot.getString("player1Id");
                String player2Id = documentSnapshot.getString("player2Id");

                if (player1Id != null) {
                    fetchPlayerData(player1Id, findViewById(R.id.player1Name), findViewById(R.id.player1Image));
                }

                if (player2Id != null) {
                    fetchPlayerData(player2Id, findViewById(R.id.player2Name), findViewById(R.id.player2Image));
                }
            }
        });
    }

    private void fetchPlayerData(String playerId, TextView nameTextView, ImageView profileImageView) {
        db.collection("users").document(playerId).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String playerName = documentSnapshot.getString("name");
                String imageUrl = documentSnapshot.getString("imageUrl");

                nameTextView.setText(playerName);
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    // Load the image using Glide
                    Glide.with(this).load(imageUrl).into(profileImageView);
                } else {
                    profileImageView.setImageResource(R.drawable.default_profile_image);
                }
            }
        });
    }

    private void updateUserStats(int winner) {
        totalGames += 1;

        // Increment the count for games played as black or white
        if (thisDevicePlayer == 1) {
            gamesAsWhite += 1;
        } else {
            gamesAsBlack += 1;
        }

        if (winner == thisDevicePlayer) {
            totalWins += 1;
            currentWinStreak += 1;
            if (currentWinStreak > highestWinStreak) {
                highestWinStreak = currentWinStreak;
            }
            if (thisDevicePlayer == 1) {
                winsInBlack += 1;
            } else {
                winsInWhite += 1;
            }
        } else if (winner == rivalPlayer) {
            totalLosses += 1;
            currentWinStreak = 0; // Reset current win streak on loss
        } else {
            draws += 1;
            currentWinStreak = 0; // Reset current win streak on draw
        }

        winPercentage = (totalGames != 0) ? (totalWins * 100.0 / totalGames) : 0.0;

        // Update game history
        String gameResult = (winner == thisDevicePlayer) ? "Win" : (winner == rivalPlayer) ? "Loss" : "Draw";
        gameHistory.add(0, "Game " + totalGames + ": " + gameResult);

        // Calculate favorite color based on the most wins
        favoriteColor = (winsInWhite > winsInBlack) ? "White" : "Black";

        // Save updated profile to Firestore
        updateUserProfile(totalGames, totalWins, totalLosses, draws, winsInBlack, winsInWhite, gamesAsBlack, gamesAsWhite, currentWinStreak, highestWinStreak, favoriteColor, gameHistory);
    }

    private void updateUserProfile(long newTotalGames, long newTotalWins, long newTotalLosses, long newDraws, long newWinsInBlack, long newWinsInWhite, long newGamesAsBlack, long newGamesAsWhite, long newCurrentWinStreak, long newHighestWinStreak, String newFavoriteColor, List<String> newGameHistory) {
        String userId = mAuth.getCurrentUser().getUid();
        if (userId == null) {
            returnToLogin();
            return;
        }

        Map<String, Object> userProfile = new HashMap<>();
        userProfile.put("name", userName);
        userProfile.put("totalGames", newTotalGames);
        userProfile.put("totalWins", newTotalWins);
        userProfile.put("totalLosses", newTotalLosses);
        userProfile.put("draws", newDraws);
        userProfile.put("winsInBlack", newWinsInBlack);
        userProfile.put("winsInWhite", newWinsInWhite);
        userProfile.put("gamesAsBlack", newGamesAsBlack);
        userProfile.put("gamesAsWhite", newGamesAsWhite);
        userProfile.put("currentWinStreak", newCurrentWinStreak);
        userProfile.put("highestWinStreak", newHighestWinStreak);
        userProfile.put("favoriteColor", newFavoriteColor);
        userProfile.put("gameHistory", newGameHistory);

        db.collection("users").document(userId)
                .set(userProfile)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("OnlineGameDebug", "updateUserProfile: User profile updated successfully");
                    } else {
                        Log.e("OnlineGameDebug", "updateUserProfile: Error updating user profile", task.getException());
                    }
                });
    }

    private void setUpBoardAndPawns() {
        GridLayout gameBoard = findViewById(R.id.gameBoardOnline);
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
        GridLayout gameBoard = findViewById(R.id.gameBoardOnline);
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

    private void setUpSurrenderButtons() {
        Button surrenderButtonWhite = findViewById(R.id.buttonSurrenderBottom);

        surrenderButtonWhite.setOnClickListener(v -> handleSurrender(thisDevicePlayer));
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
            gameOver(playerColor == thisDevicePlayer ? rivalPlayer : thisDevicePlayer);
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
        gameRef.update("winner", winner)
                .addOnSuccessListener(aVoid -> checkIfPlayersLeft())
                .addOnFailureListener(e -> {
                    // Handle error
                });

        String message = (winner == thisDevicePlayer) ? "You won!" : (winner == rivalPlayer) ? "You lose!" : "It's a draw!";
        showGameOverDialog(message);
    }

    private void showGameOverDialog(String message) {
        if(shownDialog)
            return;
        shownDialog=true;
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

    private void checkIfPlayersLeft() {
        gameRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                Long playerCount = documentSnapshot.getLong("playerCount");
                if (playerCount != null && playerCount == 0) {
                    gameRef.delete();
                }
            }
        }).addOnFailureListener(e -> {
            // Handle error
        });
    }

    private void initializeGame() {
        if (thisDevicePlayer == 1) {
            setUpBoardAndPawns();  // White player
            this.board = new Board(cells, false);

        } else {
            setUpBoardAndPawnsReverse();  // Black player
            this.board = new Board(cells, true);

        }
        int tempcurrentPlayer = currentPlayer;
        currentPlayer = board.getCurrentPlayer();
        if (tempcurrentPlayer != currentPlayer) {
            updateCurrentPlayer();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (!playerLeft) {
            playerLeft(gameCode, playerKey);
            playerLeft = true;
        }
    }

    private void playerLeft(String gameCode, String playerKey) {
        DocumentReference gameRef = db.collection("games").document(gameCode);

        db.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(gameRef);
            if (snapshot.exists() && snapshot.getLong("playerCount") != null) {
                long newPlayerCount = snapshot.getLong("playerCount") - 1;
                transaction.update(gameRef, "playerCount", newPlayerCount);
                if (newPlayerCount > 0) {
                    transaction.update(gameRef, playerKey, FieldValue.delete());
                } else {
                    transaction.delete(gameRef);
                }
            } else {
                throw new FirebaseFirestoreException("Game does not exist or count unavailable",
                        FirebaseFirestoreException.Code.ABORTED);
            }
            return null;
        }).addOnSuccessListener(aVoid -> {
            // Successfully left the game
        }).addOnFailureListener(e -> {
            // Handle error
        });
    }

    private void clickOnAcell(ImageView cell) {
        db.collection("games").document(gameCode)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Long playerCount = documentSnapshot.getLong("playerCount");

                        if (playerCount != null && playerCount == 2) {
                            if (currentPlayer == thisDevicePlayer) {
                                selectPawn(cell);
                            } else {
                                Toast.makeText(this, "It's not your turn.", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(this, "Waiting for another player to join...", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    // Handle error
                });
    }

    private void selectPawn(ImageView cell) {
        board.onClick(cell);
        cells = board.getCells();

        if (board.getWinner() != 10) {
            gameOver(board.getWinner());
            return;
        }
        int tempcurrentPlayer = currentPlayer;
        currentPlayer = board.getCurrentPlayer();
        if (tempcurrentPlayer != currentPlayer) {
            updateCurrentPlayer();
        }

        if (board.getMustCapture()) {
            fromRow = toRow;
            fromCol = toCol;
            toRow = ((PawnInfo) cell.getTag()).getRow();
            toCol = ((PawnInfo) cell.getTag()).getCol();
            move = new Move(fromRow, fromCol, toRow, toCol);
            sendMoveToFirestore(move);
        } else if (tempcurrentPlayer == currentPlayer) {
            fromRow = ((PawnInfo) cell.getTag()).getRow();
            fromCol = ((PawnInfo) cell.getTag()).getCol();
        } else {
            toRow = ((PawnInfo) cell.getTag()).getRow();
            toCol = ((PawnInfo) cell.getTag()).getCol();
            move = new Move(fromRow, fromCol, toRow, toCol);
            sendMoveToFirestore(move);
        }
    }

    private void sendMoveToFirestore(Move move) {
        if (thisDevicePlayer == 0) {
            move = reverseMove(move);  // Reverse the move for black player
        }

        Map<String, Object> moveData = new HashMap<>();
        moveData.put("fromRow", move.getSourceRow());
        moveData.put("fromCol", move.getSourceCol());
        moveData.put("toRow", move.getTargetRow());
        moveData.put("toCol", move.getTargetCol());

        gameRef.update(moveData)
                .addOnSuccessListener(aVoid -> {
                    Log.d("sendMoveToFirestore", "Move sent successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e("sendMoveToFirestore", "Error sending move: " + e.getMessage());
                });
    }

    private void updateCurrentPlayer() {
        setCurrentPlayerInFirestore(currentPlayer);
        updateCurrentPlayerImageView();
    }

    private void handleGameStateChange(DocumentSnapshot documentSnapshot) {
        if (documentSnapshot.contains("player2Id")) {
            String player2Id = documentSnapshot.getString("player2Id");
            if (player2Id != null) {
                fetchPlayerData(player2Id, findViewById(R.id.player2Name), findViewById(R.id.player2Image));
            }
        }
        if (documentSnapshot.contains("winner")) {
            int winner = documentSnapshot.getLong("winner").intValue();

            String message = (winner == thisDevicePlayer) ? "You won" : (winner == rivalPlayer) ? "You lose!" : "It's a draw!";
            updateUserStats(winner);

            showGameOverDialog(message);
        }
        Long currentPlayerLong = documentSnapshot.getLong("currentPlayer");
        currentPlayer = (currentPlayerLong != null) ? currentPlayerLong.intValue() : 1;

        if (documentSnapshot.exists() && documentSnapshot.contains("fromRow") &&
                documentSnapshot.contains("fromCol") &&
                documentSnapshot.contains("toRow") &&
                documentSnapshot.contains("toCol")) {
            int fromRow = documentSnapshot.getLong("fromRow").intValue();
            int fromCol = documentSnapshot.getLong("fromCol").intValue();
            int toRow = documentSnapshot.getLong("toRow").intValue();
            int toCol = documentSnapshot.getLong("toCol").intValue();

            Move move = new Move(fromRow, fromCol, toRow, toCol);
            if (thisDevicePlayer == 0) {
                move = reverseMove(move);  // Reverse the move for black player
            }

            performMoveLocally(move.getSourceRow(), move.getSourceCol(), move.getTargetRow(), move.getTargetCol());
        }
    }

    private void performMoveLocally(int fromRow, int fromCol, int toRow, int toCol) {
        ImageView sourceCell = cells[fromRow][fromCol];
        ImageView targetCell = cells[toRow][toCol];
        if (sourceCell != null && targetCell != null) {
            changePawn(sourceCell);
            changePawn(targetCell);

            gameRef.update(
                    "fromRow", FieldValue.delete(),
                    "fromCol", FieldValue.delete(),
                    "toRow", FieldValue.delete(),
                    "toCol", FieldValue.delete()
            ).addOnSuccessListener(aVoid -> {
                Log.d("performMoveLocally", "Move performed successfully");
            }).addOnFailureListener(e -> {
                Log.e("performMoveLocally", "Error performing move: " + e.getMessage());
            });
        }
    }

    private void changePawn(ImageView cell) {
        board.onClick(cell);
        cells = board.getCells();

        if (board.getWinner() != 10) {
            gameOver(board.getWinner());
            return;
        }
        int tempcurrentPlayer = currentPlayer;
        currentPlayer = board.getCurrentPlayer();
        if (tempcurrentPlayer != currentPlayer) {
            updateCurrentPlayer();
        }
    }

    private void updateCurrentPlayerImageView() {
        int currentPlayerDrawable = currentPlayer == 0 ? R.drawable.dark_king_piece : R.drawable.light_king_piece;
        ImageView imageView = findViewById(R.id.imageView);
        imageView.setImageResource(currentPlayerDrawable);
    }

    private void setCurrentPlayerInFirestore(int currentPlayer) {
        Map<String, Object> currentPlayerData = new HashMap<>();
        currentPlayerData.put("currentPlayer", currentPlayer);

        gameRef.update(currentPlayerData)
                .addOnSuccessListener(aVoid -> {
                })
                .addOnFailureListener(e -> {
                    Log.e("setCurrentPlayer", "Error updating currentPlayer in Firestore: " + e.getMessage());
                });
    }

    private Move reverseMove(Move move) {
        int fromRow = BOARD_SIZE - 1 - move.getSourceRow();
        int fromCol = BOARD_SIZE - 1 - move.getSourceCol();
        int toRow = BOARD_SIZE - 1 - move.getTargetRow();
        int toCol = BOARD_SIZE - 1 - move.getTargetCol();
        return new Move(fromRow, fromCol, toRow, toCol);
    }

    private void returnToLogin() {
        startActivity(new Intent(OnlineGameScreen.this, LoginActivity.class));
        finish();
    }

}
