package com.example.checkergame;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.HashMap;
import java.util.Map;

public class GameModeActivity extends AppCompatActivity {

    private Map<Integer, Fragment> fragmentMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_mode);
        initializeView(savedInstanceState);


    }

    private void initializeView(Bundle savedInstanceState) {
        // Initialize the fragment map
        fragmentMap = new HashMap<>();
        fragmentMap.put(R.id.navigation_profile, new ProfileFragment());
        fragmentMap.put(R.id.navigation_stats, new StatsFragment());
        fragmentMap.put(R.id.navigation_play, new PlayOptionsFragment());
        fragmentMap.put(R.id.navigation_logout, new LogoutFragment());

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = fragmentMap.get(item.getItemId());

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
                return true;
            }
            return false;
        });

        // Set the initial fragment
        if (savedInstanceState == null) {
            bottomNavigationView.setSelectedItemId(R.id.navigation_play);
        }
    }
}
