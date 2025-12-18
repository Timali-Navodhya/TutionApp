package com.example.tuitionapp.student;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tuitionapp.LoginActivity;
import com.example.tuitionapp.R;
import com.google.firebase.auth.FirebaseAuth;

public class StudentActivity extends AppCompatActivity {

    // Declare UI buttons for various student actions
    Button btnViewAttendance, btnViewResults, btnViewAssignments,
            btnSubmitAssignment, btnNotifications, btnShowQR;

    @SuppressLint("MissingInflatedId") // Suppress lint warning for potentially missing view IDs
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student); // Link to the student dashboard XML layout

        // Initialize the logout button
        Button logoutBtn = findViewById(R.id.logoutBtn);

        // Initialize other student action buttons by finding them in the layout
        btnViewAttendance = findViewById(R.id.btnViewAttendance);
        btnViewResults = findViewById(R.id.btnViewResults);
        btnViewAssignments = findViewById(R.id.btnViewAssignments);
        btnSubmitAssignment = findViewById(R.id.btnSubmitAssignment);
        btnNotifications = findViewById(R.id.btnNotifications);
        btnShowQR = findViewById(R.id.btnShowQR);

        // Set OnClickListener for "View Attendance" button to navigate to ViewAttendanceActivity
        btnViewAttendance.setOnClickListener(v -> startActivity(new Intent(this, ViewAttendanceActivity.class)));
        // Set OnClickListener for "View Results" button to navigate to ViewResultsActivity
        btnViewResults.setOnClickListener(v -> startActivity(new Intent(this, ViewResultsActivity.class)));
        // Set OnClickListener for "View Assignments" button to navigate to ViewAssignmentsActivity
        btnViewAssignments.setOnClickListener(v -> startActivity(new Intent(this, ViewAssignmentsActivity.class)));
        // Set OnClickListener for "Submit Assignment" button to navigate to SubmitAssignmentActivity
        btnSubmitAssignment.setOnClickListener(v -> startActivity(new Intent(this, SubmitAssignmentActivity.class)));
        // Set OnClickListener for "Notifications" button to navigate to NotificationsActivity
        btnNotifications.setOnClickListener(v -> startActivity(new Intent(this, NotificationsActivity.class)));
        // Set OnClickListener for "Show QR" button to navigate to StudentQRActivity
        btnShowQR.setOnClickListener(v -> startActivity(new Intent(this, StudentQRActivity.class)));

        // Set OnClickListener for the logout button
        logoutBtn.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut(); // Sign out the current user from Firebase
            Intent intent = new Intent(this, LoginActivity.class); // Create an intent to go to LoginActivity
            // Clear the activity stack to prevent going back to student screen after logout
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent); // Start the LoginActivity
        });
    }
}