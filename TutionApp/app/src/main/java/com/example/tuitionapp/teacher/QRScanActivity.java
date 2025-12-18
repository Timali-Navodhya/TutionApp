package com.example.tuitionapp.teacher;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.tuitionapp.R;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.util.HashMap;
import java.util.Map;

public class QRScanActivity extends AppCompatActivity {

    private static final int CAMERA_REQUEST_CODE = 101; // Request code for camera permission

    private Button btnScan; // Button to start QR scan
    private ImageView imgQR; // ImageView (likely for a placeholder or instructions)
    private TextView txtInstruction; // TextView for instructions

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qrscan); // Link to the activity's XML layout

        // Initialize UI elements
        btnScan = findViewById(R.id.btnStartScan);
        imgQR = findViewById(R.id.imgQR);
        txtInstruction = findViewById(R.id.txtInstruction);

        // Request camera permission at runtime if not already granted
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_REQUEST_CODE);
        }

        // Set OnClickListener for the scan button
        btnScan.setOnClickListener(v -> {
            // Check if camera permission is granted before starting scan
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                startQRScan(); // Start the QR scanning process
            } else {
                Toast.makeText(this, "Camera permission is required to scan", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Initializes and starts the QR code scanner.
     */
    private void startQRScan() {
        IntentIntegrator integrator = new IntentIntegrator(QRScanActivity.this);
        integrator.setPrompt("Scan Student QR Code"); // Set prompt text for the scanner
        integrator.setOrientationLocked(false); // Allow orientation changes
        integrator.setBeepEnabled(true); // Enable beep sound on successful scan
        integrator.setBarcodeImageEnabled(true); // Capture barcode image
        integrator.setCaptureActivity(CaptureActivityPortrait.class); // Use a custom capture activity for portrait mode
        integrator.initiateScan(); // Start the scan
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // Parse the result from the QR code scanner activity
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);

        if (result != null) {
            if (result.getContents() != null) {
                String studentId = result.getContents(); // Get the scanned QR code content (student ID)
                Log.d("QR_RESULT", "Scanned ID: " + studentId); // Log the scanned ID

                // Get Firebase Firestore instance
                FirebaseFirestore db = FirebaseFirestore.getInstance();
                // Prepare attendance data to be stored
                Map<String, Object> attendance = new HashMap<>();
                attendance.put("studentId", studentId); // Store the scanned student ID
                attendance.put("timestamp", FieldValue.serverTimestamp()); // Store server timestamp for attendance

                // Add attendance record to the "Attendance" collection in Firestore
                db.collection("Attendance").add(attendance)
                        .addOnSuccessListener(doc -> {
                            // On success, show a success toast and finish the activity
                            Toast.makeText(this, "Attendance marked", Toast.LENGTH_LONG).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            // On failure, show an error toast
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            } else {
                Log.d("QR_RESULT", "Scan cancelled or empty"); // Log if scan was cancelled or empty
                Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show(); // Inform user
            }
        } else {
            Log.d("QR_RESULT", "Scan returned null result"); // Log if result is null
            super.onActivityResult(requestCode, resultCode, data); // Call super method for unhandled results
        }
    }

    // Callback for the result of requesting permissions
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_REQUEST_CODE) {
            // Check if camera permission was granted
            if (grantResults.length == 0 || grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                // If permission denied, inform user and close activity
                Toast.makeText(this, "Camera permission denied. Cannot scan QR code.", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }
}