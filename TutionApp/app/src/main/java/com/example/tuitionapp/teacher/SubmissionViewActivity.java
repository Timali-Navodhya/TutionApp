package com.example.tuitionapp.teacher;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tuitionapp.R;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class SubmissionViewActivity extends AppCompatActivity {

    RecyclerView recyclerView; // RecyclerView to display the list of submissions
    List<String> submissionUrls = new ArrayList<>(); // List to store submission file URLs
    List<String> studentIds = new ArrayList<>();     // List to store student IDs for each submission

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submission_view); // Link to the activity's XML layout

        // Initialize RecyclerView and set its layout manager
        recyclerView = findViewById(R.id.recyclerSubmissions);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Get an instance of the Firebase Firestore database and fetch submissions
        FirebaseFirestore.getInstance().collection("Submissions").get()
                .addOnSuccessListener(query -> {
                    // Iterate through each document in the query result
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        String fileUrl = doc.getString("fileUrl");     // Get the submission file URL
                        String studentId = doc.getString("studentId"); // Get the student ID

                        // Add to lists only if both fileUrl and studentId are present
                        if (fileUrl != null && studentId != null) {
                            submissionUrls.add(fileUrl);
                            studentIds.add(studentId);
                        }
                    }
                    // Set the SubmissionAdapter to the RecyclerView with the fetched data
                    recyclerView.setAdapter(new SubmissionAdapter(submissionUrls, studentIds));
                });
        // Note: This code currently lacks error handling (.addOnFailureListener) for the Firestore query.
        // It's recommended to add it to handle cases where data fetching might fail.
    }
}