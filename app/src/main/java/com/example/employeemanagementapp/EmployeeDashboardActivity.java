package com.example.employeemanagementapp;

// EmployeeDashboardActivity.java - DEPRECATED
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * @deprecated This activity is deprecated. Use StaffDashboardActivity for library management.
 * Employee dashboard has been replaced with staff dashboard for library operations.
 */
@Deprecated
public class EmployeeDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_dashboard);

        Button btnViewProfile = findViewById(R.id.btnViewProfile);
        Button btnApplyLeave = findViewById(R.id.btnApplyLeave);
        Button btnLogout = findViewById(R.id.btnLogout);

        btnViewProfile.setOnClickListener(v ->
                Toast.makeText(this, "View Profile clicked", Toast.LENGTH_SHORT).show());

        btnApplyLeave.setOnClickListener(v ->
                Toast.makeText(this, "Apply Leave clicked", Toast.LENGTH_SHORT).show());

        btnLogout.setOnClickListener(v ->
                Toast.makeText(this, "Logout clicked", Toast.LENGTH_SHORT).show());
    }
}

