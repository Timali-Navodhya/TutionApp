package com.example.tuitionapp.admin;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tuitionapp.R;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AssignCourseActivity extends AppCompatActivity {

    // Declare UI elements for course assignment
    EditText courseName;
    Spinner teacherSpinner, studentSpinner; // Spinners to select teacher and student
    Button assignBtn; // Button to assign the course

    // Firebase Firestore instance
    FirebaseFirestore db;

    // Maps to store email to UID mapping for teachers and students
    Map<String, String> teacherMap = new HashMap<>();
    Map<String, String> studentMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assign_course); // Link to the activity's XML layout

        // Initialize UI elements by finding them in the layout
        courseName = findViewById(R.id.courseName);
        teacherSpinner = findViewById(R.id.teacherSpinner);
        studentSpinner = findViewById(R.id.studentSpinner);
        assignBtn = findViewById(R.id.assignBtn);

        // Get an instance of the Firebase Firestore database
        db = FirebaseFirestore.getInstance();

        // Load teachers and students into their respective spinners
        loadUsers("teacher", teacherSpinner, teacherMap);
        loadUsers("student", studentSpinner, studentMap);

        // Set an OnClickListener for the assign course button
        assignBtn.setOnClickListener(v -> {
            String course = courseName.getText().toString().trim(); // Get course name from EditText

            // Validate if course name is empty
            if (course.isEmpty()) {
                Toast.makeText(this, "Please enter a course name", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate if both teacher and student are selected from spinners
            if (teacherSpinner.getSelectedItem() == null || studentSpinner.getSelectedItem() == null) {
                Toast.makeText(this, "Please select both teacher and student", Toast.LENGTH_SHORT).show();
                return;
            }

            // Get selected teacher and student emails
            String teacherEmail = teacherSpinner.getSelectedItem().toString();
            String studentEmail = studentSpinner.getSelectedItem().toString();

            // Get UIDs using the stored maps
            String teacherUid = teacherMap.get(teacherEmail);
            String studentUid = studentMap.get(studentEmail);

            // Validate if UIDs were successfully retrieved (meaning data loaded)
            if (teacherUid == null || studentUid == null) {
                Toast.makeText(this, "Please wait for user data to load", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create a HashMap to store course data
            Map<String, Object> courseData = new HashMap<>();
            courseData.put("name", course); // Course name
            courseData.put("teacherId", teacherUid); // Teacher's UID
            courseData.put("studentIds", Arrays.asList(studentUid)); // Student's UID (as a list, allows for multiple students later)

            // Add the new course data to the "Courses" collection in Firestore
            db.collection("Courses").add(courseData)
                    .addOnSuccessListener(doc -> {
                        // If successful, show a success message
                        Toast.makeText(this, "Course Assigned!", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        // If failed, show an error message
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }

    /**
     * Helper method to load users (teachers or students) from Firestore into a Spinner.
     * @param role The role of users to load (e.g., "teacher" or "student").
     * @param spinner The Spinner UI element to populate.
     * @param uidMap The Map to store email-to-UID mappings.
     */
    private void loadUsers(String role, Spinner spinner, Map<String, String> uidMap) {
        // Query Firestore for users with the specified role
        db.collection("Users").whereEqualTo("role", role).get()
                .addOnSuccessListener(query -> {
                    List<String> emails = new ArrayList<>(); // List to store user emails
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        String email = doc.getString("email"); // Get user's email
                        if (email != null) {
                            emails.add(email); // Add email to the list
                            uidMap.put(email, doc.getId()); // Store email and UID mapping
                        }
                    }

                    // Create an ArrayAdapter to display emails in the Spinner
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            this,
                            R.layout.spinner_item_dark,     // Custom layout for the selected item (for dark mode)
                            emails
                    );
                    adapter.setDropDownViewResource(R.layout.spinner_dropdown_dark); // Custom layout for dropdown items (for dark mode)
                    spinner.setAdapter(adapter); // Set the adapter to the spinner
                })
                .addOnFailureListener(e -> {
                    // If failed to load users, show an error message
                    Toast.makeText(this, "Failed to load " + role + "s: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}