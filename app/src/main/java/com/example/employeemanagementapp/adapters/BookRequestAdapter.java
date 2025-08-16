package com.example.employeemanagementapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employeemanagementapp.BookRequest;
import com.example.employeemanagementapp.R;

import java.util.ArrayList;
import java.util.List;

public class BookRequestAdapter extends RecyclerView.Adapter<BookRequestAdapter.BookRequestViewHolder> {
    
    private List<BookRequest> requests;
    private OnBookRequestActionListener listener;
    
    public interface OnBookRequestActionListener {
        void onApproveRequest(BookRequest request);
        void onDenyRequest(BookRequest request);
    }
    
    public BookRequestAdapter(OnBookRequestActionListener listener) {
        this.requests = new ArrayList<>();
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public BookRequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book_request, parent, false);
        return new BookRequestViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull BookRequestViewHolder holder, int position) {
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
    
    public void filterRequests(List<BookRequest> filteredRequests) {
        this.requests.clear();
        this.requests.addAll(filteredRequests);
        notifyDataSetChanged();
    }
    
    class BookRequestViewHolder extends RecyclerView.ViewHolder {
        private TextView tvRequestId, tvStatus, tvBookTitle, tvBookAuthor, tvMemberName, tvMemberId, tvRequestDate, tvResponseDate;
        private LinearLayout actionButtons;
        private Button btnApprove, btnDeny;
        
        public BookRequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRequestId = itemView.findViewById(R.id.tvRequestId);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvBookTitle = itemView.findViewById(R.id.tvBookTitle);
            tvBookAuthor = itemView.findViewById(R.id.tvBookAuthor);
            tvMemberName = itemView.findViewById(R.id.tvMemberName);
            tvMemberId = itemView.findViewById(R.id.tvMemberId);
            tvRequestDate = itemView.findViewById(R.id.tvRequestDate);
            tvResponseDate = itemView.findViewById(R.id.tvResponseDate);
            actionButtons = itemView.findViewById(R.id.actionButtons);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnDeny = itemView.findViewById(R.id.btnDeny);
        }
        
        public void bind(BookRequest request) {
            tvRequestId.setText("Request #" + request.getId());
            tvBookTitle.setText(request.getBookTitle() != null ? request.getBookTitle() : "Unknown Book");
            tvBookAuthor.setText(request.getBookTitle() != null ? "Author: " + request.getBookTitle() : "Unknown Author");
            tvMemberName.setText("Member: " + (request.getMemberName() != null ? request.getMemberName() : "Unknown"));
            tvMemberId.setText("ID: " + request.getMemberId());
            
            // Format dates
            if (request.getRequestDate() != null) {
                tvRequestDate.setText("Requested: " + formatDate(request.getRequestDate()));
            }
            
            if (request.getResponseDate() != null) {
                tvResponseDate.setText("Responded: " + formatDate(request.getResponseDate()));
            }
            
            // Set status and background
            setStatusDisplay(request.getStatus());
            
            // Show/hide action buttons based on status
            if ("pending".equals(request.getStatus())) {
                actionButtons.setVisibility(View.VISIBLE);
                btnApprove.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onApproveRequest(request);
                    }
                });
                btnDeny.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onDenyRequest(request);
                    }
                });
            } else {
                actionButtons.setVisibility(View.GONE);
            }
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