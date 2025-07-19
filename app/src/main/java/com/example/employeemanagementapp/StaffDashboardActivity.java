package com.example.employeemanagementapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.employeemanagementapp.utils.SharedPreferencesManager;
import com.example.employeemanagementapp.utils.PermissionHelper;
import com.example.employeemanagementapp.utils.Constants;
import com.example.employeemanagementapp.services.BookRequestNotificationService;

public class StaffDashboardActivity extends AppCompatActivity {

    private SharedPreferencesManager prefsManager;
    private TextView tvWelcomeMessage;
    private CardView cvMembers, cvBooks, cvRequests, cvSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_dashboard);

        prefsManager = new SharedPreferencesManager(this);
        
        // Check if user is logged in and has staff role
        if (!prefsManager.isLoggedIn()) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        
        // Check if user has appropriate role for staff dashboard
        String userRole = prefsManager.getStaffRole();
        if (Constants.ROLE_STUDENT.equals(userRole)) {
            // Student trying to access staff dashboard - redirect to student dashboard
            Toast.makeText(this, "Students should use the Student Dashboard", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(this, StudentDashboardActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        initializeViews();
        setupClickListeners();
        updateWelcomeMessage();
        
        // Request notification permission for Android 13+
        PermissionHelper.requestNotificationPermission(this);
        
        // Start notification service if notifications are enabled
        if (prefsManager.areNotificationsEnabled()) {
            startNotificationService();
        }
    }

    private void initializeViews() {
        tvWelcomeMessage = findViewById(R.id.tvWelcomeMessage);
        cvMembers = findViewById(R.id.cvMembers);
        cvBooks = findViewById(R.id.cvBooks);
        cvRequests = findViewById(R.id.cvRequests);
        cvSettings = findViewById(R.id.cvSettings);
    }

    private void setupClickListeners() {
        cvMembers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(StaffDashboardActivity.this, MemberManagementActivity.class);
                startActivity(intent);
            }
        });

        cvBooks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(StaffDashboardActivity.this, BookManagementActivity.class);
                startActivity(intent);
            }
        });

        cvRequests.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(StaffDashboardActivity.this, BookRequestActivity.class);
                startActivity(intent);
            }
        });

        cvSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(StaffDashboardActivity.this, SettingsActivity.class);
                startActivity(intent);
            }
        });
    }

    private void updateWelcomeMessage() {
        String staffName = prefsManager.getStaffName();
        if (!staffName.isEmpty()) {
            tvWelcomeMessage.setText("Welcome, " + staffName + "!");
        } else {
            tvWelcomeMessage.setText(getString(R.string.welcome_message));
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.staff_dashboard_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_logout) {
            logout();
            return true;
        } else if (id == R.id.action_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        prefsManager.clearAll();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Check if user is still logged in
        if (!prefsManager.isLoggedIn()) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == PermissionHelper.NOTIFICATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show();
                // Start notification service after permission is granted
                startNotificationService();
            } else {
                Toast.makeText(this, "Notification permission denied. You can enable it in Settings.", Toast.LENGTH_LONG).show();
            }
        }
    }
    
    private void startNotificationService() {
        Intent serviceIntent = new Intent(this, BookRequestNotificationService.class);
        startService(serviceIntent);
    }
} 