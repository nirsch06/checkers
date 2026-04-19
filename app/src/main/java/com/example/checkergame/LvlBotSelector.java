package com.example.checkergame;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class LvlBotSelector extends AppCompatActivity {
    private static final int GAME_REQUEST_CODE = 1;
    private static final String PREFS_NAME = "CheckersGamePrefs";
    private static final String KEY_WINS = "wins";
    private static final String KEY_LOSSES = "losses";
    private static final String KEY_DRAWS = "draws";

    private Button btnEasy, btnMedium, btnHard;
    private ImageButton btnWhiteKing, btnDarkKing;
    private TextView scoreTextView;
    private int wins;
    private int losses;
    private int draws;
    private String selectedColor = "white"; // Default color

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lvl);
        initializeView();

    }

    private void initializeView() {
        btnEasy = findViewById(R.id.btnEasy);
        btnMedium = findViewById(R.id.btnMedium);
        btnHard = findViewById(R.id.btnHard);
        btnWhiteKing = findViewById(R.id.buttonWhite);
        btnDarkKing = findViewById(R.id.buttonBlack);
        scoreTextView = findViewById(R.id.scoreTextView);

        loadScores();

        btnEasy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startGameWithDifficulty(0); // Easy level
            }
        });

        btnMedium.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startGameWithDifficulty(1); // Medium level
            }
        });

        btnHard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startGameWithDifficulty(2); // Hard level
            }
        });

        btnWhiteKing.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedColor = "white"; // Set selected color to white king
                btnWhiteKing.setImageResource(R.drawable.light_king_piece_pressed); // Update visual state
                btnDarkKing.setImageResource(R.drawable.dark_king_piece); // Reset dark king button state
            }
        });

        btnDarkKing.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedColor = "dark"; // Set selected color to dark king
                btnDarkKing.setImageResource(R.drawable.dark_king_piece_pressed); // Update visual state
                btnWhiteKing.setImageResource(R.drawable.light_king_piece); // Reset white king button state
            }
        });

        updateScoreDisplay();

    }

    private void startGameWithDifficulty(int difficulty) {
        Intent intent = new Intent(LvlBotSelector.this, GameAgainstAi.class);
        intent.putExtra("level", difficulty);
        intent.putExtra("selectedColor", selectedColor); // Pass the selected color
        startActivityForResult(intent, GAME_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GAME_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            String result = data.getStringExtra("result");
            if (result != null) {
                switch (result) {
                    case "win":
                        wins++;
                        break;
                    case "lose":
                        losses++;
                        break;
                    case "draw":
                        draws++;
                        break;
                }
                saveScores();
                updateScoreDisplay();
            }
        }
    }

    private void updateScoreDisplay() {
        scoreTextView.setText(String.format("Wins: %d, Losses: %d, Draws: %d", wins, losses, draws));
    }

    private void loadScores() {
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        wins = preferences.getInt(KEY_WINS, 0);
        losses = preferences.getInt(KEY_LOSSES, 0);
        draws = preferences.getInt(KEY_DRAWS, 0);
    }

    private void saveScores() {
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putInt(KEY_WINS, wins);
        editor.putInt(KEY_LOSSES, losses);
        editor.putInt(KEY_DRAWS, draws);
        editor.apply();
    }
}
