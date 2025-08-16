package com.example.employeemanagementapp;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employeemanagementapp.adapters.BookRequestAdapter;
import com.example.employeemanagementapp.data.BookDataManager;
import com.example.employeemanagementapp.utils.NotificationHelper;
import com.example.employeemanagementapp.utils.SharedPreferencesManager;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class BookRequestActivity extends AppCompatActivity implements BookRequestAdapter.OnBookRequestActionListener {
    
    private RecyclerView rvBookRequests;
    private BookRequestAdapter requestAdapter;
    private DatabaseHelper databaseHelper;
    private BookDataManager bookDataManager;
    private EditText etSearchRequests;
    private TabLayout tabLayout;
    private LinearLayout emptyState;
    
    private List<BookRequest> allRequests;
    private List<BookRequest> filteredRequests;
    private String currentFilter = "all";
    
    // Notification and preferences
    private NotificationHelper notificationHelper;
    private SharedPreferencesManager prefsManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_request);
        
        // Initialize database helper and data manager
        databaseHelper = new DatabaseHelper(this);
        bookDataManager = new BookDataManager(this);
        
        // Initialize notification helper and preferences
        notificationHelper = new NotificationHelper(this);
        prefsManager = new SharedPreferencesManager(this);
        
        // Initialize views
        initViews();
        
        // Set up action bar
        setupActionBar();
        
        // Set up RecyclerView
        setupRecyclerView();
        
        // Set up search functionality
        setupSearch();
        
        // Set up tab layout
        setupTabLayout();
        
        // Load requests
        loadRequests();
    }
    
    private void initViews() {
        rvBookRequests = findViewById(R.id.rvBookRequests);
        etSearchRequests = findViewById(R.id.etSearchRequests);
        tabLayout = findViewById(R.id.tabLayout);
        emptyState = findViewById(R.id.emptyState);
    }
    
    private void setupActionBar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Book Requests");
        }
    }
    
    private void setupRecyclerView() {
        requestAdapter = new BookRequestAdapter(this);
        rvBookRequests.setLayoutManager(new LinearLayoutManager(this));
        rvBookRequests.setAdapter(requestAdapter);
    }
    
    private void setupSearch() {
        etSearchRequests.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterRequests(s.toString());
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    
    private void setupTabLayout() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0: // All Requests
                        currentFilter = "all";
                        break;
                    case 1: // Pending
                        currentFilter = "pending";
                        break;
                    case 2: // Approved
                        currentFilter = "approved";
                        break;
                    case 3: // Denied
                        currentFilter = "denied";
                        break;
                }
                applyFilters();
            }
            
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }
    
    private void loadRequests() {
        bookDataManager.getAllBookRequests(new BookDataManager.DataCallback<List<BookRequest>>() {
            @Override
            public void onSuccess(List<BookRequest> data) {
                allRequests = data;
                populateRequestDetails();
                filteredRequests = new ArrayList<>(allRequests);
                applyFilters();
            }
            
            @Override
            public void onError(String error) {
                Toast.makeText(BookRequestActivity.this, "Error loading requests: " + error, Toast.LENGTH_SHORT).show();
                // Load fake data as fallback
                allRequests = getFakeBookRequests();
                populateRequestDetails();
                filteredRequests = new ArrayList<>(allRequests);
                applyFilters();
            }
            
            @Override
            public void onOfflineData(List<BookRequest> data) {
                allRequests = data;
                populateRequestDetails();
                filteredRequests = new ArrayList<>(allRequests);
                applyFilters();
                Toast.makeText(BookRequestActivity.this, "Showing offline data", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void populateRequestDetails() {
        for (BookRequest request : allRequests) {
            // Get book details
            Book book = databaseHelper.getBookById(request.getBookId());
            if (book != null) {
                request.setBookTitle(book.getTitle());
            }
            
            // Get member details (you might need to implement this in DatabaseHelper)
            // For now, we'll use a placeholder
            request.setMemberName("Member " + request.getMemberId());
        }
    }
    
    private void applyFilters() {
        filteredRequests.clear();
        
        for (BookRequest request : allRequests) {
            boolean matchesStatusFilter = "all".equals(currentFilter) || 
                                        currentFilter.equals(request.getStatus());
            
            if (matchesStatusFilter) {
                filteredRequests.add(request);
            }
        }
        
        updateUI();
    }
    
    private void filterRequests(String query) {
        List<BookRequest> searchResults = new ArrayList<>();
        
        for (BookRequest request : filteredRequests) {
            if (query.isEmpty() || 
                (request.getBookTitle() != null && request.getBookTitle().toLowerCase().contains(query.toLowerCase())) ||
                (request.getMemberName() != null && request.getMemberName().toLowerCase().contains(query.toLowerCase()))) {
                searchResults.add(request);
            }
        }
        
        requestAdapter.filterRequests(searchResults);
        updateUIForSearch(searchResults.isEmpty());
    }
    
    private void updateUI() {
        if (filteredRequests.isEmpty()) {
            rvBookRequests.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            rvBookRequests.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
            requestAdapter.updateRequests(filteredRequests);
        }
    }
    
    private void updateUIForSearch(boolean isEmpty) {
        if (isEmpty && !etSearchRequests.getText().toString().isEmpty()) {
            rvBookRequests.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            rvBookRequests.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
        }
    }
    
    @Override
    public void onApproveRequest(BookRequest request) {
        new AlertDialog.Builder(this)
                .setTitle("Approve Request")
                .setMessage("Are you sure you want to approve this book request?")
                .setPositiveButton("Approve", (dialog, which) -> {
                    bookDataManager.updateBookRequestStatus(request.getId(), "approved", prefsManager.getStaffId(), new BookDataManager.DataCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean success) {
                            Toast.makeText(BookRequestActivity.this, "Request approved successfully", Toast.LENGTH_SHORT).show();
                            
                            // Send notification if enabled
                            if (prefsManager.areRequestResponseNotificationsEnabled()) {
                                String memberName = request.getMemberName() != null ? request.getMemberName() : "Member " + request.getMemberId();
                                String bookTitle = request.getBookTitle() != null ? request.getBookTitle() : "Book " + request.getBookId();
                                notificationHelper.showRequestActionNotification("approved", memberName, bookTitle);
                                
                                // Also send notification to the member (in a real app, this would be sent via server)
                                notificationHelper.showMemberRequestResponseNotification(bookTitle, "approved");
                            }
                            
                            loadRequests(); // Reload the list
                        }
                        
                        @Override
                        public void onError(String error) {
                            Toast.makeText(BookRequestActivity.this, "Error approving request: " + error, Toast.LENGTH_SHORT).show();
                        }
                        
                        @Override
                        public void onOfflineData(Boolean success) {
                            Toast.makeText(BookRequestActivity.this, "Request approved (offline mode)", Toast.LENGTH_SHORT).show();
                            
                            // Send notification even in offline mode if enabled
                            if (prefsManager.areRequestResponseNotificationsEnabled()) {
                                String memberName = request.getMemberName() != null ? request.getMemberName() : "Member " + request.getMemberId();
                                String bookTitle = request.getBookTitle() != null ? request.getBookTitle() : "Book " + request.getBookId();
                                notificationHelper.showRequestActionNotification("approved", memberName, bookTitle);
                                
                                // Also send notification to the member (in a real app, this would be sent via server)
                                notificationHelper.showMemberRequestResponseNotification(bookTitle, "approved");
                            }
                            
                            loadRequests(); // Reload the list
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    @Override
    public void onDenyRequest(BookRequest request) {
        new AlertDialog.Builder(this)
                .setTitle("Deny Request")
                .setMessage("Are you sure you want to deny this book request?")
                .setPositiveButton("Deny", (dialog, which) -> {
                    bookDataManager.updateBookRequestStatus(request.getId(), "denied", prefsManager.getStaffId(), new BookDataManager.DataCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean success) {
                            Toast.makeText(BookRequestActivity.this, "Request denied successfully", Toast.LENGTH_SHORT).show();
                            
                            // Send notification if enabled
                            if (prefsManager.areRequestResponseNotificationsEnabled()) {
                                String memberName = request.getMemberName() != null ? request.getMemberName() : "Member " + request.getMemberId();
                                String bookTitle = request.getBookTitle() != null ? request.getBookTitle() : "Book " + request.getBookId();
                                notificationHelper.showRequestActionNotification("denied", memberName, bookTitle);
                                
                                // Also send notification to the member (in a real app, this would be sent via server)
                                notificationHelper.showMemberRequestResponseNotification(bookTitle, "denied");
                            }
                            
                            loadRequests(); // Reload the list
                        }
                        
                        @Override
                        public void onError(String error) {
                            Toast.makeText(BookRequestActivity.this, "Error denying request: " + error, Toast.LENGTH_SHORT).show();
                        }
                        
                        @Override
                        public void onOfflineData(Boolean success) {
                            Toast.makeText(BookRequestActivity.this, "Request denied (offline mode)", Toast.LENGTH_SHORT).show();
                            
                            // Send notification even in offline mode if enabled
                            if (prefsManager.areRequestResponseNotificationsEnabled()) {
                                String memberName = request.getMemberName() != null ? request.getMemberName() : "Member " + request.getMemberId();
                                String bookTitle = request.getBookTitle() != null ? request.getBookTitle() : "Book " + request.getBookId();
                                notificationHelper.showRequestActionNotification("denied", memberName, bookTitle);
                                
                                // Also send notification to the member (in a real app, this would be sent via server)
                                notificationHelper.showMemberRequestResponseNotification(bookTitle, "denied");
                            }
                            
                            loadRequests(); // Reload the list
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.book_request_menu, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (item.getItemId() == R.id.action_add_sample_requests) {
            addSampleRequests();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    private void addSampleRequests() {
        // Add some sample book requests
        List<BookRequest> sampleRequests = new ArrayList<>();
        
        // First, make sure we have some books
        List<Book> books = databaseHelper.getAllBooks();
        if (books.isEmpty()) {
            Toast.makeText(this, "Please add some books first", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Create sample requests
        for (int i = 0; i < Math.min(5, books.size()); i++) {
            BookRequest request = new BookRequest(i + 1, books.get(i).getId());
            request.setStatus("pending");
            databaseHelper.insertBookRequest(request);
        }
        
        Toast.makeText(this, "Sample requests added successfully!", Toast.LENGTH_SHORT).show();
        loadRequests();
    }
    
    private List<BookRequest> getFakeBookRequests() {
        List<BookRequest> fakeRequests = new ArrayList<>();
        
        // Create fake requests for the fake books
        List<Book> fakeBooks = getFakeBooks();
        
        for (int i = 0; i < Math.min(5, fakeBooks.size()); i++) {
            BookRequest request = new BookRequest(i + 1, i + 1);
            request.setId(i + 1);
            request.setMemberId(i + 1);
            request.setBookId(i + 1);
            request.setStatus("pending");
            request.setRequestDate("2024-01-15 10:30:00");
            request.setBookTitle(fakeBooks.get(i).getTitle());
            request.setMemberName("Member " + (i + 1));
            fakeRequests.add(request);
        }
        
        // Add some approved and denied requests
        if (fakeBooks.size() > 5) {
            BookRequest approvedRequest = new BookRequest(6, 6);
            approvedRequest.setId(6);
            approvedRequest.setMemberId(6);
            approvedRequest.setBookId(6);
            approvedRequest.setStatus("approved");
            approvedRequest.setRequestDate("2024-01-14 09:15:00");
            approvedRequest.setResponseDate("2024-01-14 14:30:00");
            approvedRequest.setBookTitle(fakeBooks.get(5).getTitle());
            approvedRequest.setMemberName("Member 6");
            fakeRequests.add(approvedRequest);
            
            BookRequest deniedRequest = new BookRequest(7, 7);
            deniedRequest.setId(7);
            deniedRequest.setMemberId(7);
            deniedRequest.setBookId(7);
            deniedRequest.setStatus("denied");
            deniedRequest.setRequestDate("2024-01-13 16:45:00");
            deniedRequest.setResponseDate("2024-01-14 11:20:00");
            deniedRequest.setBookTitle(fakeBooks.get(6).getTitle());
            deniedRequest.setMemberName("Member 7");
            fakeRequests.add(deniedRequest);
        }
        
        return fakeRequests;
    }
    
    private List<Book> getFakeBooks() {
        List<Book> fakeBooks = new ArrayList<>();
        
        fakeBooks.add(new Book("The Great Gatsby", "F. Scott Fitzgerald", "978-0743273565", "Fiction", 1925, 3));
        fakeBooks.add(new Book("To Kill a Mockingbird", "Harper Lee", "978-0446310789", "Fiction", 1960, 2));
        fakeBooks.add(new Book("1984", "George Orwell", "978-0451524935", "Fiction", 1949, 4));
        fakeBooks.add(new Book("Pride and Prejudice", "Jane Austen", "978-0141439518", "Romance", 1813, 2));
        fakeBooks.add(new Book("The Hobbit", "J.R.R. Tolkien", "978-0547928241", "Fantasy", 1937, 3));
        fakeBooks.add(new Book("The Catcher in the Rye", "J.D. Salinger", "978-0316769488", "Fiction", 1951, 2));
        fakeBooks.add(new Book("Lord of the Flies", "William Golding", "978-0399501487", "Fiction", 1954, 3));
        fakeBooks.add(new Book("Animal Farm", "George Orwell", "978-0451526342", "Fiction", 1945, 2));
        fakeBooks.add(new Book("The Alchemist", "Paulo Coelho", "978-0062315007", "Fiction", 1988, 3));
        fakeBooks.add(new Book("The Little Prince", "Antoine de Saint-Exupéry", "978-0156013987", "Children's", 1943, 4));
        
        return fakeBooks;
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Check for new requests and show notifications if enabled
        checkForNewRequests();
    }
    
    private void checkForNewRequests() {
        if (!prefsManager.areNewRequestNotificationsEnabled()) {
            return;
        }
        
        // Count pending requests
        int pendingCount = 0;
        if (allRequests != null) {
            for (BookRequest request : allRequests) {
                if ("pending".equals(request.getStatus())) {
                    pendingCount++;
                }
            }
        }
        
        // Show notification if there are pending requests
        if (pendingCount > 0) {
            notificationHelper.showPendingRequestsNotification(pendingCount);
        }
    }
} 