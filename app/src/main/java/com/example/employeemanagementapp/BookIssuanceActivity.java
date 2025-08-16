package com.example.employeemanagementapp;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.employeemanagementapp.adapters.ApiBookAdapter;
import com.example.employeemanagementapp.DatabaseHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;



public class BookIssuanceActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ApiBookAdapter adapter;
    private List<ApiBook> bookList;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private FloatingActionButton fabIssueBook;
    private String selectedUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_issuance);
        
        // Get username from intent
        selectedUsername = getIntent().getStringExtra("username");
        if (selectedUsername == null) {
            Toast.makeText(this, "No member selected", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Enable back button in action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Books Issued to " + selectedUsername);
        }

        initializeViews();
        setupRecyclerView();
        setupClickListeners();
        loadBooks();
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        fabIssueBook = findViewById(R.id.fabIssueBook);
    }

    private void setupRecyclerView() {
        bookList = new ArrayList<>();
        adapter = new ApiBookAdapter(bookList, new ApiBookAdapter.OnApiBookClickListener() {
            @Override
            public void onBookClick(ApiBook book) {
                showBookOptionsDialog(book);
            }

            @Override
            public void onBookLongClick(ApiBook book) {
                showReturnBookDialog(book);
            }
        });
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupClickListeners() {
        fabIssueBook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showIssueBookDialog();
            }
        });

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                loadBooks();
            }
        });
    }

    private void loadBooks() {
        showLoading(true);
        
        // Use local database instead of API
        DatabaseHelper databaseHelper = new DatabaseHelper(this);
        List<ApiBook> books = databaseHelper.getIssuedBooksByUsername(selectedUsername);
        
        showLoading(false);
        swipeRefreshLayout.setRefreshing(false);
        
        bookList.clear();
        bookList.addAll(books);
        adapter.notifyDataSetChanged();
        
        if (books.isEmpty()) {
            Toast.makeText(this, "No books issued to this member", Toast.LENGTH_SHORT).show();
        }
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void showIssueBookDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_issue_book, null);
        EditText etBookTitle = dialogView.findViewById(R.id.etBookTitle);
        EditText etIssueDate = dialogView.findViewById(R.id.etIssueDate);
        EditText etReturnDate = dialogView.findViewById(R.id.etReturnDate);

        // Set default dates
        LocalDate today = LocalDate.now();
        LocalDate returnDate = today.plusDays(14); // Default 2 weeks
        
        etIssueDate.setText(today.format(DateTimeFormatter.ISO_LOCAL_DATE));
        etReturnDate.setText(returnDate.format(DateTimeFormatter.ISO_LOCAL_DATE));

        new AlertDialog.Builder(this)
                .setTitle("Issue Book to " + selectedUsername)
                .setView(dialogView)
                .setPositiveButton("Issue Book", (dialog, which) -> {
                    String bookTitle = etBookTitle.getText().toString().trim();
                    String issueDate = etIssueDate.getText().toString().trim();
                    String returnDateStr = etReturnDate.getText().toString().trim();

                    if (bookTitle.isEmpty()) {
                        Toast.makeText(this, "Please enter book title", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    issueBook(bookTitle, issueDate, returnDateStr);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void issueBook(String bookTitle, String issueDate, String returnDate) {
        ApiBook book = new ApiBook(selectedUsername, bookTitle, issueDate, returnDate);
        
        // Use local database instead of API
        DatabaseHelper databaseHelper = new DatabaseHelper(this);
        long result = databaseHelper.insertIssuedBook(book);
        
        if (result != -1) {
            Toast.makeText(this, "Book issued successfully", Toast.LENGTH_SHORT).show();
            loadBooks(); // Refresh the list
        } else {
            Toast.makeText(this, "Failed to issue book", Toast.LENGTH_SHORT).show();
        }
    }

    private void showBookOptionsDialog(final ApiBook book) {
        String[] options = {"View Details", "Return Book"};
        
        new AlertDialog.Builder(this)
                .setTitle("Book Options")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // View Details
                            showBookDetailsDialog(book);
                            break;
                        case 1: // Return Book
                            showReturnBookDialog(book);
                            break;
                    }
                })
                .show();
    }

    private void showBookDetailsDialog(ApiBook book) {
        String details = "Book Title: " + book.getBookTitle() + "\n" +
                        "Issued to: " + book.getUsername() + "\n" +
                        "Issue Date: " + book.getIssueDate() + "\n" +
                        "Return Date: " + book.getReturnDate();
        
        new AlertDialog.Builder(this)
                .setTitle("Book Details")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showReturnBookDialog(final ApiBook book) {
        new AlertDialog.Builder(this)
                .setTitle("Return Book")
                .setMessage("Are you sure you want to return '" + book.getBookTitle() + "'?")
                .setPositiveButton("Return", (dialog, which) -> returnBook(book))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void returnBook(ApiBook book) {
        // Use local database instead of API
        DatabaseHelper databaseHelper = new DatabaseHelper(this);
        boolean result = databaseHelper.deleteIssuedBook(book.getId());
        
        if (result) {
            Toast.makeText(this, "Book returned successfully", Toast.LENGTH_SHORT).show();
            loadBooks(); // Refresh the list
        } else {
            Toast.makeText(this, "Failed to return book", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.book_issuance_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (item.getItemId() == R.id.action_refresh) {
            loadBooks();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
} 