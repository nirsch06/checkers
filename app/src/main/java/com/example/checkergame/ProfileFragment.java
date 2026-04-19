package com.example.checkergame;

import android.Manifest;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class ProfileFragment extends Fragment {

    private static final String TAG = "ProfileFragment";
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_IMAGE_PICK = 2;
    private static final int REQUEST_PERMISSIONS = 100;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseStorage storage;

    private ShapeableImageView ivProfileImage;
    private EditText etProfileName;
    private TextView tvProfileEmail;
    private Button btnUpdateProfile;

    private Uri photoURI;

    private ImageButton btnStartMusic;
    private ImageButton btnStopMusic;
    private Intent mediaServiceIntent;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "MusicPrefs";
    private static final String KEY_IS_MUSIC_PLAYING = "isMusicPlaying";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        initializeFirebase();
        initializeViews(view);
        fetchUserProfile();

        return view;
    }

    private void initializeFirebase() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        sharedPreferences = getActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private void initializeViews(View view) {
        ivProfileImage = view.findViewById(R.id.ivProfileImage);
        etProfileName = view.findViewById(R.id.etProfileName);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        btnUpdateProfile = view.findViewById(R.id.btnUpdateProfile);
        ivProfileImage.setOnClickListener(v -> handleProfileImageClick());

        btnUpdateProfile.setOnClickListener(v -> updateUserProfile());

        // Initialize the music service buttons
        btnStartMusic = view.findViewById(R.id.btnStartMusic);
        btnStopMusic = view.findViewById(R.id.btnStopMusic);
        mediaServiceIntent = new Intent(getActivity(), mediaService.class);

        btnStartMusic.setOnClickListener(v -> startMusicService());
        btnStopMusic.setOnClickListener(v -> stopMusicService());

        boolean isMusicPlaying = sharedPreferences.getBoolean(KEY_IS_MUSIC_PLAYING, false);
        updateMusicButtons(isMusicPlaying);
    }

    private void handleProfileImageClick() {
        if (checkPermissions()) {
            showImagePickerOptions();
        } else {
            requestPermissions();
        }
    }

    private boolean checkPermissions() {
        return ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermissions() {
        ActivityCompat.requestPermissions(getActivity(),
                new String[]{Manifest.permission.CAMERA},
                REQUEST_PERMISSIONS);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSIONS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showImagePickerOptions();
            } else {
                Log.e(TAG, "Permissions denied");
                Toast.makeText(getActivity(), "Permissions are required to use this feature", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showImagePickerOptions() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Choose option");
        builder.setItems(new CharSequence[]{"Take Photo", "Choose from Gallery", "Cancel"}, (dialog, which) -> {
            switch (which) {
                case 0:
                    captureImage();
                    break;
                case 1:
                    pickImageFromGallery();
                    break;
                case 2:
                    dialog.dismiss();
                    break;
            }
        });
        builder.show();
    }

    private void fetchUserProfile() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            returnToLogin();
            return;
        }

        String userId = user.getUid();
        String email = user.getEmail();
        if (email != null) {
            tvProfileEmail.setText(email);
        }

        db.collection("users").document(userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document != null && document.exists()) {
                            String name = document.getString("name");
                            etProfileName.setText(name);

                            String imageUrl = document.getString("imageUrl");
                            if (imageUrl != null && !imageUrl.isEmpty()) {
                                loadImageFromStorage(imageUrl);
                            } else {
                                ivProfileImage.setImageResource(R.drawable.default_profile_image);
                            }
                        } else {
                            Log.d(TAG, "No such document");
                        }
                    } else {
                        Log.d(TAG, "get failed with ", task.getException());
                    }
                });
    }

    private void loadImageFromStorage(String imageUrl) {
        StorageReference storageRef = storage.getReferenceFromUrl(imageUrl);
        storageRef.getBytes(Long.MAX_VALUE).addOnSuccessListener(bytes -> {
            Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            ivProfileImage.setImageBitmap(bitmap);
        }).addOnFailureListener(exception -> {
            ivProfileImage.setImageResource(R.drawable.default_profile_image);
        });
    }

    private void captureImage() {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "New Picture");
        values.put(MediaStore.Images.Media.DESCRIPTION, "From your Camera");
        photoURI = getActivity().getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
        startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
    }

    private void pickImageFromGallery() {
        Intent pickPhotoIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(pickPhotoIntent, REQUEST_IMAGE_PICK);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == REQUEST_IMAGE_CAPTURE) {
                try {
                    Bitmap imageBitmap = MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(), photoURI);
                    ivProfileImage.setImageBitmap(imageBitmap);
                    uploadImageToFirestore(imageBitmap);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else if (requestCode == REQUEST_IMAGE_PICK && data != null && data.getData() != null) {
                Uri selectedImageUri = data.getData();
                try {
                    Bitmap imageBitmap = MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(), selectedImageUri);
                    ivProfileImage.setImageBitmap(imageBitmap);
                    uploadImageToFirestore(imageBitmap);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void uploadImageToFirestore(Bitmap bitmap) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            returnToLogin();
            return;
        }

        String userId = user.getUid();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
        byte[] data = baos.toByteArray();

        StorageReference storageRef = storage.getReference().child("profileImages/" + userId + ".jpg");
        storageRef.putBytes(data).addOnSuccessListener(taskSnapshot -> storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
            String imageUrl = uri.toString();
            Log.d(TAG, "Image URL: " + imageUrl);
            db.collection("users").document(userId).update("imageUrl", imageUrl)
                    .addOnSuccessListener(aVoid -> {
                        // Update the ImageView with the new image
                        ivProfileImage.setImageBitmap(bitmap);
                        Toast.makeText(getActivity(), "Profile image updated", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to update profile image in Firestore", e);
                        Toast.makeText(getActivity(), "Failed to update profile image in Firestore", Toast.LENGTH_SHORT).show();
                    });
        })).addOnFailureListener(exception -> {
            Log.e(TAG, "Failed to upload image", exception);
            Toast.makeText(getActivity(), "Failed to upload image", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateUserProfile() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            returnToLogin();
            return;
        }

        String userId = user.getUid();
        String updatedName = etProfileName.getText().toString();

        db.collection("users").document(userId)
                .update("name", updatedName)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getActivity(), "Profile updated", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getActivity(), "Failed to update profile", Toast.LENGTH_SHORT).show();
                });
    }

    private void returnToLogin() {
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        startActivity(intent);
        getActivity().finish();
    }

    private void startMusicService() {
        Context context = getActivity();
        if (context != null) {
            context.startService(mediaServiceIntent);
            updateMusicButtons(true);
            saveMusicState(true);
        } else {
            Log.e(TAG, "Context is null in startMusicService");
        }
    }

    private void stopMusicService() {
        Context context = getActivity();
        if (context != null) {
            context.stopService(mediaServiceIntent);
            updateMusicButtons(false);
            saveMusicState(false);
        } else {
            Log.e(TAG, "Context is null in stopMusicService");
        }
    }

    private void saveMusicState(boolean isMusicPlaying) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(KEY_IS_MUSIC_PLAYING, isMusicPlaying);
        editor.apply();
    }


    private void updateMusicButtons(boolean isMusicPlaying) {
        btnStartMusic.setEnabled(!isMusicPlaying);
        btnStartMusic.setColorFilter(isMusicPlaying ? Color.GRAY : Color.WHITE);
        btnStopMusic.setEnabled(isMusicPlaying);
        btnStopMusic.setColorFilter(isMusicPlaying ? Color.WHITE : Color.GRAY);
    }
}
