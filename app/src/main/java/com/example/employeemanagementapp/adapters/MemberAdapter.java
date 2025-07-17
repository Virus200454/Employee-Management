package com.example.employeemanagementapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employeemanagementapp.Member;
import com.example.employeemanagementapp.R;

import java.util.List;

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.MemberViewHolder> {

    private List<Member> memberList;
    private OnMemberClickListener listener;

    public interface OnMemberClickListener {
        void onMemberClick(Member member);
        void onMemberLongClick(Member member);
    }

    public MemberAdapter(List<Member> memberList, OnMemberClickListener listener) {
        this.memberList = memberList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_member, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        Member member = memberList.get(position);
        holder.bind(member);
    }

    @Override
    public int getItemCount() {
        return memberList.size();
    }

    public void updateMembers(List<Member> newMembers) {
        memberList.clear();
        memberList.addAll(newMembers);
        notifyDataSetChanged();
    }

    class MemberViewHolder extends RecyclerView.ViewHolder {
        private TextView tvName, tvEmail, tvPhone, tvStatus;

        public MemberViewHolder(@NonNull View itemView) {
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

        public void bind(Member member) {
            tvName.setText(member.getName());
            tvEmail.setText(member.getEmail());
            tvPhone.setText(member.getPhone());
            tvStatus.setText(member.getStatus());

            // Set status color
            switch (member.getStatus().toLowerCase()) {
                case "active":
                    tvStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.success));
                    break;
                case "suspended":
                    tvStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.warning));
                    break;
                case "expired":
                    tvStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.error));
                    break;
                default:
                    tvStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.gray));
                    break;
            }
        }
    }
} 