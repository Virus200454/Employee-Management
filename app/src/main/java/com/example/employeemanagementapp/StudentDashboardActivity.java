package com.example.employeemanagementapp;

import android.content.Intent;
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
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employeemanagementapp.adapters.BookAdapter;
import com.example.employeemanagementapp.data.BookDataManager;
import com.example.employeemanagementapp.utils.SharedPreferencesManager;
import com.example.employeemanagementapp.utils.Constants;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class StudentDashboardActivity extends AppCompatActivity implements BookAdapter.OnBookActionListener {
    
    private RecyclerView rvBooks;
    private BookAdapter bookAdapter;
    private DatabaseHelper databaseHelper;
    private BookDataManager bookDataManager;
    private EditText etSearchBooks;
    private LinearLayout emptyState;
    private FloatingActionButton fabMyRequests;
    
    private List<Book> allBooks;
    private List<Book> filteredBooks;
    private SharedPreferencesManager prefsManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);
        
        // Initialize database helper and data manager
        databaseHelper = new DatabaseHelper(this);
        bookDataManager = new BookDataManager(this);
        prefsManager = new SharedPreferencesManager(this);
        
        // Check if user is logged in and has student role
        if (!prefsManager.isLoggedIn()) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        
        // Check if user has appropriate role for student dashboard
        String userRole = prefsManager.getStaffRole();
        if (!Constants.ROLE_STUDENT.equals(userRole)) {
            // Staff trying to access student dashboard - redirect to staff dashboard
            Toast.makeText(this, "Staff should use the Staff Dashboard", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(this, StaffDashboardActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        
        // Initialize views
        initViews();
        
        // Set up action bar
        setupActionBar();
        
        // Set up RecyclerView
        setupRecyclerView();
        
        // Set up search functionality
        setupSearch();
        
        // Load books
        loadBooks();
    }
    
    private void initViews() {
        rvBooks = findViewById(R.id.rvBooks);
        etSearchBooks = findViewById(R.id.etSearchBooks);
        emptyState = findViewById(R.id.emptyState);
        fabMyRequests = findViewById(R.id.fabMyRequests);
    }
    
    private void setupActionBar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Student Dashboard - Browse Books");
        }
    }
    
    private void setupRecyclerView() {
        bookAdapter = new BookAdapter(this, true); // true for student mode
        rvBooks.setLayoutManager(new LinearLayoutManager(this));
        rvBooks.setAdapter(bookAdapter);
    }
    
    private void setupSearch() {
        etSearchBooks.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterBooks(s.toString());
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    
    private void loadBooks() {
        bookDataManager.getAllBooks(new BookDataManager.DataCallback<List<Book>>() {
            @Override
            public void onSuccess(List<Book> data) {
                allBooks = data;
                filteredBooks = new ArrayList<>(allBooks);
                updateUI();
            }
            
            @Override
            public void onError(String error) {
                Toast.makeText(StudentDashboardActivity.this, "Error loading books: " + error, Toast.LENGTH_SHORT).show();
                // Load fake data as fallback
                allBooks = getFakeBooks();
                filteredBooks = new ArrayList<>(allBooks);
                updateUI();
            }
            
            @Override
            public void onOfflineData(List<Book> data) {
                allBooks = data;
                filteredBooks = new ArrayList<>(allBooks);
                updateUI();
                Toast.makeText(StudentDashboardActivity.this, "Showing offline data", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void filterBooks(String query) {
        List<Book> searchResults = new ArrayList<>();
        
        for (Book book : allBooks) {
            if (query.isEmpty() || 
                book.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                book.getAuthor().toLowerCase().contains(query.toLowerCase()) ||
                book.getCategory().toLowerCase().contains(query.toLowerCase()) ||
                book.getIsbn().toLowerCase().contains(query.toLowerCase())) {
                searchResults.add(book);
            }
        }
        
        bookAdapter.updateBooks(searchResults);
        updateUIForSearch(searchResults.isEmpty());
    }
    
    private void updateUI() {
        if (filteredBooks.isEmpty()) {
            rvBooks.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            rvBooks.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
            bookAdapter.updateBooks(filteredBooks);
        }
    }
    
    private void updateUIForSearch(boolean isEmpty) {
        if (isEmpty && !etSearchBooks.getText().toString().isEmpty()) {
            rvBooks.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            rvBooks.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
        }
    }
    
    @Override
    public void onRequestBook(Book book) {
        // Create a book request for the student
        BookRequest request = new BookRequest(prefsManager.getStaffId(), book.getId());
        request.setStatus("pending");
        
        bookDataManager.createBookRequest(request, new BookDataManager.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean success) {
                Toast.makeText(StudentDashboardActivity.this, 
                    "Book request submitted successfully for '" + book.getTitle() + "'", 
                    Toast.LENGTH_LONG).show();
            }
            
            @Override
            public void onError(String error) {
                Toast.makeText(StudentDashboardActivity.this, 
                    "Error submitting request: " + error, 
                    Toast.LENGTH_SHORT).show();
            }
            
            @Override
            public void onOfflineData(Boolean success) {
                Toast.makeText(StudentDashboardActivity.this, 
                    "Book request submitted (offline mode) for '" + book.getTitle() + "'", 
                    Toast.LENGTH_LONG).show();
            }
        });
    }
    
    @Override
    public void onEditBook(Book book) {
        // Students cannot edit books
        Toast.makeText(this, "Students cannot edit books", Toast.LENGTH_SHORT).show();
    }
    
    @Override
    public void onDeleteBook(Book book) {
        // Students cannot delete books
        Toast.makeText(this, "Students cannot delete books", Toast.LENGTH_SHORT).show();
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.student_dashboard_menu, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_my_requests) {
            openMyRequests();
            return true;
        } else if (id == R.id.action_my_profile) {
            openMyProfile();
            return true;
        } else if (id == R.id.action_settings) {
            openSettings();
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    private void openMyProfile() {
        Intent intent = new Intent(this, MemberProfileActivity.class);
        startActivity(intent);
    }
    
    private void openSettings() {
        Intent intent = new Intent(this, SettingsActivity.class);
        startActivity(intent);
    }
    
    private void openMyRequests() {
        Intent intent = new Intent(this, StudentRequestsActivity.class);
        startActivity(intent);
    }
    
    private void logout() {
        prefsManager.clearAll();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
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
} 