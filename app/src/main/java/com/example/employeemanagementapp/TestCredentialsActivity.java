package com.example.employeemanagementapp;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

// Import the R class
import com.example.employeemanagementapp.R;

public class TestCredentialsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_credentials);

        // Enable back button in action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Test Credentials");
        }

        displayTestCredentials();
    }

    private void displayTestCredentials() {
        TextView tvCredentials = findViewById(R.id.tvCredentials);
        
        StringBuilder credentials = new StringBuilder();
        credentials.append("LIBRARY MANAGEMENT SYSTEM\n");
        credentials.append("Test Login Credentials\n\n");
        
        credentials.append("Available Test Accounts:\n\n");
        
        credentials.append("ADMIN\n");
        credentials.append("Username: admin\n");
        credentials.append("Password: admin123\n\n");
        
        credentials.append("LIBRARIAN\n");
        credentials.append("Username: librarian\n");
        credentials.append("Password: lib123\n\n");
        
        credentials.append("ASSISTANT\n");
        credentials.append("Username: assistant\n");
        credentials.append("Password: assist123\n\n");
        
        credentials.append("MANAGER\n");
        credentials.append("Username: manager\n");
        credentials.append("Password: manager123\n\n");
        
        credentials.append("STUDENT ASSISTANT\n");
        credentials.append("Username: student_assistant\n");
        credentials.append("Password: student123\n\n");
        
        credentials.append("STUDENT 1\n");
        credentials.append("Username: student1\n");
        credentials.append("Password: student123\n\n");
        
        credentials.append("STUDENT 2\n");
        credentials.append("Username: student2\n");
        credentials.append("Password: student123\n\n");
        
        credentials.append("STUDENT 3\n");
        credentials.append("Username: student3\n");
        credentials.append("Password: student123\n\n");
        
        credentials.append("IMPORTANT NOTES:\n");
        credentials.append("• Staff accounts access management features\n");
        credentials.append("• Student accounts can request books\n");
        credentials.append("• Test users are automatically created\n");
        credentials.append("• Use any account to login and test\n\n");
        
        credentials.append("QUICK START:\n");
        credentials.append("1. Launch the app\n");
        credentials.append("2. Enter any username/password above\n");
        credentials.append("3. Tap Login\n");
        credentials.append("4. Start using the Library Management System!");
        
        tvCredentials.setText(credentials.toString());
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 