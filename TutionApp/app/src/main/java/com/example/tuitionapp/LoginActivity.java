package com.example.tuitionapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tuitionapp.admin.AdminActivity;
import com.example.tuitionapp.student.StudentActivity;
import com.example.tuitionapp.teacher.TeacherActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    EditText email, password; // EditText fields for email and password input
    Button loginBtn; // Button for initiating login
    FirebaseAuth auth; // Firebase Authentication instance
    FirebaseFirestore db; // Firebase Firestore instance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login); // Link to the activity's XML layout

        // Initialize UI elements by finding them in the layout
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        loginBtn = findViewById(R.id.loginBtn);
        // Get instances of Firebase Authentication and Firestore
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Set an OnClickListener for the login button
        loginBtn.setOnClickListener(v -> {
            String em = email.getText().toString().trim(); // Get email input and trim whitespace
            String pw = password.getText().toString().trim(); // Get password input and trim whitespace

            // Basic validation: Check if email or password fields are empty
            if (em.isEmpty() || pw.isEmpty()) {
                Toast.makeText(this, "Please enter both email and password", Toast.LENGTH_SHORT).show();
                return; // Stop execution if fields are empty
            }

            // Attempt to sign in user with email and password using Firebase Authentication
            auth.signInWithEmailAndPassword(em, pw)
                    .addOnSuccessListener(authResult -> {
                        // On successful authentication, get the current user
                        FirebaseUser currentUser = auth.getCurrentUser();
                        if (currentUser == null) {
                            // If currentUser is null after successful sign-in (shouldn't happen but for safety)
                            Toast.makeText(this, "Login failed: user is null", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String uid = currentUser.getUid(); // Get the user's unique ID (UID)

                        // Fetch user's role from Firestore using their UID
                        db.collection("Users").document(uid).get()
                                .addOnSuccessListener(doc -> {
                                    // Check if the user document exists in Firestore
                                    if (!doc.exists()) {
                                        Toast.makeText(this, "User data not found in Firestore", Toast.LENGTH_SHORT).show();
                                        return;
                                    }

                                    // Get the "role" field from the user document
                                    String role = doc.getString("role");
                                    if (role == null) {
                                        Toast.makeText(this, "User role is missing", Toast.LENGTH_SHORT).show();
                                        return;
                                    }

                                    // Navigate to the appropriate activity based on the user's role
                                    switch (role) {
                                        case "admin":
                                            startActivity(new Intent(this, AdminActivity.class));
                                            break;
                                        case "teacher":
                                            startActivity(new Intent(this, TeacherActivity.class));
                                            break;
                                        case "student":
                                            startActivity(new Intent(this, StudentActivity.class));
                                            break;
                                        default:
                                            // Handle unknown roles
                                            Toast.makeText(this, "Unknown role: " + role, Toast.LENGTH_SHORT).show();
                                    }

                                    finish(); // Close the LoginActivity to prevent going back to it after successful login
                                })
                                .addOnFailureListener(e -> {
                                    // Handle errors while fetching user data from Firestore
                                    Toast.makeText(this, "Error fetching user data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    })
                    .addOnFailureListener(e -> {
                        // Handle authentication failures (e.g., wrong password, user not found)
                        Toast.makeText(this, "Login failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });

        // Initialize the "Go to Register" button
        Button goToRegisterBtn = findViewById(R.id.goToRegisterBtn);

        // Set an OnClickListener for the "Go to Register" button
        goToRegisterBtn.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class)); // Navigate to RegisterActivity
        });
    }
}