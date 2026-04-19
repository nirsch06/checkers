package com.example.checkergame;

import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.IBinder;

import androidx.annotation.Nullable;

public class mediaService extends Service {

    private MediaPlayer mediaPlayer;

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Initialize the media player with an audio resource
        mediaPlayer = MediaPlayer.create(this, R.raw.backgroundsound); // Make sure to add your audio file in res/raw folder
        mediaPlayer.setLooping(true); // Set looping if you want the audio to loop
        mediaPlayer.start(); // Start playing the audio

        return START_STICKY; // Service will be restarted if it gets terminated
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
        }
    }
}
