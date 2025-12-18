package com.example.tuitionapp.student;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tuitionapp.R;

import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder> {

    private final List<String> timestamps; // List to hold attendance timestamps (e.g., dates)

    // Constructor to initialize the adapter with a list of timestamps
    public AttendanceAdapter(List<String> timestamps) {
        this.timestamps = timestamps;
    }

    @NonNull
    @Override
    // Called when RecyclerView needs a new ViewHolder of the given type to represent an item
    public AttendanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the custom layout for a single attendance item
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.attendance_item, parent, false);
        return new AttendanceViewHolder(v); // Return a new AttendanceViewHolder instance
    }

    @Override
    // Called by RecyclerView to display the data at the specified position
    public void onBindViewHolder(@NonNull AttendanceViewHolder holder, int position) {
        // Set the text of the TextView to the timestamp at the current position
        holder.dateText.setText(timestamps.get(position));
    }

    @Override
    // Returns the total number of items in the data set held by the adapter
    public int getItemCount() {
        return timestamps.size(); // Return the number of timestamps in the list
    }

    // ViewHolder class to hold references to the UI components of each list item
    static class AttendanceViewHolder extends RecyclerView.ViewHolder {
        TextView dateText; // TextView to display the attendance date/timestamp

        AttendanceViewHolder(@NonNull View itemView) {
            super(itemView);
            // Find the TextView within the item's layout
            dateText = itemView.findViewById(R.id.attendanceDate);
        }
    }
}