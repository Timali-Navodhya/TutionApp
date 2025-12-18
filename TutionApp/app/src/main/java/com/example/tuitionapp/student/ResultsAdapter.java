package com.example.tuitionapp.student;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.tuitionapp.R;

import java.util.List;

public class ResultsAdapter extends RecyclerView.Adapter<ResultsAdapter.ViewHolder> {
    List<String> items; // List to hold the result items (e.g., scores, grades)

    // Constructor to initialize the adapter with a list of items
    ResultsAdapter(List<String> items) {
        this.items = items;
    }

    // ViewHolder class to hold references to the UI components of each list item
    class ViewHolder extends RecyclerView.ViewHolder {
        TextView text; // TextView to display the result item

        // Constructor for the ViewHolder
        ViewHolder(View view) {
            super(view);
            text = view.findViewById(R.id.txtResult); // Find the TextView within the item's layout
        }
    }

    @Override
    // Called when RecyclerView needs a new ViewHolder of the given type to represent an item
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // Inflate the custom layout for a single result item
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.result_item, parent, false);
        return new ViewHolder(view); // Return a new ViewHolder instance
    }

    @Override
    // Called by RecyclerView to display the data at the specified position
    public void onBindViewHolder(ViewHolder holder, int position) {
        // Set the text of the TextView to the item at the current position
        holder.text.setText(items.get(position));
    }

    @Override
    // Returns the total number of items in the data set held by the adapter
    public int getItemCount() {
        return items.size(); // Return the number of items in the list
    }
}