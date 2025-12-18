package com.example.tuitionapp.student;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tuitionapp.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class StudentQRActivity extends AppCompatActivity {

    ImageView qrImage; // ImageView to display the generated QR code
    FirebaseAuth auth; // Firebase Authentication instance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_qractivity); // Link to the activity's XML layout

        // Initialize UI elements and Firebase instance
        qrImage = findViewById(R.id.qrImageView);
        auth = FirebaseAuth.getInstance();

        // Get the current user's UID (student ID) from Firebase Authentication
        // This UID will be encoded into the QR code for attendance tracking
        String uid = auth.getCurrentUser().getUid();

        try {
            // Create a BarcodeEncoder instance to generate the QR code
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            // Encode the student's UID into a QR code bitmap
            // Parameters: data (UID), format (QR_CODE), width, height
            Bitmap bitmap = barcodeEncoder.encodeBitmap(uid, BarcodeFormat.QR_CODE, 600, 600);
            // Set the generated QR code bitmap to the ImageView
            qrImage.setImageBitmap(bitmap);
        } catch (Exception e) {
            // If there's an error during QR code generation, show a Toast message
            Toast.makeText(this, "Failed to generate QR code", Toast.LENGTH_SHORT).show();
            e.printStackTrace(); // Print stack trace for debugging
        }
    }
}