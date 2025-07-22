package com.example.employeemanagementapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employeemanagementapp.adapters.BookAdapter;
import com.example.employeemanagementapp.data.BookDataManager;
import com.example.employeemanagementapp.utils.ErrorHandler;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class BookManagementActivity extends AppCompatActivity implements BookAdapter.OnBookActionListener {
    
    private RecyclerView rvBooks;
    private BookAdapter bookAdapter;
    private DatabaseHelper databaseHelper;
    private BookDataManager bookDataManager;
    private EditText etSearchBooks;
    private ImageButton btnFilter;
    private LinearLayout emptyState;
    private FloatingActionButton fabAddBook;
    
    private List<Book> allBooks;
    private List<Book> filteredBooks;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_management);
        
        // Initialize database helper and data manager
        databaseHelper = new DatabaseHelper(this);
        bookDataManager = new BookDataManager(this);
        
        // Initialize views
        initViews();
        
        // Set up action bar
        setupActionBar();
        
        // Set up RecyclerView
        setupRecyclerView();
        
        // Set up search functionality
        setupSearch();
        
        // Set up click listeners
        setupClickListeners();
        
        // Load books
        loadBooks();
    }
    
    private void initViews() {
        rvBooks = findViewById(R.id.rvBooks);
        etSearchBooks = findViewById(R.id.etSearchBooks);
        btnFilter = findViewById(R.id.btnFilter);
        emptyState = findViewById(R.id.emptyState);
        fabAddBook = findViewById(R.id.fabAddBook);
    }
    
    private void setupActionBar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Book Management");
        }
    }
    
    private void setupRecyclerView() {
        bookAdapter = new BookAdapter(this);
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
    
    private void setupClickListeners() {
        fabAddBook.setOnClickListener(v -> openAddBookActivity());
        
        btnFilter.setOnClickListener(v -> showFilterDialog());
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
                ErrorHandler.showNetworkError(BookManagementActivity.this);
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
                ErrorHandler.showOfflineMessage(BookManagementActivity.this);
            }
        });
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
    
    private void filterBooks(String query) {
        filteredBooks.clear();
        
        if (query.isEmpty()) {
            filteredBooks.addAll(allBooks);
        } else {
            String lowerQuery = query.toLowerCase();
            for (Book book : allBooks) {
                if (book.getTitle().toLowerCase().contains(lowerQuery) ||
                    book.getAuthor().toLowerCase().contains(lowerQuery) ||
                    (book.getIsbn() != null && book.getIsbn().toLowerCase().contains(lowerQuery)) ||
                    (book.getCategory() != null && book.getCategory().toLowerCase().contains(lowerQuery))) {
                    filteredBooks.add(book);
                }
            }
        }
        
        updateUI();
    }
    
    private void showFilterDialog() {
        String[] filterOptions = {"All Books", "Available Only", "Out of Stock", "By Category"};
        
        new AlertDialog.Builder(this)
                .setTitle("Filter Books")
                .setItems(filterOptions, (dialog, which) -> {
                    switch (which) {
                        case 0: // All Books
                            filteredBooks.clear();
                            filteredBooks.addAll(allBooks);
                            break;
                        case 1: // Available Only
                            filteredBooks.clear();
                            for (Book book : allBooks) {
                                if (book.isAvailable()) {
                                    filteredBooks.add(book);
                                }
                            }
                            break;
                        case 2: // Out of Stock
                            filteredBooks.clear();
                            for (Book book : allBooks) {
                                if (!book.isAvailable()) {
                                    filteredBooks.add(book);
                                }
                            }
                            break;
                        case 3: // By Category
                            showCategoryFilterDialog();
                            return;
                    }
                    updateUI();
                })
                .show();
    }
    
    private void showCategoryFilterDialog() {
        // Get unique categories
        List<String> categories = new ArrayList<>();
        for (Book book : allBooks) {
            if (book.getCategory() != null && !book.getCategory().isEmpty() && !categories.contains(book.getCategory())) {
                categories.add(book.getCategory());
            }
        }
        
        if (categories.isEmpty()) {
            Toast.makeText(this, "No categories found", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String[] categoryArray = categories.toArray(new String[0]);
        
        new AlertDialog.Builder(this)
                .setTitle("Select Category")
                .setItems(categoryArray, (dialog, which) -> {
                    String selectedCategory = categoryArray[which];
                    filteredBooks.clear();
                    for (Book book : allBooks) {
                        if (selectedCategory.equals(book.getCategory())) {
                            filteredBooks.add(book);
                        }
                    }
                    updateUI();
                })
                .show();
    }
    
    private void openAddBookActivity() {
        Intent intent = new Intent(this, AddEditBookActivity.class);
        startActivityForResult(intent, 1001);
    }
    
    private void openEditBookActivity(Book book) {
        Intent intent = new Intent(this, AddEditBookActivity.class);
        intent.putExtra(AddEditBookActivity.EXTRA_BOOK_ID, book.getId());
        intent.putExtra(AddEditBookActivity.EXTRA_BOOK_TITLE, book.getTitle());
        intent.putExtra(AddEditBookActivity.EXTRA_BOOK_AUTHOR, book.getAuthor());
        intent.putExtra(AddEditBookActivity.EXTRA_BOOK_ISBN, book.getIsbn());
        intent.putExtra(AddEditBookActivity.EXTRA_BOOK_CATEGORY, book.getCategory());
        intent.putExtra(AddEditBookActivity.EXTRA_BOOK_YEAR, book.getPublicationYear());
        intent.putExtra(AddEditBookActivity.EXTRA_BOOK_TOTAL_COPIES, book.getTotalCopies());
        intent.putExtra(AddEditBookActivity.EXTRA_BOOK_AVAILABLE_COPIES, book.getAvailableCopies());
        startActivityForResult(intent, 1002);
    }
    
    @Override
    public void onEditBook(Book book) {
        openEditBookActivity(book);
    }
    
    @Override
    public void onDeleteBook(Book book) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Book")
                .setMessage("Are you sure you want to delete '" + book.getTitle() + "'? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    bookDataManager.deleteBook(book.getId(), new BookDataManager.DataCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean success) {
                            Toast.makeText(BookManagementActivity.this, "Book deleted successfully", Toast.LENGTH_SHORT).show();
                            loadBooks(); // Reload the list
                        }
                        
                        @Override
                        public void onError(String error) {
                            Toast.makeText(BookManagementActivity.this, "Error deleting book: " + error, Toast.LENGTH_SHORT).show();
                        }
                        
                        @Override
                        public void onOfflineData(Boolean success) {
                            Toast.makeText(BookManagementActivity.this, "Book deleted (offline mode)", Toast.LENGTH_SHORT).show();
                            loadBooks(); // Reload the list
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    @Override
    public void onRequestBook(Book book) {
        // Staff cannot request books - this method is for student mode only
        Toast.makeText(this, "Staff cannot request books", Toast.LENGTH_SHORT).show();
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (resultCode == RESULT_OK) {
            loadBooks(); // Reload the list after adding/editing
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.book_management_menu, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (item.getItemId() == R.id.action_add_sample_books) {
            addSampleBooks();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    private void addSampleBooks() {
        // Add some sample books to the database
        List<Book> sampleBooks = new ArrayList<>();
        
        sampleBooks.add(new Book("The Great Gatsby", "F. Scott Fitzgerald", "978-0743273565", "Fiction", 1925, 3));
        sampleBooks.add(new Book("To Kill a Mockingbird", "Harper Lee", "978-0446310789", "Fiction", 1960, 2));
        sampleBooks.add(new Book("1984", "George Orwell", "978-0451524935", "Fiction", 1949, 4));
        sampleBooks.add(new Book("Pride and Prejudice", "Jane Austen", "978-0141439518", "Romance", 1813, 2));
        sampleBooks.add(new Book("The Hobbit", "J.R.R. Tolkien", "978-0547928241", "Fantasy", 1937, 3));
        sampleBooks.add(new Book("The Catcher in the Rye", "J.D. Salinger", "978-0316769488", "Fiction", 1951, 2));
        sampleBooks.add(new Book("Lord of the Flies", "William Golding", "978-0399501487", "Fiction", 1954, 3));
        sampleBooks.add(new Book("Animal Farm", "George Orwell", "978-0451526342", "Fiction", 1945, 2));
        
        for (Book book : sampleBooks) {
            databaseHelper.insertBook(book);
        }
        
        Toast.makeText(this, "Sample books added successfully!", Toast.LENGTH_SHORT).show();
        loadBooks();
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