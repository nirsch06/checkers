 package com.example.checkergame;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ChooseOnlineActivity extends AppCompatActivity {

    private EditText gameCodeEditText;
    private Button randomJoinButton;
    private Button createGameButton;
    private Button joinGameButton;
    private ImageButton buttonBlack, buttonWhite;
    private boolean isBlackSelected = false; // To track the selected color
    private boolean isProcessing = false; // To prevent multiple game creation/joining requests

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choese_online);

        InitializeViews();
    }

    private void InitializeViews() {
        gameCodeEditText = findViewById(R.id.gameCodeEditText);
        randomJoinButton = findViewById(R.id.randomJoinButton);
        createGameButton = findViewById(R.id.createGameButton);
        joinGameButton = findViewById(R.id.joinGameButton);
        buttonBlack = findViewById(R.id.buttonBlack);
        buttonWhite = findViewById(R.id.buttonWhite);

        // Initialize Firestore and Auth
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Set click listeners for buttons
        randomJoinButton.setOnClickListener(v -> {
            if (!isProcessing) {
                isProcessing = true;
                if (isBlackSelected) {
                    randomJoinGame();
                } else {
                    createNewGame();
                }
            }
        });

        createGameButton.setOnClickListener(v -> {
            if (!isProcessing) {
                isProcessing = true;
                // Check if EditText is empty
                if (gameCodeEditText.getText().toString().isEmpty()) {
                    Toast.makeText(ChooseOnlineActivity.this, "Please enter a game code", Toast.LENGTH_SHORT).show();
                    isProcessing = false;
                } else {
                    // Create a new game server only if one doesn't already exist
                    String gameCode = gameCodeEditText.getText().toString();
                    checkGameServerExists(gameCode);
                }
            }
        });

        joinGameButton.setOnClickListener(v -> {
            if (!isProcessing) {
                isProcessing = true;
                // Check if EditText is empty
                if (gameCodeEditText.getText().toString().isEmpty()) {
                    Toast.makeText(ChooseOnlineActivity.this, "Please enter a game code", Toast.LENGTH_SHORT).show();
                    isProcessing = false;
                } else {
                    // Join the game server
                    String gameCode = gameCodeEditText.getText().toString();
                    joinGameServer(gameCode);
                }
            }
        });

        buttonBlack.setOnClickListener(v -> {
            isBlackSelected = true;
            buttonBlack.setImageResource(R.drawable.dark_king_piece_pressed); // Change to pressed image
            buttonWhite.setImageResource(R.drawable.light_king_piece); // Change to default image
        });

        buttonWhite.setOnClickListener(v -> {
            isBlackSelected = false;
            buttonWhite.setImageResource(R.drawable.light_king_piece_pressed); // Change to pressed image
            buttonBlack.setImageResource(R.drawable.dark_king_piece); // Change to default image
        });

    }

    private void randomJoinGame() {
        db.collection("games")
                .whereLessThan("playerCount", 2)
                .limit(1)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        DocumentSnapshot document = task.getResult().getDocuments().get(0);
                        String gameCode = document.getId();
                        joinGameServer(gameCode);
                    } else {
                        Toast.makeText(ChooseOnlineActivity.this, "No available games to join. Please try again later.", Toast.LENGTH_SHORT).show();
                        isProcessing = false;
                    }
                })
                .addOnFailureListener(e -> {
                    isProcessing = false;
                    Toast.makeText(ChooseOnlineActivity.this, "Failed to find a game: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void createNewGame() {
        String gameCode = generateRandomGameCode();
        createGameServer(gameCode);
    }

    private String generateRandomGameCode() {
        // Generate a random game code, here you can use any logic to generate the game code
        return "Game" + System.currentTimeMillis();
    }

    private void checkGameServerExists(String gameCode) {
        db.collection("games").document(gameCode)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        Log.d("Firestore", "Document exists: " + document.exists());

                        if (document.exists()) {
                            // Game server already exists
                            Toast.makeText(ChooseOnlineActivity.this, "Game server already exists for code: " + gameCode, Toast.LENGTH_SHORT).show();
                            isProcessing = false;
                        } else {
                            // Game server does not exist, create a new one
                            createGameServer(gameCode);
                        }
                    } else {
                            // Error occurred while accessing Firestore
                        Toast.makeText(ChooseOnlineActivity.this, "Error accessing game server: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        isProcessing = false;
                    }
                });
    }

    private void createGameServer(String gameCode) {
        String userId = mAuth.getCurrentUser().getUid();
        Map<String, Object> gameData = new HashMap<>();
        gameData.put("playerCount", 1);
        gameData.put("player1Id", userId); // Store player 1 user ID

        db.collection("games").document(gameCode)
                .set(gameData)
                .addOnSuccessListener(aVoid -> {
                    // Game server created successfully
                    Intent intent = new Intent(ChooseOnlineActivity.this, OnlineGameScreen.class);
                    intent.putExtra("gameCode", gameCode);
                    startActivity(intent);
                })
                .addOnFailureListener(e -> {
                    // Handle error
                });
    }

    private void joinGameServer(String gameCode) {
        String userId = mAuth.getCurrentUser().getUid();
        DocumentReference gameRef = db.collection("games").document(gameCode);

        db.runTransaction(transaction -> {
            DocumentSnapshot document = transaction.get(gameRef);
            if (!document.exists()) {
                throw new RuntimeException("Game server not found for code: " + gameCode);
            }

            Long playerCount = document.getLong("playerCount");
            if (playerCount != null && playerCount >= 2) {
                throw new RuntimeException("The game is already full.");
            }

            if (!document.contains("player1Id")) {
                transaction.update(gameRef, "player1Id", userId);
                transaction.update(gameRef, "playerCount", 1);
                return "player1";
            } else {
                transaction.update(gameRef, "player2Id", userId);
                transaction.update(gameRef, "playerCount", 2);
                return "player2";
            }
        }).addOnSuccessListener(result -> {
            Intent intent = new Intent(ChooseOnlineActivity.this, OnlineGameScreen.class);
            intent.putExtra("gameCode", gameCode);
            startActivity(intent);
        }).addOnFailureListener(e -> {
            // Handle error
        });
    }
}
