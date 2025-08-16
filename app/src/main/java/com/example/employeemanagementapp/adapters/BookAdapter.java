package com.example.employeemanagementapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employeemanagementapp.Book;
import com.example.employeemanagementapp.R;

import java.util.ArrayList;
import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {
    
    private List<Book> books;
    private OnBookActionListener listener;
    private boolean isStudentMode;
    
    public interface OnBookActionListener {
        void onEditBook(Book book);
        void onDeleteBook(Book book);
        void onRequestBook(Book book);
    }
    
    public BookAdapter(OnBookActionListener listener) {
        this.books = new ArrayList<>();
        this.listener = listener;
        this.isStudentMode = false;
    }
    
    public BookAdapter(OnBookActionListener listener, boolean isStudentMode) {
        this.books = new ArrayList<>();
        this.listener = listener;
        this.isStudentMode = isStudentMode;
    }
    
    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = books.get(position);
        holder.bind(book);
    }
    
    @Override
    public int getItemCount() {
        return books.size();
    }
    
    public void updateBooks(List<Book> newBooks) {
        this.books.clear();
        this.books.addAll(newBooks);
        notifyDataSetChanged();
    }
    
    public void filterBooks(List<Book> filteredBooks) {
        this.books.clear();
        this.books.addAll(filteredBooks);
        notifyDataSetChanged();
    }
    
    class BookViewHolder extends RecyclerView.ViewHolder {
        private TextView tvBookTitle, tvBookAuthor, tvIsbn, tvCategory, tvPublicationYear, tvCopies;
        private Button btnEdit, btnDelete, btnRequest;
        
        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookTitle = itemView.findViewById(R.id.tvBookTitle);
            tvBookAuthor = itemView.findViewById(R.id.tvBookAuthor);
            tvIsbn = itemView.findViewById(R.id.tvIsbn);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvPublicationYear = itemView.findViewById(R.id.tvPublicationYear);
            tvCopies = itemView.findViewById(R.id.tvCopies);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnRequest = itemView.findViewById(R.id.btnRequest);
        }
        
        public void bind(Book book) {
            tvBookTitle.setText(book.getTitle());
            tvBookAuthor.setText(book.getAuthor());
            tvIsbn.setText("ISBN: " + (book.getIsbn() != null ? book.getIsbn() : "N/A"));
            tvCategory.setText(book.getCategory() != null ? book.getCategory() : "General");
            tvPublicationYear.setText(String.valueOf(book.getPublicationYear()));
            tvCopies.setText("Available: " + book.getAvailableCopies() + "/" + book.getTotalCopies());
            
            // Show/hide buttons based on mode
            if (isStudentMode) {
                btnEdit.setVisibility(View.GONE);
                btnDelete.setVisibility(View.GONE);
                btnRequest.setVisibility(View.VISIBLE);
                
                // Set click listener for request button
                btnRequest.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onRequestBook(book);
                    }
                });
            } else {
                btnEdit.setVisibility(View.VISIBLE);
                btnDelete.setVisibility(View.VISIBLE);
                btnRequest.setVisibility(View.GONE);
                
                // Set click listeners for edit and delete buttons
                btnEdit.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onEditBook(book);
                    }
                });
                
                btnDelete.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onDeleteBook(book);
                    }
                });
            }
        }
    }
} 