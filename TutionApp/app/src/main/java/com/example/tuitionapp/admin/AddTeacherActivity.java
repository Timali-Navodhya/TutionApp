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

public class AddTeacherActivity extends AppCompatActivity {

    // Declare UI elements and Firebase instances
    EditText email, password; // Input fields for teacher's email and password
    Button registerBtn; // Button to trigger registration
    FirebaseAuth auth; // Firebase Authentication instance
    FirebaseFirestore db; // Firebase Firestore database instance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_teacher); // Link to the activity's XML layout

        // Initialize UI elements by finding them in the layout
        email = findViewById(R.id.teacherEmail);
        password = findViewById(R.id.teacherPassword);
        registerBtn = findViewById(R.id.registerTeacherBtn);

        // Get instances of Firebase Authentication and Firestore
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Set an OnClickListener for the register button
        registerBtn.setOnClickListener(v -> {
            // Get email and password from EditTexts and trim whitespace
            String em = email.getText().toString().trim();
            String pw = password.getText().toString().trim();

            // Validate if both email and password fields are filled
            if (em.isEmpty() || pw.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return; // Stop execution if validation fails
            }

            // Create user with email and password using Firebase Authentication
            auth.createUserWithEmailAndPassword(em, pw).addOnSuccessListener(res -> {
                // If user creation is successful, get the user's UID
                String uid = res.getUser().getUid();

                // Prepare user data to be stored in Firestore
                Map<String, Object> user = new HashMap<>();
                user.put("email", em);
                user.put("role", "teacher"); // Assign "teacher" role

                // Save user data to Firestore under a document named after the user's UID
                db.collection("Users").document(uid).set(user);

                // Show success message and close the current activity
                Toast.makeText(this, "Teacher Registered", Toast.LENGTH_SHORT).show();
                finish(); // Close the current activity
            });
            // Note: This code currently lacks a .addOnFailureListener for Firebase authentication.
            // It's highly recommended to add one to handle errors like invalid email, weak password, or network issues.
        });
    }
}