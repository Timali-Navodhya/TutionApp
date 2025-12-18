package com.example.tuitionapp;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tuitionapp.admin.AdminActivity;
import com.example.tuitionapp.student.StudentActivity;
import com.example.tuitionapp.teacher.TeacherActivity;
import com.google.firebase.FirebaseApp; // Import for Firebase initialization
import com.google.firebase.auth.FirebaseAuth; // Import for Firebase Authentication
import com.google.firebase.auth.FirebaseUser; // Import for FirebaseUser object
import com.google.firebase.firestore.FirebaseFirestore; // Import for Firebase Firestore

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // No setContentView is called here because we're immediately redirecting based on login status.

        // Initialize Firebase. This is crucial and should be called before any Firebase services are used.
        FirebaseApp.initializeApp(this);

        // Get the currently signed-in Firebase user
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        // Check if a user is already signed in
        if (user != null) {
            // If a user is signed in, fetch their role from Firestore to redirect them to the correct activity
            FirebaseAuth auth = FirebaseAuth.getInstance(); // Get Firebase Authentication instance
            FirebaseFirestore db = FirebaseFirestore.getInstance(); // Get Firebase Firestore instance
            String uid = auth.getCurrentUser().getUid(); // Get the UID of the currently signed-in user

            // Access the "Users" collection and get the document corresponding to the user's UID
            db.collection("Users").document(uid).get().addOnSuccessListener(doc -> {
                // Once the document is successfully retrieved, get the "role" field
                String role = doc.getString("role");

                // Determine the activity to launch based on the user's role
                if (role == null) {
                    // If the role is null (e.g., data not found or corrupted), redirect to Login
                    startActivity(new Intent(this, LoginActivity.class));
                } else if (role.equals("admin")) {
                    // If the role is "admin", go to AdminActivity
                    startActivity(new Intent(this, AdminActivity.class));
                } else if (role.equals("teacher")) {
                    // If the role is "teacher", go to TeacherActivity
                    startActivity(new Intent(this, TeacherActivity.class));
                } else {
                    // Default to StudentActivity if role is "student" or any other unexpected value
                    startActivity(new Intent(this, StudentActivity.class));
                }
                finish(); // Close MainActivity after redirecting, so user can't go back to it
            }).addOnFailureListener(e -> {
                // If fetching user data from Firestore fails (e.g., network error, document not found unexpectedly)
                // Redirect to LoginActivity and finish MainActivity
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            });

        } else {
            // If no user is signed in, redirect to the LoginActivity
            startActivity(new Intent(this, LoginActivity.class));
            finish(); // Close MainActivity
        }
    }
}