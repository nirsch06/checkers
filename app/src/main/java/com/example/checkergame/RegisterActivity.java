package com.example.checkergame;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";
    private EditText emailEditText, passwordEditText, nameEditText;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        initializeView();

    }

    private void initializeView() {
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        nameEditText = findViewById(R.id.nameEditText);

        // Initialize Firebase Auth and Firestore
        FirebaseApp.initializeApp(this);  // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Ensure the users collection exists by adding a dummy document
        createUsersCollectionIfNotExists();

        findViewById(R.id.registerButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });

    }

    private void createUsersCollectionIfNotExists() {
        Map<String, Object> dummyData = new HashMap<>();
        dummyData.put("dummyField", "dummyValue");

        db.collection("users").document("dummyDocument")
                .set(dummyData)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Dummy document added to ensure users collection exists"))
                .addOnFailureListener(e -> Log.e(TAG, "Error adding dummy document to users collection", e));
    }

    private void registerUser() {
        final String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        final String name = nameEditText.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Email is required");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Enter a valid email");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            passwordEditText.setError("Password is required");
            return;
        }

        if (!isValidPassword(password)) {
            passwordEditText.setError("Password must be at least 6 characters long and contain only letters and numbers");
            return;
        }

        if (TextUtils.isEmpty(name)) {
            nameEditText.setError("Name is required");
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "User created successfully in Firebase Authentication");
                        saveUserInfo(name, email);
                    } else {
                        Log.e(TAG, "Registration failed: " + task.getException().getMessage(), task.getException());
                        Toast.makeText(RegisterActivity.this, "Registration failed. Email may already be in use.",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private boolean isValidPassword(String password) {
        Pattern pattern = Pattern.compile("^[a-zA-Z0-9]{6,}$");
        return pattern.matcher(password).matches();
    }

    private void saveUserInfo(String name, String email) {
        String uid = mAuth.getCurrentUser().getUid(); // Get the UID of the newly created user
        Map<String, Object> user = new HashMap<>();
        user.put("name", name);
        user.put("email", email);

        db.collection("users").document(uid)
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User info saved successfully in Firestore under 'users' collection");
                    Toast.makeText(RegisterActivity.this, "User info saved.", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving user info: " + e.getMessage(), e);
                    Toast.makeText(RegisterActivity.this, "Failed to save user info.", Toast.LENGTH_SHORT).show();
                });
    }
}
