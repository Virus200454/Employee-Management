package com.example.employeemanagementapp.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.employeemanagementapp.ApiMember;
import com.example.employeemanagementapp.DatabaseHelper;
import com.example.employeemanagementapp.R;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class AddMemberFragment extends Fragment {

    private EditText etUsername, etFirstname, etLastname, etEmail, etContact, etMembershipEndDate;
    private Button btnSave, btnCancel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_member, container, false);
        
        initializeViews(view);
        setupClickListeners();
        
        return view;
    }

    private void initializeViews(View view) {
        etUsername = view.findViewById(R.id.etUsername);
        etFirstname = view.findViewById(R.id.etFirstname);
        etLastname = view.findViewById(R.id.etLastname);
        etEmail = view.findViewById(R.id.etEmail);
        etContact = view.findViewById(R.id.etContact);
        etMembershipEndDate = view.findViewById(R.id.etMembershipEndDate);
        btnSave = view.findViewById(R.id.btnSave);
        btnCancel = view.findViewById(R.id.btnCancel);
        
        // Set default membership end date to 1 year from now
        LocalDate oneYearFromNow = LocalDate.now().plusYears(1);
        etMembershipEndDate.setText(oneYearFromNow.format(DateTimeFormatter.ISO_LOCAL_DATE));
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveMember();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getActivity().onBackPressed();
            }
        });
    }

    private void saveMember() {
        String username = etUsername.getText().toString().trim();
        String firstname = etFirstname.getText().toString().trim();
        String lastname = etLastname.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String contact = etContact.getText().toString().trim();
        String membershipEndDate = etMembershipEndDate.getText().toString().trim();

        if (username.isEmpty() || firstname.isEmpty() || lastname.isEmpty() || email.isEmpty() || contact.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiMember member = new ApiMember(username, firstname, lastname, email, contact, membershipEndDate);
        
        // Use local database instead of API
        DatabaseHelper databaseHelper = new DatabaseHelper(getContext());
        long result = databaseHelper.insertMember(member);
        
        if (result != -1) {
            Toast.makeText(getContext(), "Member added successfully", Toast.LENGTH_SHORT).show();
            getActivity().onBackPressed();
        } else {
            Toast.makeText(getContext(), "Failed to add member. Username might already exist.", Toast.LENGTH_SHORT).show();
        }
    }
} 