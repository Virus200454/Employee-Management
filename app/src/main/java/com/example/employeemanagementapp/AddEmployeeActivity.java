package com.example.employeemanagementapp;

// AddEmployeeActivity.java - DEPRECATED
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
public class AddEmployeeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_employee);

        EditText editFirstName = findViewById(R.id.editFirstName);
        EditText editLastName = findViewById(R.id.editLastName);
        EditText editEmail = findViewById(R.id.editEmail);
        EditText editDepartment = findViewById(R.id.editDepartment);
        EditText editSalary = findViewById(R.id.editSalary);
        EditText editJoiningDate = findViewById(R.id.editJoiningDate);

        Button btnSubmit = findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(v -> {
            String firstname = editFirstName.getText().toString();
            String lastname = editLastName.getText().toString();
            String email = editEmail.getText().toString();
            String department = editDepartment.getText().toString();
            double salary = Double.parseDouble(editSalary.getText().toString());
            String joiningDate = editJoiningDate.getText().toString();

            Employee newEmployee = new Employee();
            newEmployee.setFirstname(firstname);
            newEmployee.setLastname(lastname);
            newEmployee.setEmail(email);
            newEmployee.setDepartment(department);
            newEmployee.setSalary(salary);
            newEmployee.setJoiningdate(joiningDate);

            ApiService apiService = RetrofitClient.getApiService();
            apiService.createEmployee(newEmployee).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(AddEmployeeActivity.this, "Employee added successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(AddEmployeeActivity.this, "Failed to add employee", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(AddEmployeeActivity.this, "API call failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}