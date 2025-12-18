package com.example.tuitionapp.student;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tuitionapp.R;
import com.google.firebase.firestore.*; // Import all necessary Firestore classes

import java.util.*;

public class ViewResultsActivity extends AppCompatActivity {

    RecyclerView recyclerView; // RecyclerView to display the list of results
    List<String> results = new ArrayList<>(); // List to store formatted result strings
    FirebaseFirestore db; // Firebase Firestore instance

    int fetchedCount = 0; // Counter for successfully fetched results (including course names)
    int totalResults = 0; // Total number of results documents in the "Results" collection

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_results); // Link to the activity's XML layout

        // Initialize RecyclerView and set its layout manager
        recyclerView = findViewById(R.id.recyclerResults);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Get an instance of the Firebase Firestore database
        db = FirebaseFirestore.getInstance();

        // Start fetching all results from Firestore
        fetchAllResults();
    }

    /**
     * Fetches all result documents from the "Results" collection in Firestore.
     * For each result, it then fetches the associated course name.
     */
    private void fetchAllResults() {
        db.collection("Results").get() // Get all documents from "Results" collection
                .addOnSuccessListener(query -> {
                    // Check if the query result is empty
                    if (query.isEmpty()) {
                        Toast.makeText(this, "No results found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    totalResults = query.size(); // Set the total number of results to expect

                    // Iterate through each result document
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        String courseId = doc.getString("courseId"); // Get the course ID
                        String marks = doc.getString("marks");       // Get the marks

                        // If both courseId and marks are present, fetch the course name
                        if (courseId != null && marks != null) {
                            fetchCourseName(courseId, marks);
                        } else {
                            // If data is incomplete, increment fetchedCount and check if UI can be updated
                            fetchedCount++;
                            checkAndUpdateUI();
                        }
                    }
                })
                .addOnFailureListener(e ->
                        // Show error if fetching results fails
                        Toast.makeText(this, "Failed to fetch: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    /**
     * Fetches the name of a course based on its ID from the "Courses" collection.
     * Once fetched, it formats the result string and adds it to the list.
     * @param courseId The ID of the course.
     * @param marks The marks for that course.
     */
    private void fetchCourseName(String courseId, String marks) {
        db.collection("Courses").document(courseId).get() // Get the course document by its ID
                .addOnSuccessListener(courseDoc -> {
                    String courseName = courseDoc.getString("name"); // Get the course name
                    if (courseName == null) courseName = "Unknown"; // Default to "Unknown" if name is null

                    // Add the formatted result string to the list
                    results.add("Subject: " + courseName + "\nMarks: " + marks);

                    fetchedCount++; // Increment the fetched count
                    checkAndUpdateUI(); // Check if all data is fetched to update UI
                })
                .addOnFailureListener(e -> {
                    // If fetching course name fails, use courseId as fallback and add to list
                    results.add("Subject: " + courseId + "\nMarks: " + marks);
                    fetchedCount++; // Increment fetched count even on failure
                    checkAndUpdateUI(); // Check if all data is fetched to update UI
                });
    }

    /**
     * Checks if all expected results (and their corresponding course names) have been fetched.
     * If so, it sets the adapter to the RecyclerView.
     */
    private void checkAndUpdateUI() {
        if (fetchedCount == totalResults) {
            // Once all data is fetched, set the adapter to the RecyclerView
            recyclerView.setAdapter(new ResultsAdapter(results));
        }
    }

    /**
     * Inner class for RecyclerView Adapter for displaying results.
     * This adapter takes a list of strings and displays them in a TextView.
     */
    class ResultsAdapter extends RecyclerView.Adapter<ResultsAdapter.ViewHolder> {
        List<String> items; // List of result strings to display

        // Constructor for the adapter
        ResultsAdapter(List<String> items) {
            this.items = items;
        }

        // ViewHolder class to hold references to the UI components of each list item
        class ViewHolder extends RecyclerView.ViewHolder {
            android.widget.TextView text; // TextView to display the result string

            // Constructor for the ViewHolder
            ViewHolder(android.view.View itemView) {
                super(itemView);
                text = itemView.findViewById(R.id.txtResult); // Find the TextView in the item layout
            }
        }

        @NonNull
        @Override
        // Called when RecyclerView needs a new ViewHolder of the given type
        public ViewHolder onCreateViewHolder(@NonNull android.view.ViewGroup parent, int viewType) {
            // Inflate the custom layout for a single result item
            android.view.View view = android.view.LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.result_item, parent, false);
            return new ViewHolder(view); // Return a new ViewHolder instance
        }

        @Override
        // Called by RecyclerView to display the data at the specified position
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            // Set the text of the TextView to the result string at the current position
            holder.text.setText(items.get(position));
        }

        @Override
        // Returns the total number of items in the data set held by the adapter
        public int getItemCount() {
            return items.size(); // Return the number of items in the list
        }
    }
}