package com.example.employeemanagementapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employeemanagementapp.BookRequest;
import com.example.employeemanagementapp.R;

import java.util.ArrayList;
import java.util.List;

public class StudentRequestAdapter extends RecyclerView.Adapter<StudentRequestAdapter.StudentRequestViewHolder> {
    
    private List<BookRequest> requests;
    
    public StudentRequestAdapter() {
        this.requests = new ArrayList<>();
    }
    
    @NonNull
    @Override
    public StudentRequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student_request, parent, false);
        return new StudentRequestViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull StudentRequestViewHolder holder, int position) {
        BookRequest request = requests.get(position);
        holder.bind(request);
    }
    
    @Override
    public int getItemCount() {
        return requests.size();
    }
    
    public void updateRequests(List<BookRequest> newRequests) {
        this.requests.clear();
        this.requests.addAll(newRequests);
        notifyDataSetChanged();
    }
    
    static class StudentRequestViewHolder extends RecyclerView.ViewHolder {
        private TextView tvRequestId, tvStatus, tvBookTitle, tvBookAuthor, tvRequestDate, tvResponseDate;
        
        public StudentRequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRequestId = itemView.findViewById(R.id.tvRequestId);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvBookTitle = itemView.findViewById(R.id.tvBookTitle);
            tvBookAuthor = itemView.findViewById(R.id.tvBookAuthor);
            tvRequestDate = itemView.findViewById(R.id.tvRequestDate);
            tvResponseDate = itemView.findViewById(R.id.tvResponseDate);
        }
        
        public void bind(BookRequest request) {
            tvRequestId.setText("Request #" + request.getId());
            tvBookTitle.setText(request.getBookTitle() != null ? request.getBookTitle() : "Unknown Book");
            tvBookAuthor.setText(request.getBookTitle() != null ? "Author: " + request.getBookTitle() : "Unknown Author");
            
            // Format dates
            if (request.getRequestDate() != null) {
                tvRequestDate.setText("Requested: " + formatDate(request.getRequestDate()));
            }
            
            if (request.getResponseDate() != null) {
                tvResponseDate.setText("Responded: " + formatDate(request.getResponseDate()));
            } else {
                tvResponseDate.setText(""); // No response yet
            }
            
            // Set status and background
            setStatusDisplay(request.getStatus());
        }
        
        private void setStatusDisplay(String status) {
            switch (status) {
                case "pending":
                    tvStatus.setText("Pending");
                    tvStatus.setBackgroundResource(R.drawable.status_pending_background);
                    break;
                case "approved":
                    tvStatus.setText("Approved");
                    tvStatus.setBackgroundResource(R.drawable.status_approved_background);
                    break;
                case "denied":
                    tvStatus.setText("Denied");
                    tvStatus.setBackgroundResource(R.drawable.status_denied_background);
                    break;
                default:
                    tvStatus.setText(status);
                    tvStatus.setBackgroundResource(R.drawable.status_pending_background);
                    break;
            }
        }
        
        private String formatDate(String dateString) {
            // Simple date formatting - you might want to use a proper date formatter
            if (dateString != null && dateString.length() > 10) {
                return dateString.substring(0, 10); // Just show the date part
            }
            return dateString != null ? dateString : "";
        }
    }
} 