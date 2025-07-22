package com.example.employeemanagementapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.employeemanagementapp.data.BookDataManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddEditBookActivity extends AppCompatActivity {
    
    public static final String EXTRA_BOOK_ID = "book_id";
    public static final String EXTRA_BOOK_TITLE = "book_title";
    public static final String EXTRA_BOOK_AUTHOR = "book_author";
    public static final String EXTRA_BOOK_ISBN = "book_isbn";
    public static final String EXTRA_BOOK_CATEGORY = "book_category";
    public static final String EXTRA_BOOK_YEAR = "book_year";
    public static final String EXTRA_BOOK_TOTAL_COPIES = "book_total_copies";
    public static final String EXTRA_BOOK_AVAILABLE_COPIES = "book_available_copies";
    
    private TextInputEditText etBookTitle, etAuthor, etIsbn, etCategory, etPublicationYear, etTotalCopies, etAvailableCopies;
    private TextInputLayout tilAvailableCopies;
    private DatabaseHelper databaseHelper;
    private BookDataManager bookDataManager;
    private boolean isEditMode = false;
    private int bookId = -1;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_book);
        
        // Initialize database helper and data manager
        databaseHelper = new DatabaseHelper(this);
        bookDataManager = new BookDataManager(this);
        
        // Initialize views
        initViews();
        
        // Check if we're in edit mode
        checkEditMode();
        
        // Set up action bar
        setupActionBar();
        
        // Set up click listeners
        setupClickListeners();
    }
    
    private void initViews() {
        etBookTitle = findViewById(R.id.etBookTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etIsbn = findViewById(R.id.etIsbn);
        etCategory = findViewById(R.id.etCategory);
        etPublicationYear = findViewById(R.id.etPublicationYear);
        etTotalCopies = findViewById(R.id.etTotalCopies);
        etAvailableCopies = findViewById(R.id.etAvailableCopies);
        tilAvailableCopies = findViewById(R.id.tilAvailableCopies);
    }
    
    private void checkEditMode() {
        Intent intent = getIntent();
        if (intent.hasExtra(EXTRA_BOOK_ID)) {
            isEditMode = true;
            bookId = intent.getIntExtra(EXTRA_BOOK_ID, -1);
            
            // Show available copies field for editing
            tilAvailableCopies.setVisibility(View.VISIBLE);
            
            // Populate fields with existing data
            populateFields(intent);
        }
    }
    
    private void populateFields(Intent intent) {
        etBookTitle.setText(intent.getStringExtra(EXTRA_BOOK_TITLE));
        etAuthor.setText(intent.getStringExtra(EXTRA_BOOK_AUTHOR));
        etIsbn.setText(intent.getStringExtra(EXTRA_BOOK_ISBN));
        etCategory.setText(intent.getStringExtra(EXTRA_BOOK_CATEGORY));
        etPublicationYear.setText(String.valueOf(intent.getIntExtra(EXTRA_BOOK_YEAR, 0)));
        etTotalCopies.setText(String.valueOf(intent.getIntExtra(EXTRA_BOOK_TOTAL_COPIES, 1)));
        etAvailableCopies.setText(String.valueOf(intent.getIntExtra(EXTRA_BOOK_AVAILABLE_COPIES, 1)));
    }
    
    private void setupActionBar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(isEditMode ? "Edit Book" : "Add New Book");
        }
    }
    
    private void setupClickListeners() {
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());
        findViewById(R.id.btnSave).setOnClickListener(v -> saveBook());
    }
    
    private void saveBook() {
        // Validate input
        if (!validateInput()) {
            return;
        }
        
        // Create book object
        Book book = new Book();
        if (isEditMode) {
            book.setId(bookId);
        }
        book.setTitle(etBookTitle.getText().toString().trim());
        book.setAuthor(etAuthor.getText().toString().trim());
        book.setIsbn(etIsbn.getText().toString().trim());
        book.setCategory(etCategory.getText().toString().trim());
        
        String yearStr = etPublicationYear.getText().toString().trim();
        if (!TextUtils.isEmpty(yearStr)) {
            book.setPublicationYear(Integer.parseInt(yearStr));
        }
        
        book.setTotalCopies(Integer.parseInt(etTotalCopies.getText().toString().trim()));
        
        if (isEditMode) {
            book.setAvailableCopies(Integer.parseInt(etAvailableCopies.getText().toString().trim()));
        } else {
            book.setAvailableCopies(book.getTotalCopies());
        }
        
        // Save book using data manager
        if (isEditMode) {
            bookDataManager.updateBook(book, new BookDataManager.DataCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean success) {
                    Toast.makeText(AddEditBookActivity.this, "Book updated successfully!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                }
                
                @Override
                public void onError(String error) {
                    Toast.makeText(AddEditBookActivity.this, "Error updating book: " + error, Toast.LENGTH_SHORT).show();
                }
                
                @Override
                public void onOfflineData(Boolean success) {
                    Toast.makeText(AddEditBookActivity.this, "Book updated (offline mode)", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                }
            });
        } else {
            bookDataManager.addBook(book, new BookDataManager.DataCallback<Boolean>() {
                @Override
                public void onSuccess(Boolean success) {
                    Toast.makeText(AddEditBookActivity.this, "Book added successfully!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                }
                
                @Override
                public void onError(String error) {
                    Toast.makeText(AddEditBookActivity.this, "Error adding book: " + error, Toast.LENGTH_SHORT).show();
                }
                
                @Override
                public void onOfflineData(Boolean success) {
                    Toast.makeText(AddEditBookActivity.this, "Book added (offline mode)", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                }
            });
        }
    }
    
    private boolean validateInput() {
        boolean isValid = true;
        
        // Validate title
        if (TextUtils.isEmpty(etBookTitle.getText().toString().trim())) {
            etBookTitle.setError("Book title is required");
            isValid = false;
        }
        
        // Validate author
        if (TextUtils.isEmpty(etAuthor.getText().toString().trim())) {
            etAuthor.setError("Author is required");
            isValid = false;
        }
        
        // Validate total copies
        String totalCopiesStr = etTotalCopies.getText().toString().trim();
        if (TextUtils.isEmpty(totalCopiesStr)) {
            etTotalCopies.setError("Total copies is required");
            isValid = false;
        } else {
            try {
                int totalCopies = Integer.parseInt(totalCopiesStr);
                if (totalCopies <= 0) {
                    etTotalCopies.setError("Total copies must be greater than 0");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                etTotalCopies.setError("Please enter a valid number");
                isValid = false;
            }
        }
        
        // Validate available copies (for edit mode)
        if (isEditMode) {
            String availableCopiesStr = etAvailableCopies.getText().toString().trim();
            if (TextUtils.isEmpty(availableCopiesStr)) {
                etAvailableCopies.setError("Available copies is required");
                isValid = false;
            } else {
                try {
                    int availableCopies = Integer.parseInt(availableCopiesStr);
                    int totalCopies = Integer.parseInt(etTotalCopies.getText().toString().trim());
                    if (availableCopies < 0 || availableCopies > totalCopies) {
                        etAvailableCopies.setError("Available copies must be between 0 and total copies");
                        isValid = false;
                    }
                } catch (NumberFormatException e) {
                    etAvailableCopies.setError("Please enter a valid number");
                    isValid = false;
                }
            }
        }
        
        // Validate publication year
        String yearStr = etPublicationYear.getText().toString().trim();
        if (!TextUtils.isEmpty(yearStr)) {
            try {
                int year = Integer.parseInt(yearStr);
                if (year < 1000 || year > 2100) {
                    etPublicationYear.setError("Please enter a valid year");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                etPublicationYear.setError("Please enter a valid year");
                isValid = false;
            }
        }
        
        return isValid;
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    @Override
    public void onBackPressed() {
        // Check if there are unsaved changes
        if (hasUnsavedChanges()) {
            new AlertDialog.Builder(this)
                    .setTitle("Unsaved Changes")
                    .setMessage("You have unsaved changes. Are you sure you want to leave?")
                    .setPositiveButton("Leave", (dialog, which) -> super.onBackPressed())
                    .setNegativeButton("Stay", null)
                    .show();
        } else {
            super.onBackPressed();
        }
    }
    
    private boolean hasUnsavedChanges() {
        // Simple check - if any field has content, consider it as unsaved changes
        return !TextUtils.isEmpty(etBookTitle.getText()) ||
               !TextUtils.isEmpty(etAuthor.getText()) ||
               !TextUtils.isEmpty(etIsbn.getText()) ||
               !TextUtils.isEmpty(etCategory.getText()) ||
               !TextUtils.isEmpty(etPublicationYear.getText()) ||
               !TextUtils.isEmpty(etTotalCopies.getText()) ||
               (isEditMode && !TextUtils.isEmpty(etAvailableCopies.getText()));
    }
} 