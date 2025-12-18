package com.example.tuitionapp.student;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tuitionapp.R;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    private final List<String> messages; // List to hold notification messages

    // Constructor to initialize the adapter with a list of messages
    public NotificationAdapter(List<String> messages) {
        this.messages = messages;
    }

    @NonNull
    @Override
    // Called when RecyclerView needs a new ViewHolder of the given type to represent an item
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the custom layout for a single notification item
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new NotificationViewHolder(view); // Return a new NotificationViewHolder instance
    }

    @Override
    // Called by RecyclerView to display the data at the specified position
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        // Set the text of the TextView to the message at the current position
        holder.txtMessage.setText(messages.get(position));
        // Note: The icon (ImageView) is declared but not set here.
        // If different icons are needed per notification type, logic would be added here.
    }

    @Override
    // Returns the total number of items in the data set held by the adapter
    public int getItemCount() {
        return messages.size(); // Return the number of messages in the list
    }

    // ViewHolder class to hold references to the UI components of each list item
    static class NotificationViewHolder extends RecyclerView.ViewHolder {
        TextView txtMessage; // TextView to display the notification message
        ImageView icon;      // ImageView for a notification icon

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            // Find UI components within the item's layout
            txtMessage = itemView.findViewById(R.id.txtNotificationMessage);
            icon = itemView.findViewById(R.id.iconNotification);
        }
    }
}