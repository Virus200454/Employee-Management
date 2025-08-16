package com.example.employeemanagementapp;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.List;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.employeemanagementapp.ApiMember;
import com.example.employeemanagementapp.network.ApiService;
import com.example.employeemanagementapp.network.RetrofitClient;
import com.example.employeemanagementapp.network.StaffLoginRequest;
import com.example.employeemanagementapp.utils.SharedPreferencesManager;
import com.example.employeemanagementapp.utils.PermissionHelper;
import com.example.employeemanagementapp.utils.Constants;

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
        
        // Ensure test users exist and roles are correct
        if (!dbHelper.hasTestUsers()) {
            dbHelper.addTestUsersManually();
        } else {
            // Check if roles need to be updated (for existing databases)
            dbHelper.updateUserRoles();
        }
        
        // Check if already logged in - route based on saved role
        if (prefsManager.isLoggedIn()) {
            String savedRole = prefsManager.getStaffRole();
            Intent intent;
            
            if (Constants.ROLE_STUDENT.equals(savedRole)) {
                intent = new Intent(this, StudentDashboardActivity.class);
            } else {
                intent = new Intent(this, StaffDashboardActivity.class);
            }
            
            startActivity(intent);
            finish();
            return;
        }

        editUsername = findViewById(R.id.editUsername);
        editPassword = findViewById(R.id.editPassword);
        btnLogin = findViewById(R.id.btnLogin);
        Button btnAddTestUsers = findViewById(R.id.btnAddTestUsers);
        Button btnViewCredentials = findViewById(R.id.btnViewCredentials);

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

        btnAddTestUsers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dbHelper.addTestUsersManually();
                Toast.makeText(LoginActivity.this, "Test users added successfully!", Toast.LENGTH_LONG).show();
            }
        });



        btnViewCredentials.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(LoginActivity.this, TestCredentialsActivity.class);
                startActivity(intent);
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
            
            Toast.makeText(this, "Login successful! Role: " + role, Toast.LENGTH_SHORT).show();
            
            // Route based on role
            Intent intent;
            switch (role) {
                case Constants.ROLE_ADMIN:
                case Constants.ROLE_LIBRARIAN:
                case Constants.ROLE_ASSISTANT:
                case Constants.ROLE_MANAGER:
                case Constants.ROLE_STUDENT_ASSISTANT:
                    // Staff roles - go to staff dashboard
                    prefsManager.saveStaffSession(1, username, role);
                    PermissionHelper.requestNotificationPermission(this);
                    intent = new Intent(LoginActivity.this, StaffDashboardActivity.class);
                    break;
                    
                case Constants.ROLE_STUDENT:
                    // Student role - go to student dashboard
                    prefsManager.saveStaffSession(1, username, role);
                    intent = new Intent(LoginActivity.this, StudentDashboardActivity.class);
                    break;
                    
                default:
                    Toast.makeText(this, "Access denied. Invalid role: " + role, Toast.LENGTH_SHORT).show();
                    return;
            }
            
            startActivity(intent);
            finish();
        } else {
            cursor.close();
            
            // Check if user exists but password is wrong
            Cursor userCheck = db.rawQuery("SELECT username FROM users WHERE username = ?", new String[]{username});
            if (userCheck.moveToFirst()) {
                Toast.makeText(this, "Invalid password for user: " + username, Toast.LENGTH_SHORT).show();
                userCheck.close();
            } else {
                userCheck.close();
                // Try COMP2000 Library API authentication
                authenticateWithCOMP2000API(username, password);
            }
        }
    }

    private void authenticateWithCOMP2000API(String username, String password) {
        // Check if password matches the universal password for COMP2000 members
        if (!"123456".equals(password)) {
            Toast.makeText(this, "Invalid password. Use '123456' for member login.", Toast.LENGTH_SHORT).show();
            return;
        }
        
        ApiService apiService = RetrofitClient.getApiService();
        Call<List<ApiMember>> call = apiService.getMembers();
        
        call.enqueue(new Callback<List<ApiMember>>() {
            @Override
            public void onResponse(Call<List<ApiMember>> call, Response<List<ApiMember>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ApiMember> members = response.body();
                    
                    // Check if username exists in the members list
                    ApiMember foundMember = null;
                    for (ApiMember member : members) {
                        if (username.equals(member.getUsername())) {
                            foundMember = member;
                            break;
                        }
                    }
                    
                    if (foundMember != null) {
                        // Member found - create user account and login
                        createMemberUser(foundMember);
                        
                        // Save session as staff member (they can access member management)
                        prefsManager.saveStaffSession(1, username, Constants.ROLE_ASSISTANT);
                        
                        // Request notification permission before navigating
                        PermissionHelper.requestNotificationPermission(LoginActivity.this);
                        
                        Toast.makeText(LoginActivity.this, "Welcome, " + foundMember.getFullName() + "!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(LoginActivity.this, StaffDashboardActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Member not found: " + username, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "Failed to load members from API", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ApiMember>> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void createMemberUser(ApiMember member) {
        // Create a user account in local database for the member
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        // Check if user already exists
        Cursor cursor = db.rawQuery("SELECT username FROM users WHERE username = ?", new String[]{member.getUsername()});
        
        if (!cursor.moveToFirst()) {
            // User doesn't exist, create new user using the helper method
            dbHelper.insertUser(
                    member.getUsername(),
                    "123456",
                    Constants.ROLE_ASSISTANT, // Give them staff access
                    member.getFullName(),
                    member.getEmail()
            );
        }
        
        cursor.close();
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
