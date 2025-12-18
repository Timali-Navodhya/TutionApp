package com.example.tuitionapp.teacher;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tuitionapp.R;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.*;

public class UploadResultsActivity extends AppCompatActivity {

    AutoCompleteTextView studentSpinner, courseSpinner; // AutoCompleteTextViews for student email and course name
    EditText marks; // EditText for entering marks
    Button btnUploadResult; // Button to upload the result
    FirebaseFirestore db; // Firebase Firestore instance
    Map<String, String> studentMap = new HashMap<>(); // Map to store student email to UID mapping
    Map<String, String> courseMap = new HashMap<>(); // Map to store course name to ID mapping

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_results); // Link to the activity's XML layout

        // Initialize UI elements by finding them in the layout
        studentSpinner = findViewById(R.id.studentSpinner);
        courseSpinner = findViewById(R.id.courseSpinner);
        marks = findViewById(R.id.marks);
        btnUploadResult = findViewById(R.id.btnUploadResult);
        // Get an instance of the Firebase Firestore database
        db = FirebaseFirestore.getInstance();

        // Load student emails and course names into their respective AutoCompleteTextViews
        loadStudents();
        loadCourses();

        // Set up dropdown behavior for better user experience (show dropdown on focus and click)
        setupDropdownBehavior(studentSpinner);
        setupDropdownBehavior(courseSpinner);

        // Set an OnClickListener for the upload result button
        btnUploadResult.setOnClickListener(v -> {
            String studentEmail = studentSpinner.getText().toString().trim(); // Get student email
            String courseName = courseSpinner.getText().toString().trim();   // Get course name
            String markValue = marks.getText().toString().trim();            // Get marks value

            // Retrieve student UID and course ID using the stored maps
            String studentUid = studentMap.get(studentEmail);
            String courseId = courseMap.get(courseName);

            // Validate if all fields are filled and valid selections are made
            if (studentUid == null || courseId == null || markValue.isEmpty()) {
                Toast.makeText(this, "Please fill all fields with valid values", Toast.LENGTH_SHORT).show();
                return; // Stop execution if validation fails
            }

            // Create a HashMap to store the result data
            Map<String, Object> result = new HashMap<>();
            result.put("studentId", studentUid); // Student's UID
            result.put("courseId", courseId);   // Course ID
            result.put("marks", markValue);     // Marks obtained

            // Add the new result data to the "Results" collection in Firestore
            db.collection("Results").add(result)
                    .addOnSuccessListener(r -> {
                        // On successful addition, show a success toast
                        Toast.makeText(this, "Result added successfully!", Toast.LENGTH_SHORT).show();
                        // Optionally clear inputs after successful upload
                        studentSpinner.setText("");
                        courseSpinner.setText("");
                        marks.setText("");
                        studentSpinner.clearFocus();
                        courseSpinner.clearFocus();
                        marks.clearFocus();
                    })
                    .addOnFailureListener(e ->
                            // On failure, show an error toast
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }

    /**
     * Loads student emails from the "Users" collection (where role is "student")
     * and populates the studentSpinner. It also maps email to UID.
     */
    private void loadStudents() {
        db.collection("Users").whereEqualTo("role", "student").get()
                .addOnSuccessListener(query -> {
                    List<String> emails = new ArrayList<>(); // List to store student emails
                    for (DocumentSnapshot doc : query) {
                        String email = doc.getString("email");
                        if (email != null) {
                            emails.add(email);         // Add email to list
                            studentMap.put(email, doc.getId()); // Map email to UID
                        }
                    }
                    // Create an ArrayAdapter for the student spinner
                    ArrayAdapter<String> studentAdapter = new ArrayAdapter<>(this,
                            android.R.layout.simple_dropdown_item_1line, emails);
                    studentSpinner.setAdapter(studentAdapter); // Set adapter to spinner
                    studentSpinner.setThreshold(0); // Show dropdown even on empty input for better discoverability
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load students: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * Loads course names from the "Courses" collection and populates the courseSpinner.
     * It also maps course name to course ID.
     */
    private void loadCourses() {
        db.collection("Courses").get()
                .addOnSuccessListener(query -> {
                    List<String> courseNames = new ArrayList<>(); // List to store course names
                    for (DocumentSnapshot doc : query) {
                        String name = doc.getString("name");
                        if (name != null) {
                            courseNames.add(name);         // Add course name to list
                            courseMap.put(name, doc.getId()); // Map course name to ID
                        }
                    }
                    // Create an ArrayAdapter for the course spinner
                    ArrayAdapter<String> courseAdapter = new ArrayAdapter<>(this,
                            android.R.layout.simple_dropdown_item_1line, courseNames);
                    courseSpinner.setAdapter(courseAdapter); // Set adapter to spinner
                    courseSpinner.setThreshold(0); // Show dropdown even on empty input
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load courses: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * Sets up the dropdown behavior for an AutoCompleteTextView, ensuring it shows suggestions
     * when focused or clicked.
     * @param autoCompleteTextView The AutoCompleteTextView to set up.
     */
    private void setupDropdownBehavior(AutoCompleteTextView autoCompleteTextView) {
        // Show dropdown when the AutoCompleteTextView gains focus
        autoCompleteTextView.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) autoCompleteTextView.showDropDown();
        });
        // Show dropdown when the AutoCompleteTextView is clicked
        autoCompleteTextView.setOnClickListener(v -> autoCompleteTextView.showDropDown());
    }
}