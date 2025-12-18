package com.example.tuitionapp.student;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tuitionapp.R;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ViewAssignmentsActivity extends AppCompatActivity {

    RecyclerView recyclerView; // RecyclerView to display the list of assignments
    FirebaseFirestore db; // Firebase Firestore instance
    List<String> fileUrls = new ArrayList<>(); // List to store assignment file URLs

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_assignments); // Link to the activity's XML layout

        // Initialize RecyclerView and set its layout manager
        recyclerView = findViewById(R.id.recyclerAssignments);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Get an instance of the Firebase Firestore database
        db = FirebaseFirestore.getInstance();

        // Fetch documents from the "Assignments" collection in Firestore
        db.collection("Assignments").get().addOnSuccessListener(query -> {
            // Iterate through each document in the query result
            for (DocumentSnapshot doc : query.getDocuments()) {
                // Get the "fileUrl" field from each document and add it to the fileUrls list
                fileUrls.add(doc.getString("fileUrl"));
            }
            // Set the AssignmentAdapter to the RecyclerView with the fetched file URLs
            recyclerView.setAdapter(new AssignmentAdapter(fileUrls));
        });
        // Note: This code currently lacks error handling (.addOnFailureListener) for the Firestore query.
        // It's recommended to add it to handle cases where data fetching might fail.
    }
}