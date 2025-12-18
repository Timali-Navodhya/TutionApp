package com.example.tuitionapp.admin;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tuitionapp.LoginActivity;
import com.example.tuitionapp.R;
import com.google.firebase.auth.FirebaseAuth;

public class AdminActivity extends AppCompatActivity {

    // Declare UI buttons for various admin actions
    Button btnAddStudent, btnAddTeacher, btnAssignCourse, btnViewReports;

    @SuppressLint("MissingInflatedId") // Suppress lint warning for potentially missing view IDs
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin); // Link to the admin dashboard XML layout

        // Initialize the logout button
        Button logoutBtn = findViewById(R.id.logoutBtn);

        // Initialize other admin action buttons by finding them in the layout
        btnAddStudent = findViewById(R.id.btnAddStudent);
        btnAddTeacher = findViewById(R.id.btnAddTeacher);
        btnAssignCourse = findViewById(R.id.btnAssignCourse);
        btnViewReports = findViewById(R.id.btnViewReports);

        // Set OnClickListener for "Add Student" button to navigate to AddStudentActivity
        btnAddStudent.setOnClickListener(v -> startActivity(new Intent(this, AddStudentActivity.class)));
        // Set OnClickListener for "Add Teacher" button to navigate to AddTeacherActivity
        btnAddTeacher.setOnClickListener(v -> startActivity(new Intent(this, AddTeacherActivity.class)));
        // Set OnClickListener for "Assign Course" button to navigate to AssignCourseActivity
        btnAssignCourse.setOnClickListener(v -> startActivity(new Intent(this, AssignCourseActivity.class)));
        // Set OnClickListener for "View Reports" button to navigate to ReportsActivity
        btnViewReports.setOnClickListener(v -> startActivity(new Intent(this, ReportsActivity.class)));

        // Set OnClickListener for the logout button
        logoutBtn.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut(); // Sign out the current user from Firebase
            Intent intent = new Intent(this, LoginActivity.class); // Create an intent to go to LoginActivity
            // Clear the activity stack to prevent going back to admin screen after logout
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent); // Start the LoginActivity
        });
    }
}