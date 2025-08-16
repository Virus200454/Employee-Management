package com.example.employeemanagementapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employeemanagementapp.ApiMember;
import com.example.employeemanagementapp.R;

import java.util.List;

public class ApiMemberAdapter extends RecyclerView.Adapter<ApiMemberAdapter.ApiMemberViewHolder> {

    private List<ApiMember> memberList;
    private OnApiMemberClickListener listener;

    public interface OnApiMemberClickListener {
        void onMemberClick(ApiMember member);
        void onMemberLongClick(ApiMember member);
    }

    public ApiMemberAdapter(List<ApiMember> memberList, OnApiMemberClickListener listener) {
        this.memberList = memberList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ApiMemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_member, parent, false);
        return new ApiMemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ApiMemberViewHolder holder, int position) {
        ApiMember member = memberList.get(position);
        holder.bind(member);
    }

    @Override
    public int getItemCount() {
        return memberList.size();
    }

    public void updateMembers(List<ApiMember> newMembers) {
        memberList.clear();
        memberList.addAll(newMembers);
        notifyDataSetChanged();
    }

    class ApiMemberViewHolder extends RecyclerView.ViewHolder {
        private TextView tvName, tvEmail, tvPhone, tvStatus;

        public ApiMemberViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvStatus = itemView.findViewById(R.id.tvStatus);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && listener != null) {
                        listener.onMemberClick(memberList.get(position));
                    }
                }
            });

            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && listener != null) {
                        listener.onMemberLongClick(memberList.get(position));
                    }
                    return true;
                }
            });
        }

        public void bind(ApiMember member) {
            tvName.setText(member.getFullName());
            tvEmail.setText(member.getEmail());
            tvPhone.setText(member.getContact());
            
            // Determine status based on membership end date
            String status = determineMembershipStatus(member.getMembershipEndDate());
            tvStatus.setText(status);

            // Set status color
            switch (status.toLowerCase()) {
                case "active":
                    tvStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.success));
                    break;
                case "expired":
                    tvStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.error));
                    break;
                default:
                    tvStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.gray));
                    break;
            }
        }

        private String determineMembershipStatus(String membershipEndDate) {
            if (membershipEndDate == null || membershipEndDate.isEmpty()) {
                return "Unknown";
            }
            
            try {
                // Simple date comparison - in production, use proper date parsing
                java.time.LocalDate endDate = java.time.LocalDate.parse(membershipEndDate);
                java.time.LocalDate currentDate = java.time.LocalDate.now();
                
                if (endDate.isAfter(currentDate)) {
                    return "Active";
                } else {
                    return "Expired";
                }
            } catch (Exception e) {
                return "Unknown";
            }
        }
    }
} 