
package com.example.studentcounter;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    EditText etStudentName, etSection;
    Button btnSaveStudent, btnViewStudents;

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        etStudentName = findViewById(R.id.etStudentName);
        etSection = findViewById(R.id.etSection);

        btnSaveStudent = findViewById(R.id.btnSaveStudent);
        btnViewStudents = findViewById(R.id.btnViewStudents);

        // Initialize Firebase Firestore
        db = FirebaseFirestore.getInstance();

        // Save Student button
        btnSaveStudent.setOnClickListener(v -> saveStudent());

        // View Students button
        btnViewStudents.setOnClickListener(v -> viewStudents());
    }

    // Save student data in Firestore
    private void saveStudent() {

        String name = etStudentName.getText().toString().trim();
        String section = etSection.getText().toString().trim();

        boolean hasError = false;

        // Validate student name
        if (name.isEmpty()) {
            etStudentName.setError("Student name is required");
            hasError = true;
        }

        // Validate section
        if (section.isEmpty()) {
            etSection.setError("Section is required");
            hasError = true;
        }

        if (hasError) {
            return;
        }

        btnSaveStudent.setEnabled(false);

        // Firestore counter document
        DocumentReference counterRef =
                db.collection("counters").document("students");

        // Transaction ensures counter and student save together
        db.runTransaction(transaction -> {

            var counterSnapshot = transaction.get(counterRef);

            Long storedCount =
                    counterSnapshot.getLong("lastStudentNumber");

            long currentCount =
                    storedCount == null ? 0 : storedCount;

            long nextNumber = currentCount + 1;

            // Generate Student ID
            String studentId = String.format(
                    Locale.US,
                    "Student-%02d",
                    nextNumber
            );

            // Student data
            Map<String, Object> student = new HashMap<>();
            student.put("name", name);
            student.put("section", section);

            // Counter data
            Map<String, Object> counter = new HashMap<>();
            counter.put("lastStudentNumber", nextNumber);

            // References
            DocumentReference studentRef =
                    db.collection("students").document(studentId);

            // Save both documents
            transaction.set(studentRef, student);
            transaction.set(counterRef, counter);

            return studentId;

        }).addOnSuccessListener(studentId -> {

            btnSaveStudent.setEnabled(true);

            etStudentName.setText("");
            etSection.setText("");

            Toast.makeText(
                    MainActivity.this,
                    studentId + " saved successfully!",
                    Toast.LENGTH_LONG
            ).show();

        }).addOnFailureListener(e -> {

            btnSaveStudent.setEnabled(true);

            Toast.makeText(
                    MainActivity.this,
                    "Save failed: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();

        });
    }

    // Retrieve and display all students
    private void viewStudents() {

        db.collection("students")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    if (querySnapshot.isEmpty()) {

                        Toast.makeText(
                                MainActivity.this,
                                "No students found!",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    StringBuilder studentList = new StringBuilder();

                    for (var document : querySnapshot) {

                        String id = document.getId();
                        String name = document.getString("name");
                        String section = document.getString("section");

                        studentList.append("Student ID: ")
                                .append(id)
                                .append("\nName: ")
                                .append(name)
                                .append("\nSection: ")
                                .append(section)
                                .append("\n\n--------------------\n\n");
                    }

                    // Display student records
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("All Registered Students")
                            .setMessage(studentList.toString())
                            .setPositiveButton("Close", null)
                            .show();

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            MainActivity.this,
                            "Failed to load students: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                });
    }
}

