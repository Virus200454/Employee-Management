package com.example.employeemanagementapp;

// AdminDashboardActivity.java - DEPRECATED
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.employeemanagementapp.network.ApiService;
import com.example.employeemanagementapp.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.List;

/**
 * @deprecated This activity is deprecated. Use StaffDashboardActivity for library management.
 * Admin dashboard has been replaced with staff dashboard for library operations.
 */
@Deprecated
public class AdminDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        Button btnFetchEmployees = findViewById(R.id.btnFetchEmployees);

        btnFetchEmployees.setOnClickListener(v -> fetchEmployees());
    }

    private void fetchEmployees() {
        ApiService apiService = RetrofitClient.getApiService();

        apiService.getEmployees().enqueue(new Callback<List<Employee>>() {
            @Override
            public void onResponse(Call<List<Employee>> call, Response<List<Employee>> response) {
                if (response.isSuccessful()) {
                    List<Employee> employees = response.body();
                    Toast.makeText(AdminDashboardActivity.this, "Fetched " + employees.size() + " employees", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(AdminDashboardActivity.this, "Failed to fetch employees", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Employee>> call, Throwable t) {
                Toast.makeText(AdminDashboardActivity.this, "API call failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
