# Student Counter Application

## Overview
Student Counter is an Android application developed using Java, XML, and Firebase Cloud Firestore.

The application allows users to register students, automatically generate unique student IDs, and view saved student records.

## Features
- Add student name and section.
- Validate empty input fields.
- Generate sequential student IDs (Student-01, Student-02, etc.).
- Store student records in Firebase Cloud Firestore.
- Maintain the student counter after application restarts.
- View all registered students.

## Technologies Used
- Android Studio
- Java
- XML
- Firebase Cloud Firestore
- Git and GitHub

## Firebase Configuration
1. Create a Firebase project.
2. Register an Android application using package name `com.example.studentcounter`.
3. Download `google-services.json`.
4. Place the file inside the `app/` directory.
5. Sync Gradle and run the application.

**Note:** The Firebase configuration file is intentionally excluded from this repository.

## Firestore Structure

### students collection
Each student document contains:
- name
- section

Example document ID: `Student-01`

### counters collection
Document: `students`

Field:
- `lastStudentNumber`

## Developed For
Mobile Application Development (CS02310)  
University of Lahore  
Fall 2026
