package com.example.tuitionapp.teacher;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.webkit.MimeTypeMap;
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
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.*;
import java.util.*;

public class UploadMaterialActivity extends AppCompatActivity {

    private static final int PICK_FILE = 101; // Request code for picking a file
    private static final int REQUEST_SIGN_IN = 102; // Request code for Google Sign-In

    private TextView txtSelectedFile; // TextView to display the selected file name
    private Uri fileUri; // URI of the file selected by the user
    private GoogleSignInClient signInClient; // Google Sign-In client for authentication
    private Drive googleDriveService; // Google Drive service instance for file operations

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_material); // Link to the activity's XML layout

        txtSelectedFile = findViewById(R.id.txtSelectedFile); // Initialize TextView
        Button uploadBtn = findViewById(R.id.btnUploadMaterial); // Initialize upload button

        // Set OnClickListener for the upload button
        uploadBtn.setOnClickListener(v -> {
            // Check if Google Drive service is initialized
            if (googleDriveService == null) {
                Toast.makeText(this, "Drive not ready yet, please wait...", Toast.LENGTH_SHORT).show();
                return;
            }
            // Create an intent to allow the user to pick any file type
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*"); // Allow any file type
            startActivityForResult(intent, PICK_FILE); // Start activity to pick file
        });

        // Configure Google Sign-In options
        GoogleSignInOptions signInOptions =
                new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        // Request scope for accessing Google Drive files created by the app
                        .requestScopes(new Scope("https://www.googleapis.com/auth/drive.file"))
                        .requestEmail() // Request user's email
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

        Log.d("DriveInit", "Drive initialized"); // Log Drive initialization status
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
                Toast.makeText(this, "Drive sign-in failed", Toast.LENGTH_SHORT).show();
            }
        }

        // Handle result from file picking request
        if (requestCode == PICK_FILE && resultCode == RESULT_OK && data != null) {
            fileUri = data.getData(); // Get the URI of the selected file
            if (fileUri != null) {
                String name = fileUri.getLastPathSegment(); // Get the last path segment as file name
                txtSelectedFile.setText("Selected: " + name); // Display selected file name
                uploadToDrive(fileUri); // Proceed to upload the selected file to Google Drive
            } else {
                Toast.makeText(this, "No file selected", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Uploads the selected file to Google Drive and records its link in Firestore.
     * @param uri The URI of the file to upload.
     */
    private void uploadToDrive(Uri uri) {
        // Check if Google Drive service is initialized before proceeding
        if (googleDriveService == null) {
            Toast.makeText(this, "Drive service not initialized", Toast.LENGTH_SHORT).show();
            return;
        }

        // Perform file operations on a separate thread to avoid blocking the UI
        new Thread(() -> {
            try {
                // Open an InputStream to read the content of the selected file
                InputStream inputStream = getContentResolver().openInputStream(uri);
                // Get the file extension from the MIME type
                String extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(getContentResolver().getType(uri));
                if (extension == null) extension = "file"; // Default to "file" if extension not found
                String fileName = "Material_" + System.currentTimeMillis() + "." + extension; // Generate unique file name

                // Create a temporary file in the app's cache directory
                java.io.File tempFile = new java.io.File(getCacheDir(), fileName);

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
                fileMetadata.setName(fileName); // Set file name in Drive

                // Create FileContent object from the temporary file and its MIME type
                FileContent mediaContent = new FileContent(getContentResolver().getType(uri), tempFile);

                // Upload the file to Google Drive
                File uploadedFile = googleDriveService.files()
                        .create(fileMetadata, mediaContent)
                        .setFields("id, webViewLink") // Request 'id' and 'webViewLink' fields in the response
                        .execute(); // Execute the upload operation

                String driveLink = uploadedFile.getWebViewLink(); // Get the web view link of the uploaded file

                // Prepare data to be stored in Firestore for the material record
                Map<String, Object> material = new HashMap<>();
                material.put("fileUrl", driveLink); // Link to the uploaded file on Drive
                material.put("uploadedAt", FieldValue.serverTimestamp()); // Timestamp of upload

                // Add the material data to the "Materials" collection in Firestore
                FirebaseFirestore.getInstance().collection("Materials")
                        .add(material)
                        .addOnSuccessListener(doc -> runOnUiThread(() ->
                                // Show success message on UI thread
                                Toast.makeText(this, "Material uploaded!", Toast.LENGTH_LONG).show()))
                        .addOnFailureListener(e -> runOnUiThread(() ->
                                // Show Firestore error message on UI thread
                                Toast.makeText(this, "Firestore error: " + e.getMessage(), Toast.LENGTH_LONG).show()));

            } catch (Exception e) {
                // Log the full exception trace for debugging
                Log.e("DriveUpload", "Upload failed", e);
                runOnUiThread(() ->
                        // Show a detailed error message on the UI thread
                        Toast.makeText(this, "Upload failed: " + e.toString(), Toast.LENGTH_LONG).show());
            }
        }).start(); // Start the new thread
    }
}