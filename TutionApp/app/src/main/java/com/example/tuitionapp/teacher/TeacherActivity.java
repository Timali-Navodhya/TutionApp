package com.example.tuitionapp.teacher;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tuitionapp.LoginActivity;
import com.example.tuitionapp.R;
import com.google.firebase.auth.FirebaseAuth;

public class TeacherActivity extends AppCompatActivity {

    private static final int FILE_SELECT_CODE = 1000; // A constant for file selection (not directly used here, but good practice)

    // Declare UI buttons for various teacher actions
    Button btnTakeAttendance, btnUploadAssignment, btnUploadMaterial, btnUploadResults, btnViewSubmissions, btnSendNotification;

    @SuppressLint("MissingInflatedId") // Suppress lint warning for potentially missing view IDs
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher); // Link to the teacher dashboard XML layout

        // Initialize the logout button
        Button logoutBtn = findViewById(R.id.logoutBtn);

        // Initialize other teacher action buttons by finding them in the layout
        btnTakeAttendance = findViewById(R.id.btnTakeAttendance);
        btnUploadAssignment = findViewById(R.id.btnUploadAssignment);
        btnUploadMaterial = findViewById(R.id.btnUploadMaterial);
        btnUploadResults = findViewById(R.id.btnUploadResults);
        btnViewSubmissions = findViewById(R.id.btnViewSubmissions);
        btnSendNotification = findViewById(R.id.btnSendNotification); // Initialize the new button reference

        // Set OnClickListener for "Take Attendance" button to navigate to QRScanActivity
        btnTakeAttendance.setOnClickListener(v -> startActivity(new Intent(this, QRScanActivity.class)));
        // Set OnClickListener for "Upload Assignment" button to navigate to UploadAssignmentActivity
        btnUploadAssignment.setOnClickListener(v -> startActivity(new Intent(this, UploadAssignmentActivity.class)));
        // Set OnClickListener for "Upload Material" button to navigate to UploadMaterialActivity
        btnUploadMaterial.setOnClickListener(v -> startActivity(new Intent(this, UploadMaterialActivity.class)));
        // Set OnClickListener for "Upload Results" button to navigate to UploadResultsActivity
        btnUploadResults.setOnClickListener(v -> startActivity(new Intent(this, UploadResultsActivity.class)));
        // Set OnClickListener for "View Submissions" button to navigate to SubmissionViewActivity
        btnViewSubmissions.setOnClickListener(v -> startActivity(new Intent(this, SubmissionViewActivity.class)));
        // Set OnClickListener for "Send Notification" button to navigate to SendNotificationActivity
        btnSendNotification.setOnClickListener(v -> startActivity(new Intent(this, SendNotificationActivity.class)));

        // Set OnClickListener for the logout button
        logoutBtn.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut(); // Sign out the current user from Firebase
            Intent intent = new Intent(this, LoginActivity.class); // Create an intent to go to LoginActivity
            // Clear the activity stack to prevent going back to teacher screen after logout
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent); // Start the LoginActivity
        });
    }
}