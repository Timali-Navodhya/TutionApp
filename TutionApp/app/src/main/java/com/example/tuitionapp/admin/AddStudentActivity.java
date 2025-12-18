package com.example.tuitionapp.admin;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tuitionapp.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddStudentActivity extends AppCompatActivity {

    // Declare UI elements and Firebase instances
    EditText studentEmail, studentPassword;
    Button registerStudentBtn;
    FirebaseAuth auth; // Firebase Authentication instance
    FirebaseFirestore db; // Firebase Firestore database instance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student); // Link to the activity's XML layout

        // Initialize UI elements by finding them in the layout
        studentEmail = findViewById(R.id.studentEmail);
        studentPassword = findViewById(R.id.studentPassword);
        registerStudentBtn = findViewById(R.id.registerStudentBtn);

        // Get instances of Firebase Authentication and Firestore
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Set an OnClickListener for the register student button
        registerStudentBtn.setOnClickListener(v -> {
            // Get email and password from EditTexts and trim whitespace
            String email = studentEmail.getText().toString().trim();
            String password = studentPassword.getText().toString().trim();

            // Validate if both email and password fields are filled
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Enter both email and password", Toast.LENGTH_SHORT).show();
                return; // Stop execution if validation fails
            }

            // Create user with email and password using Firebase Authentication
            auth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener(result -> {
                        // If user creation is successful, get the user's UID
                        String uid = result.getUser().getUid();

                        // Prepare user data to be stored in Firestore
                        Map<String, Object> userData = new HashMap<>();
                        userData.put("email", email);
                        userData.put("role", "student"); // Assign "student" role

                        // Save user data to Firestore under a document named after the user's UID
                        db.collection("Users").document(uid).set(userData)
                                .addOnSuccessListener(unused -> {
                                    // If Firestore save is successful
                                    Toast.makeText(this, "Student registered!", Toast.LENGTH_SHORT).show();
                                    finish(); // Close the current activity
                                })
                                .addOnFailureListener(e -> {
                                    // If Firestore save fails, show error message
                                    Toast.makeText(this, "Firestore Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    })
                    .addOnFailureListener(e -> {
                        // If Firebase Auth user creation fails, show error message
                        Toast.makeText(this, "Auth Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }
}