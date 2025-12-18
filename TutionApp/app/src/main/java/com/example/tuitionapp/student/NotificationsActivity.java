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

public class NotificationsActivity extends AppCompatActivity {

    RecyclerView recyclerView; // RecyclerView to display the list of notifications
    List<String> messages = new ArrayList<>(); // List to store notification messages
    NotificationAdapter adapter; // Adapter for the RecyclerView

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications); // Link to the activity's XML layout

        // Initialize RecyclerView and set its layout manager
        recyclerView = findViewById(R.id.recyclerNotifications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize the adapter with the messages list and set it to the RecyclerView
        adapter = new NotificationAdapter(messages);
        recyclerView.setAdapter(adapter);

        // Get an instance of the Firebase Firestore database
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Fetch documents from the "Notifications" collection in Firestore
        db.collection("Notifications").get().addOnSuccessListener(query -> {
            // Iterate through each document in the query result
            for (DocumentSnapshot doc : query.getDocuments()) {
                // Get the "message" field from each document and add it to the messages list
                messages.add(doc.getString("message"));
            }
            // Notify the adapter that the data set has changed, so the RecyclerView can refresh
            adapter.notifyDataSetChanged();
        });
        // Note: This code currently lacks error handling (.addOnFailureListener) for the Firestore query.
        // It's recommended to add it to handle cases where data fetching might fail.
    }
}