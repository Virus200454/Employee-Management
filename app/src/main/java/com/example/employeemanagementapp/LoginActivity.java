package com.example.employeemanagementapp;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.employeemanagementapp.network.ApiService;
import com.example.employeemanagementapp.network.RetrofitClient;
import com.example.employeemanagementapp.network.StaffLoginRequest;
import com.example.employeemanagementapp.utils.SharedPreferencesManager;
import com.example.employeemanagementapp.utils.PermissionHelper;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;
    EditText editUsername, editPassword;
    Button btnLogin;
    SharedPreferencesManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        prefsManager = new SharedPreferencesManager(this);
        
        // Check if already logged in
        if (prefsManager.isLoggedIn()) {
            Intent intent = new Intent(this, StaffDashboardActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        editUsername = findViewById(R.id.editUsername);
        editPassword = findViewById(R.id.editPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String username = editUsername.getText().toString();
                String password = editPassword.getText().toString();

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                } else {
                    login(username, password);
                }
            }
        });
    }

    private void login(String username, String password) {
        // First try local database authentication
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT role FROM users WHERE username = ? AND password = ?", new String[]{username, password});
        
        if (cursor.moveToFirst()) {
            String role = cursor.getString(0);
            cursor.close();
            
            if (role.equals("staff") || role.equals("admin")) {
                // Save staff session
                prefsManager.saveStaffSession(1, username); // Using 1 as default staff ID
                
                // Request notification permission before navigating
                PermissionHelper.requestNotificationPermission(this);
                
                Intent intent = new Intent(LoginActivity.this, StaffDashboardActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Access denied. Staff login required.", Toast.LENGTH_SHORT).show();
            }
        } else {
            cursor.close();
            // Try API authentication
            authenticateWithAPI(username, password);
        }
    }

    private void authenticateWithAPI(String username, String password) {
        ApiService apiService = RetrofitClient.getApiService();
        StaffLoginRequest loginRequest = new StaffLoginRequest(username, password);
        
        Call<Void> call = apiService.staffLogin(loginRequest);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    // Save staff session
                    prefsManager.saveStaffSession(1, username); // Using 1 as default staff ID
                    
                    // Request notification permission before navigating
                    PermissionHelper.requestNotificationPermission(LoginActivity.this);
                    
                    Toast.makeText(LoginActivity.this, "Login successful", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, StaffDashboardActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == PermissionHelper.NOTIFICATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                // Permission granted, continue with login flow
            } else {
                // Permission denied, but we can still continue
                Toast.makeText(this, "Notification permission denied. You can enable it later in Settings.", Toast.LENGTH_LONG).show();
            }
        }
    }
}
