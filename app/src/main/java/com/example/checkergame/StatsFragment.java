package com.example.checkergame;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class StatsFragment extends Fragment {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private TextView tvUserName;
    private TextView tvTotalGames;
    private TextView tvTotalWins;
    private TextView tvTotalLosses;
    private TextView tvDraws;
    private TextView tvWinPercentage;
    private TextView tvWinsInBlack;
    private TextView tvWinsInWhite;
    private TextView tvGamesAsBlack;
    private TextView tvGamesAsWhite;
    private TextView tvCurrentWinStreak;
    private TextView tvHighestWinStreak;
    private TextView tvFavoriteColor;
    private LinearLayout llGameHistory;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stats, container, false);
        initializeView(view);


        return view;
    }

    private void initializeView(View view) {
        // Initialize Firebase Auth and Firestore
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize TextView elements
        tvUserName = view.findViewById(R.id.tvUserName);
        tvTotalGames = view.findViewById(R.id.tvTotalGames);
        tvTotalWins = view.findViewById(R.id.tvTotalWins);
        tvTotalLosses = view.findViewById(R.id.tvTotalLosses);
        tvDraws = view.findViewById(R.id.tvDraws);
        tvWinPercentage = view.findViewById(R.id.tvWinPercentage);
        tvWinsInBlack = view.findViewById(R.id.tvWinsInBlack);
        tvWinsInWhite = view.findViewById(R.id.tvWinsInWhite);
        tvGamesAsBlack = view.findViewById(R.id.tvGamesAsBlack);
        tvGamesAsWhite = view.findViewById(R.id.tvGamesAsWhite);
        tvCurrentWinStreak = view.findViewById(R.id.tvCurrentWinStreak);
        tvHighestWinStreak = view.findViewById(R.id.tvHighestWinStreak);
        tvFavoriteColor = view.findViewById(R.id.tvFavoriteColor);
        llGameHistory = view.findViewById(R.id.llGameHistory);

        // Fetch user profile from Firestore
        fetchUserProfile();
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
                            String userName = document.getString("name");
                            long totalGames = document.getLong("totalGames") != null ? document.getLong("totalGames") : 0L;
                            long totalWins = document.getLong("totalWins") != null ? document.getLong("totalWins") : 0L;
                            long totalLosses = document.getLong("totalLosses") != null ? document.getLong("totalLosses") : 0L;
                            long draws = document.getLong("draws") != null ? document.getLong("draws") : 0L;
                            long winsInBlack = document.getLong("winsInBlack") != null ? document.getLong("winsInBlack") : 0L;
                            long winsInWhite = document.getLong("winsInWhite") != null ? document.getLong("winsInWhite") : 0L;
                            long gamesAsBlack = document.getLong("gamesAsBlack") != null ? document.getLong("gamesAsBlack") : 0L;
                            long gamesAsWhite = document.getLong("gamesAsWhite") != null ? document.getLong("gamesAsWhite") : 0L;
                            double winPercentage = (totalGames != 0) ? (totalWins * 100.0 / totalGames) : 0.0;
                            long currentWinStreak = document.getLong("currentWinStreak") != null ? document.getLong("currentWinStreak") : 0L;
                            long highestWinStreak = document.getLong("highestWinStreak") != null ? document.getLong("highestWinStreak") : 0L;
                            String favoriteColor = document.getString("favoriteColor") != null ? document.getString("favoriteColor") : "Unknown";
                            List<String> gameHistory = document.get("gameHistory") != null ? (List<String>) document.get("gameHistory") : null;

                            // Update TextViews with fetched data
                            tvUserName.setText(userName);
                            tvTotalGames.setText("Total Games: " + totalGames);
                            tvTotalWins.setText("Total Wins: " + totalWins);
                            tvTotalLosses.setText("Total Losses: " + totalLosses);
                            tvDraws.setText("Draws: " + draws);
                            tvWinPercentage.setText(String.format("Win Percentage: %.2f%%", winPercentage));
                            tvWinsInBlack.setText("Wins in Black: " + winsInBlack);
                            tvWinsInWhite.setText("Wins in White: " + winsInWhite);
                            tvGamesAsBlack.setText("Games as Black: " + gamesAsBlack);
                            tvGamesAsWhite.setText("Games as White: " + gamesAsWhite);
                            tvCurrentWinStreak.setText("Current Win Streak: " + currentWinStreak);
                            tvHighestWinStreak.setText("Highest Win Streak: " + highestWinStreak);
                            tvFavoriteColor.setText("Favorite Color: " + favoriteColor);

                            // Update game history
                            if (gameHistory != null) {
                                llGameHistory.removeAllViews();
                                for (String game : gameHistory) {
                                    TextView textView = new TextView(getContext());
                                    textView.setText(game);
                                    textView.setTextColor(Color.GREEN); // Set the color to red if needed
                                    llGameHistory.addView(textView);
                                }
                            }
                        }
                    } else {
                        // Handle error
                    }
                });
    }

    private void returnToLogin() {
        // Implement logic to return to login activity
    }
}
