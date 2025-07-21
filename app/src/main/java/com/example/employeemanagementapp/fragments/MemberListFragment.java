package com.example.employeemanagementapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.employeemanagementapp.ApiMember;
import com.example.employeemanagementapp.BookIssuanceActivity;
import com.example.employeemanagementapp.MemberManagementActivity;
import com.example.employeemanagementapp.R;
import com.example.employeemanagementapp.adapters.ApiMemberAdapter;
import com.example.employeemanagementapp.network.ApiService;
import com.example.employeemanagementapp.network.RetrofitClient;
import com.example.employeemanagementapp.utils.Constants;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MemberListFragment extends Fragment {

    private RecyclerView recyclerView;
    private ApiMemberAdapter adapter;
    private List<ApiMember> memberList;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private FloatingActionButton fabAddMember;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_member_list, container, false);
        
        initializeViews(view);
        setupRecyclerView();
        setupClickListeners();
        loadMembers();
        
        return view;
    }

    private void initializeViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerView);
        progressBar = view.findViewById(R.id.progressBar);
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        fabAddMember = view.findViewById(R.id.fabAddMember);
    }

    private void setupRecyclerView() {
        memberList = new ArrayList<>();
        adapter = new ApiMemberAdapter(memberList, new ApiMemberAdapter.OnApiMemberClickListener() {
            @Override
            public void onMemberClick(ApiMember member) {
                // Handle member click - show edit dialog or navigate to edit fragment
                showMemberOptionsDialog(member);
            }

            @Override
            public void onMemberLongClick(ApiMember member) {
                // Handle long click - show delete confirmation
                showDeleteConfirmationDialog(member);
            }
        });
        
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupClickListeners() {
        fabAddMember.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to add member fragment
                ((MemberManagementActivity) getActivity()).loadFragment(
                    new AddMemberFragment(), Constants.FRAGMENT_ADD_MEMBER);
            }
        });

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                loadMembers();
            }
        });
    }

    private void loadMembers() {
        showLoading(true);
        
        ApiService apiService = RetrofitClient.getApiService();
        Call<List<ApiMember>> call = apiService.getMembers();
        
        call.enqueue(new Callback<List<ApiMember>>() {
            @Override
            public void onResponse(Call<List<ApiMember>> call, Response<List<ApiMember>> response) {
                showLoading(false);
                swipeRefreshLayout.setRefreshing(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    memberList.clear();
                    memberList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(getContext(), "Failed to load members", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ApiMember>> call, Throwable t) {
                showLoading(false);
                swipeRefreshLayout.setRefreshing(false);
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void showMemberOptionsDialog(final ApiMember member) {
        String[] options = {"Edit Member", "View Details", "View Books", "Delete Member"};
        
        new AlertDialog.Builder(requireContext())
                .setTitle("Member Options")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // Edit
                            // Navigate to edit fragment
                            Bundle bundle = new Bundle();
                            bundle.putString(Constants.EXTRA_USERNAME, member.getUsername());
                            EditMemberFragment fragment = new EditMemberFragment();
                            fragment.setArguments(bundle);
                            ((MemberManagementActivity) getActivity()).loadFragment(
                                fragment, Constants.FRAGMENT_EDIT_MEMBER);
                            break;
                        case 1: // View Details
                            showMemberDetailsDialog(member);
                            break;
                        case 2: // View Books
                            showMemberBooksDialog(member);
                            break;
                        case 3: // Delete
                            showDeleteConfirmationDialog(member);
                            break;
                    }
                })
                .show();
    }

    private void showMemberDetailsDialog(ApiMember member) {
        String details = "Username: " + member.getUsername() + "\n" +
                        "Name: " + member.getFullName() + "\n" +
                        "Email: " + member.getEmail() + "\n" +
                        "Contact: " + member.getContact() + "\n" +
                        "Membership End Date: " + member.getMembershipEndDate();
        
        new AlertDialog.Builder(requireContext())
                .setTitle("Member Details")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showMemberBooksDialog(ApiMember member) {
        // Launch BookIssuanceActivity for this member
        Intent intent = new Intent(getActivity(), BookIssuanceActivity.class);
        intent.putExtra("username", member.getUsername());
        startActivity(intent);
    }

    private void showDeleteConfirmationDialog(final ApiMember member) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Member")
                .setMessage("Are you sure you want to delete " + member.getFullName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> deleteMember(member))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteMember(ApiMember member) {
        ApiService apiService = RetrofitClient.getApiService();
        Call<com.example.employeemanagementapp.network.ApiResponse> call = apiService.deleteMember(member.getUsername());
        
        call.enqueue(new Callback<com.example.employeemanagementapp.network.ApiResponse>() {
            @Override
            public void onResponse(Call<com.example.employeemanagementapp.network.ApiResponse> call, Response<com.example.employeemanagementapp.network.ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(getContext(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    loadMembers(); // Refresh the list
                } else {
                    Toast.makeText(getContext(), "Failed to delete member", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<com.example.employeemanagementapp.network.ApiResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.member_list_menu, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_add_member) {
            fabAddMember.performClick();
            return true;
        } else if (id == R.id.action_refresh) {
            loadMembers();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
} 