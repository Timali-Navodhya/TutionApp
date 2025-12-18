package com.example.tuitionapp.student;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tuitionapp.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ViewAttendanceActivity extends AppCompatActivity {

    RecyclerView recyclerView; // RecyclerView to display the list of attendance records
    List<String> timestamps = new ArrayList<>(); // List to store attendance timestamps

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_attendance); // Link to the activity's XML layout

        // Initialize RecyclerView and set its layout manager
        recyclerView = findViewById(R.id.recyclerAttendance);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Get an instance of the Firebase Firestore database
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        // Get the current user's UID (student ID) from Firebase Authentication
        String uid = FirebaseAuth.getInstance().getUid();

        // Query the "Attendance" collection for documents where "studentId" matches the current user's UID
        db.collection("Attendance").whereEqualTo("studentId", uid)
                .get().addOnSuccessListener(query -> {
                    // Iterate through each document in the query result
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        // Get the "timestamp" field, convert it to a Date, then to a String, and add to the list
                        if (doc.getTimestamp("timestamp") != null) {
                            timestamps.add(doc.getTimestamp("timestamp").toDate().toString());
                        }
                    }
                    // Set the AttendanceAdapter to the RecyclerView with the fetched timestamps
                    recyclerView.setAdapter(new AttendanceAdapter(timestamps));
                });
        // Note: This code currently lacks error handling (.addOnFailureListener) for the Firestore query.
        // It's recommended to add it to handle cases where data fetching might fail.
    }
}