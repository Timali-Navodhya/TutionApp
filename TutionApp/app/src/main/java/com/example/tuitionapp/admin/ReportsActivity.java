package com.example.tuitionapp.admin;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tuitionapp.R;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class ReportsActivity extends AppCompatActivity {

    // Declare TextViews to display report data
    TextView attendanceReport, submissionsReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports); // Link to the activity's XML layout

        // Initialize TextViews by finding them in the layout
        attendanceReport = findViewById(R.id.attendanceReport);
        submissionsReport = findViewById(R.id.submissionsReport);

        // Get an instance of the Firebase Firestore database
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Create a Task to fetch all documents from the "Attendance" collection
        Task<QuerySnapshot> attendance = db.collection("Attendance").get();
        // Create a Task to fetch all documents from the "Submissions" collection
        Task<QuerySnapshot> submissions = db.collection("Submissions").get();

        // Use Tasks.whenAllSuccess to wait for both Firestore queries to complete successfully
        Tasks.whenAllSuccess(attendance, submissions).addOnSuccessListener(list -> {
            // Get the number of documents (records) from the attendance query result
            int attCount = attendance.getResult().size();
            // Get the number of documents (records) from the submissions query result
            int subCount = submissions.getResult().size();

            // Update the attendance report TextView with the count
            attendanceReport.setText("🗓️ Attendance Records: " + attCount);
            // Update the submissions report TextView with the count
            submissionsReport.setText("📄 Submissions: " + subCount);
        });
        // Note: This code currently lacks error handling (.addOnFailureListener) for the Firestore queries.
        // It's recommended to add it to handle cases where data fetching might fail.
    }
}