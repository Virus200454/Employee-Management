package com.example.employeemanagementapp;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Switch;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.employeemanagementapp.utils.SharedPreferencesManager;

public class SettingsActivity extends AppCompatActivity {

    private SharedPreferencesManager prefsManager;
    private Switch switchNotifications, switchNewRequests, switchRequestResponses;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefsManager = new SharedPreferencesManager(this);

        // Enable back button in action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Settings");
        }

        initializeViews();
        loadSettings();
        setupClickListeners();
    }

    private void initializeViews() {
        switchNotifications = findViewById(R.id.switchNotifications);
        switchNewRequests = findViewById(R.id.switchNewRequests);
        switchRequestResponses = findViewById(R.id.switchRequestResponses);
    }

    private void loadSettings() {
        switchNotifications.setChecked(prefsManager.areNotificationsEnabled());
        switchNewRequests.setChecked(prefsManager.areNewRequestNotificationsEnabled());
        switchRequestResponses.setChecked(prefsManager.areRequestResponseNotificationsEnabled());
    }

    private void setupClickListeners() {
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsManager.setNotificationsEnabled(isChecked);
            // Enable/disable other switches based on main notification setting
            switchNewRequests.setEnabled(isChecked);
            switchRequestResponses.setEnabled(isChecked);
        });

        switchNewRequests.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsManager.setNewRequestNotifications(isChecked);
        });

        switchRequestResponses.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsManager.setRequestResponseNotifications(isChecked);
        });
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