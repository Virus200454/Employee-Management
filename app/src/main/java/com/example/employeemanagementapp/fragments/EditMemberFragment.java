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
import com.example.employeemanagementapp.utils.Constants;



public class EditMemberFragment extends Fragment {

    private EditText etFirstname, etLastname, etEmail, etContact, etMembershipEndDate;
    private Button btnSave, btnCancel;
    private String username;
    private ApiMember member;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_edit_member, container, false);
        
        // Get username from arguments
        if (getArguments() != null) {
            username = getArguments().getString(Constants.EXTRA_USERNAME);
        }
        
        if (username == null || username.isEmpty()) {
            Toast.makeText(getContext(), "Username not found", Toast.LENGTH_SHORT).show();
            getActivity().onBackPressed();
            return view;
        }
        
        initializeViews(view);
        loadMemberData();
        setupClickListeners();
        
        return view;
    }

    private void initializeViews(View view) {
        etFirstname = view.findViewById(R.id.etFirstname);
        etLastname = view.findViewById(R.id.etLastname);
        etEmail = view.findViewById(R.id.etEmail);
        etContact = view.findViewById(R.id.etContact);
        etMembershipEndDate = view.findViewById(R.id.etMembershipEndDate);
        btnSave = view.findViewById(R.id.btnSave);
        btnCancel = view.findViewById(R.id.btnCancel);
    }

    private void loadMemberData() {
        // Use local database instead of API
        DatabaseHelper databaseHelper = new DatabaseHelper(getContext());
        member = databaseHelper.getMemberByUsername(username);
        
        if (member != null) {
            populateFields();
        } else {
            Toast.makeText(getContext(), "Member not found", Toast.LENGTH_SHORT).show();
            getActivity().onBackPressed();
        }
    }

    private void populateFields() {
        if (member != null) {
            etFirstname.setText(member.getFirstname());
            etLastname.setText(member.getLastname());
            etEmail.setText(member.getEmail());
            etContact.setText(member.getContact());
            etMembershipEndDate.setText(member.getMembershipEndDate());
        }
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateMember();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getActivity().onBackPressed();
            }
        });
    }

    private void updateMember() {
        String firstname = etFirstname.getText().toString().trim();
        String lastname = etLastname.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String contact = etContact.getText().toString().trim();
        String membershipEndDate = etMembershipEndDate.getText().toString().trim();

        if (firstname.isEmpty() || lastname.isEmpty() || email.isEmpty() || contact.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create updated member object
        ApiMember updatedMember = new ApiMember(username, firstname, lastname, email, contact, membershipEndDate);
        
        // Use local database instead of API
        DatabaseHelper databaseHelper = new DatabaseHelper(getContext());
        boolean result = databaseHelper.updateMember(updatedMember);
        
        if (result) {
            Toast.makeText(getContext(), "Member updated successfully", Toast.LENGTH_SHORT).show();
            getActivity().onBackPressed();
        } else {
            Toast.makeText(getContext(), "Failed to update member", Toast.LENGTH_SHORT).show();
        }
    }
} 