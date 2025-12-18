package com.example.tuitionapp.teacher;

import android.content.Intent;
import android.net.Uri;
import android.view.*;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tuitionapp.R;

import java.util.List;

public class SubmissionAdapter extends RecyclerView.Adapter<SubmissionAdapter.ViewHolder> {

    List<String> urls;       // List to hold submission file URLs
    List<String> studentIds; // List to hold student IDs corresponding to each submission

    // Constructor to initialize the adapter with lists of URLs and student IDs
    public SubmissionAdapter(List<String> urls, List<String> studentIds) {
        this.urls = urls;
        this.studentIds = studentIds;
    }

    // ViewHolder class to hold references to the UI components of each list item
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtStudentId;  // TextView to display the student ID
        ImageView btnDownload;  // ImageView (button) for download action

        // Constructor for the ViewHolder
        ViewHolder(View itemView) {
            super(itemView);
            txtStudentId = itemView.findViewById(R.id.txtAssignmentName); // Reusing ID from assignment_item layout
            btnDownload = itemView.findViewById(R.id.btnDownload);       // Reusing ID from assignment_item layout
        }
    }

    @NonNull
    @Override
    // Called when RecyclerView needs a new ViewHolder of the given type to represent an item
    public SubmissionAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the custom layout for a single submission item (reusing assignment_item layout)
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.assignment_item, parent, false);
        return new ViewHolder(view); // Return a new ViewHolder instance
    }

    @Override
    // Called by RecyclerView to display the data at the specified position
    public void onBindViewHolder(@NonNull SubmissionAdapter.ViewHolder holder, int position) {
        String studentId = studentIds.get(position); // Get the student ID for the current position
        String url = urls.get(position);             // Get the URL for the current position

        // Set the student ID to the TextView, prefixed with an emoji for clarity
        holder.txtStudentId.setText("👤 " + studentId);

        // Set an OnClickListener for the download button
        holder.btnDownload.setOnClickListener(v -> {
            // Create an implicit intent to view the URL in a browser or suitable app
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            v.getContext().startActivity(intent); // Start the activity to open the URL
        });
    }

    @Override
    // Returns the total number of items in the data set held by the adapter
    public int getItemCount() {
        return urls.size(); // Return the number of submissions (based on URLs list size)
    }
}