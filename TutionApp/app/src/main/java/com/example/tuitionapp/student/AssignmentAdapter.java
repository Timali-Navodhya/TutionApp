package com.example.tuitionapp.student;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tuitionapp.R;

import java.util.List;

public class AssignmentAdapter extends RecyclerView.Adapter<AssignmentAdapter.ViewHolder> {

    private final List<String> urls; // List to hold assignment file URLs

    // Constructor to initialize the adapter with a list of URLs
    public AssignmentAdapter(List<String> urls) {
        this.urls = urls;
    }

    // ViewHolder class to hold references to the UI components of each list item
    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView iconFile;    // ImageView for file icon
        TextView txtFileName;  // TextView for file name
        ImageView btnDownload; // ImageView (button) for download action

        public ViewHolder(View view) {
            super(view);
            // Find UI components within the item's layout
            iconFile = view.findViewById(R.id.imgAssignment);
            txtFileName = view.findViewById(R.id.txtAssignmentName);
            btnDownload = view.findViewById(R.id.btnDownload);
        }
    }

    @NonNull
    @Override
    // Called when RecyclerView needs a new ViewHolder of the given type to represent an item
    public AssignmentAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the custom layout for a single assignment item
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.assignment_item, parent, false);
        return new ViewHolder(view); // Return a new ViewHolder instance
    }

    @Override
    // Called by RecyclerView to display the data at the specified position
    public void onBindViewHolder(@NonNull AssignmentAdapter.ViewHolder holder, int position) {
        String url = urls.get(position); // Get the URL for the current position

        // Extract file name from the URL (basic extraction: everything after the last slash)
        String fileName = url.substring(url.lastIndexOf("/") + 1);
        holder.txtFileName.setText(fileName); // Set the extracted file name to the TextView

        // Set an OnClickListener for the download button
        holder.btnDownload.setOnClickListener(v -> {
            // Create an implicit intent to view the URL in a browser or suitable app
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            v.getContext().startActivity(browserIntent); // Start the activity to open the URL
        });
    }

    @Override
    // Returns the total number of items in the data set held by the adapter
    public int getItemCount() {
        return urls.size(); // Return the number of URLs in the list
    }
}