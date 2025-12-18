package com.example.tuitionapp.teacher;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tuitionapp.R;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class SendNotificationActivity extends AppCompatActivity {

    EditText edtMessage; // EditText for typing the notification message
    Button btnSend;      // Button to send the notification
    FirebaseFirestore db; // Firebase Firestore database instance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_notification); // Link to the activity's XML layout

        // Initialize UI elements
        edtMessage = findViewById(R.id.edtMessage);
        btnSend = findViewById(R.id.btnSendNotification);
        // Get an instance of the Firebase Firestore database
        db = FirebaseFirestore.getInstance();

        // Set an OnClickListener for the send button
        btnSend.setOnClickListener(v -> {
            String message = edtMessage.getText().toString().trim(); // Get the message from EditText and trim whitespace

            // Validate if the message is empty
            if (message.isEmpty()) {
                Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
                return; // Stop execution if message is empty
            }

            // Create a HashMap to store the notification data
            Map<String, Object> notification = new HashMap<>();
            notification.put("message", message); // Put the message into the map

            // Add the notification data to the "Notifications" collection in Firestore
            db.collection("Notifications").add(notification)
                    .addOnSuccessListener(docRef -> {
                        // If successful, show a success toast and clear the EditText
                        Toast.makeText(this, "Notification sent", Toast.LENGTH_SHORT).show();
                        edtMessage.setText(""); // Clear the input field
                    })
                    .addOnFailureListener(e ->
                            // If failed, show an error toast with the error message
                            Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }
}