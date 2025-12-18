package com.example.tuitionapp.student;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tuitionapp.R;
import com.google.android.gms.auth.api.signin.*;
import com.google.android.gms.common.api.Scope;
import com.google.android.gms.tasks.Task;
import com.google.api.client.extensions.android.http.AndroidHttp;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.http.FileContent;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.*;
import java.util.*;

public class SubmitAssignmentActivity extends AppCompatActivity {

    private static final int PICK_FILE = 200; // Request code for picking a file
    private static final int REQUEST_SIGN_IN = 201; // Request code for Google Sign-In

    private TextView txtFileName; // TextView to display the selected file name
    private Uri selectedFileUri; // URI of the file selected by the user
    private GoogleSignInClient signInClient; // Google Sign-In client for authentication
    private Drive googleDriveService; // Google Drive service instance for file operations

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submit_assignment); // Link to the activity's XML layout

        txtFileName = findViewById(R.id.txtFileName); // Initialize TextView
        Button btnChooseFile = findViewById(R.id.btnChooseFile); // Initialize choose file button

        // Set OnClickListener for the choose file button
        btnChooseFile.setOnClickListener(v -> {
            // Check if Google Drive service is initialized
            if (googleDriveService == null) {
                Toast.makeText(this, "Drive not ready yet...", Toast.LENGTH_SHORT).show();
                return;
            }
            // Create an intent to allow the user to pick a PDF file
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("application/pdf"); // Specify PDF file type
            startActivityForResult(intent, PICK_FILE); // Start activity to pick file
        });

        // Configure Google Sign-In options
        GoogleSignInOptions signInOptions =
                new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestEmail() // Request user's email
                        // Request scope for accessing Google Drive files created by the app
                        .requestScopes(new Scope("https://www.googleapis.com/auth/drive.file"))
                        .build();

        // Get Google Sign-In client instance
        signInClient = GoogleSignIn.getClient(this, signInOptions);

        // Attempt silent sign-in for Google Drive
        signInClient.silentSignIn()
                .addOnSuccessListener(this::initializeDrive) // If successful, initialize Drive service
                .addOnFailureListener(e ->
                        // If silent sign-in fails, prompt user for interactive sign-in
                        startActivityForResult(signInClient.getSignInIntent(), REQUEST_SIGN_IN));
    }

    /**
     * Initializes the Google Drive service after successful Google Sign-In.
     * @param signInAccount The signed-in Google account.
     */
    private void initializeDrive(GoogleSignInAccount signInAccount) {
        // Create GoogleAccountCredential with the required scope
        GoogleAccountCredential credential =
                GoogleAccountCredential.usingOAuth2(this, Collections.singleton("https://www.googleapis.com/auth/drive.file"));
        credential.setSelectedAccount(signInAccount.getAccount()); // Set the signed-in account

        // Build the Google Drive service instance
        googleDriveService = new Drive.Builder(
                AndroidHttp.newCompatibleTransport(), // Use Android-compatible HTTP transport
                new GsonFactory(), // Use Gson for JSON parsing
                credential // Use the authenticated credential
        ).setApplicationName("TuitionApp").build(); // Set application name for API requests
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Handle result from Google Sign-In request
        if (requestCode == REQUEST_SIGN_IN && resultCode == RESULT_OK && data != null) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            if (task.isSuccessful()) {
                initializeDrive(task.getResult()); // If sign-in successful, initialize Drive
            } else {
                Toast.makeText(this, "Google Drive sign-in failed", Toast.LENGTH_SHORT).show();
            }
        }

        // Handle result from file picking request
        if (requestCode == PICK_FILE && resultCode == RESULT_OK && data != null) {
            selectedFileUri = data.getData(); // Get the URI of the selected file
            // Display the selected file name in the TextView
            txtFileName.setText("Selected: " + selectedFileUri.getLastPathSegment());
            uploadToDrive(selectedFileUri); // Proceed to upload the selected file to Google Drive
        }
    }

    /**
     * Uploads the selected file to Google Drive and records its link in Firestore.
     * @param uri The URI of the file to upload.
     */
    private void uploadToDrive(Uri uri) {
        // Perform file operations on a separate thread to avoid blocking the UI
        new Thread(() -> {
            try {
                // Open an InputStream to read the content of the selected file
                InputStream inputStream = getContentResolver().openInputStream(uri);
                // Create a temporary file in the app's cache directory
                java.io.File tempFile = new java.io.File(getCacheDir(), "submit_" + System.currentTimeMillis() + ".pdf");

                // Copy the content from the InputStream to the temporary file
                try (OutputStream outputStream = new FileOutputStream(tempFile)) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, len);
                    }
                }

                // Create metadata for the file to be uploaded to Drive
                File fileMetadata = new File();
                fileMetadata.setName("Submission_" + System.currentTimeMillis() + ".pdf"); // Set file name in Drive

                // Create FileContent object from the temporary file
                FileContent mediaContent = new FileContent("application/pdf", tempFile);

                // Upload the file to Google Drive
                File uploadedFile = googleDriveService.files()
                        .create(fileMetadata, mediaContent)
                        .setFields("id, webViewLink") // Request 'id' and 'webViewLink' fields in the response
                        .execute(); // Execute the upload operation

                String driveLink = uploadedFile.getWebViewLink(); // Get the web view link of the uploaded file

                // Prepare data to be stored in Firestore for the submission record
                Map<String, Object> data = new HashMap<>();
                data.put("studentId", FirebaseAuth.getInstance().getUid()); // Current student's UID
                data.put("fileUrl", driveLink); // Link to the uploaded file on Drive
                data.put("submittedAt", FieldValue.serverTimestamp()); // Timestamp of submission

                // Add the submission data to the "Submissions" collection in Firestore
                FirebaseFirestore.getInstance().collection("Submissions")
                        .add(data)
                        .addOnSuccessListener(doc -> runOnUiThread(() ->
                                // Show success message on UI thread
                                Toast.makeText(this, "✅ Assignment submitted!", Toast.LENGTH_LONG).show()))
                        .addOnFailureListener(e -> runOnUiThread(() ->
                                // Show Firestore error message on UI thread
                                Toast.makeText(this, "Firestore Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()));

            } catch (Exception e) {
                // Log and show any exceptions that occur during the upload process
                Log.e("DriveUpload", "Upload failed", e);
                runOnUiThread(() -> Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start(); // Start the new thread
    }
}