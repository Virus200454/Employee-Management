package com.example.employeemanagementapp;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employeemanagementapp.adapters.StudentRequestAdapter;
import com.example.employeemanagementapp.data.BookDataManager;
import com.example.employeemanagementapp.utils.SharedPreferencesManager;

import java.util.ArrayList;
import java.util.List;

public class StudentRequestsActivity extends AppCompatActivity {
    
    private RecyclerView rvMyRequests;
    private StudentRequestAdapter requestAdapter;
    private DatabaseHelper databaseHelper;
    private BookDataManager bookDataManager;
    private LinearLayout emptyState;
    
    private List<BookRequest> myRequests;
    private SharedPreferencesManager prefsManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_requests);
        
        // Initialize database helper and data manager
        databaseHelper = new DatabaseHelper(this);
        bookDataManager = new BookDataManager(this);
        prefsManager = new SharedPreferencesManager(this);
        
        // Initialize views
        initViews();
        
        // Set up action bar
        setupActionBar();
        
        // Set up RecyclerView
        setupRecyclerView();
        
        // Load my requests
        loadMyRequests();
    }
    
    private void initViews() {
        rvMyRequests = findViewById(R.id.rvMyRequests);
        emptyState = findViewById(R.id.emptyState);
    }
    
    private void setupActionBar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Book Requests");
        }
    }
    
    private void setupRecyclerView() {
        requestAdapter = new StudentRequestAdapter();
        rvMyRequests.setLayoutManager(new LinearLayoutManager(this));
        rvMyRequests.setAdapter(requestAdapter);
    }
    
    private void loadMyRequests() {
        bookDataManager.getAllBookRequests(new BookDataManager.DataCallback<List<BookRequest>>() {
            @Override
            public void onSuccess(List<BookRequest> data) {
                // Filter requests for current student
                myRequests = filterMyRequests(data);
                populateRequestDetails();
                updateUI();
            }
            
            @Override
            public void onError(String error) {
                Toast.makeText(StudentRequestsActivity.this, "Error loading requests: " + error, Toast.LENGTH_SHORT).show();
                // Load fake data as fallback
                myRequests = getFakeMyRequests();
                populateRequestDetails();
                updateUI();
            }
            
            @Override
            public void onOfflineData(List<BookRequest> data) {
                // Filter requests for current student
                myRequests = filterMyRequests(data);
                populateRequestDetails();
                updateUI();
                Toast.makeText(StudentRequestsActivity.this, "Showing offline data", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private List<BookRequest> filterMyRequests(List<BookRequest> allRequests) {
        List<BookRequest> myRequests = new ArrayList<>();
        int currentStudentId = prefsManager.getStaffId();
        
        for (BookRequest request : allRequests) {
            if (request.getMemberId() == currentStudentId) {
                myRequests.add(request);
            }
        }
        
        return myRequests;
    }
    
    private void populateRequestDetails() {
        for (BookRequest request : myRequests) {
            // Get book details
            Book book = databaseHelper.getBookById(request.getBookId());
            if (book != null) {
                request.setBookTitle(book.getTitle());
            }
            
            // Set student name
            request.setMemberName(prefsManager.getStaffName());
        }
    }
    
    private void updateUI() {
        if (myRequests.isEmpty()) {
            rvMyRequests.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            rvMyRequests.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
            requestAdapter.updateRequests(myRequests);
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.student_requests_menu, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_refresh) {
            loadMyRequests();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    private List<BookRequest> getFakeMyRequests() {
        List<BookRequest> fakeRequests = new ArrayList<>();
        
        // Create fake requests for the current student
        int studentId = prefsManager.getStaffId();
        String studentName = prefsManager.getStaffName();
        
        // Pending request
        BookRequest pendingRequest = new BookRequest(studentId, 1);
        pendingRequest.setId(1);
        pendingRequest.setStatus("pending");
        pendingRequest.setRequestDate("2024-01-15 10:30:00");
        pendingRequest.setBookTitle("The Great Gatsby");
        pendingRequest.setMemberName(studentName);
        fakeRequests.add(pendingRequest);
        
        // Approved request
        BookRequest approvedRequest = new BookRequest(studentId, 2);
        approvedRequest.setId(2);
        approvedRequest.setStatus("approved");
        approvedRequest.setRequestDate("2024-01-14 09:15:00");
        approvedRequest.setResponseDate("2024-01-14 14:30:00");
        approvedRequest.setBookTitle("To Kill a Mockingbird");
        approvedRequest.setMemberName(studentName);
        fakeRequests.add(approvedRequest);
        
        // Denied request
        BookRequest deniedRequest = new BookRequest(studentId, 3);
        deniedRequest.setId(3);
        deniedRequest.setStatus("denied");
        deniedRequest.setRequestDate("2024-01-13 16:45:00");
        deniedRequest.setResponseDate("2024-01-14 11:20:00");
        deniedRequest.setBookTitle("1984");
        deniedRequest.setMemberName(studentName);
        fakeRequests.add(deniedRequest);
        
        return fakeRequests;
    }
} 