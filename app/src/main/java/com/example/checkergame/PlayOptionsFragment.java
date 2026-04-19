package com.example.checkergame;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class PlayOptionsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_play_options, container, false);
        initializeViews(view);

        return view;
    }

    private void initializeViews(View view) {
        Button buttonPlayYourself = view.findViewById(R.id.buttonPlayYourself);
        Button buttonPlayBot = view.findViewById(R.id.buttonPlayBot);
        Button buttonOnline = view.findViewById(R.id.buttonOnline);

        buttonPlayYourself.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), GameBoardActivity.class);
            startActivity(intent);
        });

        buttonPlayBot.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), LvlBotSelector.class);
            startActivity(intent);
        });

        buttonOnline.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ChooseOnlineActivity.class);
            startActivity(intent);
        });


    }
}
