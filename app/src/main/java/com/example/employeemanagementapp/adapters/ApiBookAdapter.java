package com.example.employeemanagementapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employeemanagementapp.ApiBook;
import com.example.employeemanagementapp.R;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ApiBookAdapter extends RecyclerView.Adapter<ApiBookAdapter.ApiBookViewHolder> {

    private List<ApiBook> bookList;
    private OnApiBookClickListener listener;

    public interface OnApiBookClickListener {
        void onBookClick(ApiBook book);
        void onBookLongClick(ApiBook book);
    }

    public ApiBookAdapter(List<ApiBook> bookList, OnApiBookClickListener listener) {
        this.bookList = bookList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ApiBookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_api_book, parent, false);
        return new ApiBookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ApiBookViewHolder holder, int position) {
        ApiBook book = bookList.get(position);
        holder.bind(book);
    }

    @Override
    public int getItemCount() {
        return bookList.size();
    }

    public void updateBooks(List<ApiBook> newBooks) {
        bookList.clear();
        bookList.addAll(newBooks);
        notifyDataSetChanged();
    }

    class ApiBookViewHolder extends RecyclerView.ViewHolder {
        private TextView tvTitle, tvAuthor, tvIssueDate, tvReturnDate, tvStatus;

        public ApiBookViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvIssueDate = itemView.findViewById(R.id.tvIssueDate);
            tvReturnDate = itemView.findViewById(R.id.tvReturnDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && listener != null) {
                        listener.onBookClick(bookList.get(position));
                    }
                }
            });

            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && listener != null) {
                        listener.onBookLongClick(bookList.get(position));
                    }
                    return true;
                }
            });
        }

        public void bind(ApiBook book) {
            tvTitle.setText(book.getBookTitle());
            tvAuthor.setText("Issued to: " + book.getUsername());
            tvIssueDate.setText("Issue Date: " + book.getIssueDate());
            tvReturnDate.setText("Return Date: " + book.getReturnDate());
            
            // Determine status based on return date
            String status = determineBookStatus(book.getReturnDate());
            tvStatus.setText(status);

            // Set status color
            switch (status.toLowerCase()) {
                case "on time":
                    tvStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.success));
                    break;
                case "overdue":
                    tvStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.error));
                    break;
                case "due soon":
                    tvStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.warning));
                    break;
                default:
                    tvStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.gray));
                    break;
            }
        }

        private String determineBookStatus(String returnDate) {
            if (returnDate == null || returnDate.isEmpty()) {
                return "Unknown";
            }
            
            try {
                LocalDate returnDateObj = LocalDate.parse(returnDate);
                LocalDate currentDate = LocalDate.now();
                LocalDate warningDate = currentDate.plusDays(3); // 3 days before due date
                
                if (returnDateObj.isBefore(currentDate)) {
                    return "Overdue";
                } else if (returnDateObj.isBefore(warningDate)) {
                    return "Due Soon";
                } else {
                    return "On Time";
                }
            } catch (Exception e) {
                return "Unknown";
            }
        }
    }
} 