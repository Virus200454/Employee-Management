package com.example.employeemanagementapp;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.employeemanagementapp.utils.SharedPreferencesManager;

public class MemberProfileActivity extends AppCompatActivity {

    private EditText etFirstName, etLastName, etEmail, etPhone, etAddress;
    private Button btnSave, btnCancel;
    private SharedPreferencesManager prefsManager;
    private ApiMember currentMember;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_profile);

        prefsManager = new SharedPreferencesManager(this);

        // Enable back button in action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Profile");
        }

        initializeViews();
        loadMemberProfile();
        setupClickListeners();
    }

    private void initializeViews() {
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etAddress = findViewById(R.id.etAddress);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void loadMemberProfile() {
        // Load current member profile from local database
        String username = prefsManager.getStaffName(); // Using staff name as username
        
        DatabaseHelper databaseHelper = new DatabaseHelper(this);
        currentMember = databaseHelper.getMemberByUsername(username);
        
        if (currentMember != null) {
            populateFields();
        } else {
            // Create a default member object if not found
            createDefaultMember();
        }
    }

    private void createDefaultMember() {
        // Create a default member object for offline mode
        currentMember = new ApiMember();
        currentMember.setUsername(prefsManager.getStaffName());
        currentMember.setFirstname(prefsManager.getStaffName());
        currentMember.setLastname("");
        currentMember.setEmail("member@library.com");
        currentMember.setContact("");
        currentMember.setMembershipEndDate("2025-12-31");
        populateFields();
    }

    private void populateFields() {
        if (currentMember != null) {
            etFirstName.setText(currentMember.getFirstname());
            etLastName.setText(currentMember.getLastname());
            etEmail.setText(currentMember.getEmail());
            etPhone.setText(currentMember.getContact());
            etAddress.setText(""); // Address not available in ApiMember
        }
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(v -> updateProfile());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void updateProfile() {
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        if (firstName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Update member object
        currentMember.setFirstname(firstName);
        currentMember.setLastname(lastName);
        currentMember.setEmail(email);
        currentMember.setContact(phone);

        // Update via local database
        DatabaseHelper databaseHelper = new DatabaseHelper(this);
        boolean result = databaseHelper.updateMember(currentMember);
        
        if (result) {
            Toast.makeText(MemberProfileActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
            // Update local preferences
            String fullName = firstName + (lastName.isEmpty() ? "" : " " + lastName);
            prefsManager.setStaffName(fullName);
            finish();
        } else {
            Toast.makeText(MemberProfileActivity.this, "Failed to update profile", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.member_profile_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 