package com.example.employeemanagementapp;

// DeleteEmployeeActivity.java - DEPRECATED
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.employeemanagementapp.network.ApiService;
import com.example.employeemanagementapp.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * @deprecated This activity is deprecated. Use MemberManagementActivity for library member management.
 * Employee management has been replaced with library member management.
 */
@Deprecated
public class DeleteEmployeeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_employee);

        EditText editEmployeeId = findViewById(R.id.editEmployeeId);
        Button btnDelete = findViewById(R.id.btnDelete);

        btnDelete.setOnClickListener(v -> {
            int employeeId = Integer.parseInt(editEmployeeId.getText().toString());

            ApiService apiService = RetrofitClient.getApiService();
            apiService.deleteEmployee(employeeId).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(DeleteEmployeeActivity.this, "Employee deleted successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(DeleteEmployeeActivity.this, "Failed to delete employee", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(DeleteEmployeeActivity.this, "API call failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}