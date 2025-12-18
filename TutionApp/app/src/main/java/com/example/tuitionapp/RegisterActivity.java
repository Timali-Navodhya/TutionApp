package com.example.tuitionapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    EditText email, password; // EditText fields for email and password input
    Spinner role; // Spinner for selecting the user role (admin, teacher, student)
    Button registerBtn; // Button for initiating registration
    FirebaseAuth auth; // Firebase Authentication instance
    FirebaseFirestore db; // Firebase Firestore instance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register); // Link to the activity's XML layout

        // Initialize UI elements by finding them in the layout
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        role = findViewById(R.id.roleSpinner);

        // Define the available roles for the spinner
        String[] rolesArray = {"admin", "teacher", "student"};
        // Create an ArrayAdapter for the spinner using a simple dropdown layout
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, rolesArray);
        // Specify the layout to use when the list of choices appears
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        role.setAdapter(adapter); // Set the adapter to the spinner

        registerBtn = findViewById(R.id.registerBtn); // Initialize the register button
        // Get instances of Firebase Authentication and Firestore
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Set an OnClickListener for the register button
        registerBtn.setOnClickListener(v -> {
            String em = email.getText().toString().trim(); // Get email input and trim whitespace
            String pw = password.getText().toString().trim(); // Get password input and trim whitespace
            String userRole = role.getSelectedItem().toString(); // Get the selected role from the spinner

            // Basic validation: Check if email or password fields are empty
            if (em.isEmpty() || pw.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return; // Stop execution if fields are empty
            }

            // Attempt to create a new user with email and password using Firebase Authentication
            auth.createUserWithEmailAndPassword(em, pw)
                    .addOnSuccessListener(task -> {
                        // On successful user creation, get the newly created user's UID
                        String uid = auth.getCurrentUser().getUid();
                        // Prepare user data to be saved in Firestore
                        Map<String, Object> user = new HashMap<>();
                        user.put("email", em);       // Store the user's email
                        user.put("role", userRole);  // Store the user's selected role

                        // Save the user data to the "Users" collection in Firestore, using UID as document ID
                        db.collection("Users").document(uid).set(user)
                                .addOnSuccessListener(unused -> {
                                    // On successful data saving to Firestore, show a success toast and finish activity
                                    Toast.makeText(this, "Registered successfully", Toast.LENGTH_SHORT).show();
                                    finish(); // Close RegisterActivity after successful registration
                                })
                                .addOnFailureListener(e -> {
                                    // Handle errors while saving user data to Firestore
                                    Toast.makeText(this, "Failed to save user data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    // Optionally, you might want to delete the Firebase Auth user here
                                    // if Firestore data saving is critical and failing means incomplete registration.
                                });
                    })
                    .addOnFailureListener(e -> {
                        // Handle Firebase Authentication registration failures (e.g., weak password, email already in use)
                        Toast.makeText(this, "Registration failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }
}