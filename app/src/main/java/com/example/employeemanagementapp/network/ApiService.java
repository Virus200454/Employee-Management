package com.example.employeemanagementapp.network;

import com.example.employeemanagementapp.Member;
import com.example.employeemanagementapp.BookRequest;

// ApiService.java
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {
    // Member management endpoints
    @GET("/members")
    Call<List<Member>> getMembers();

    @POST("/members/add")
    Call<Void> createMember(@Body Member member);

    @GET("/members/get/{id}")
    Call<Member> getMemberById(@Path("id") int id);

    @PUT("/members/edit/{id}")
    Call<Void> updateMember(@Path("id") int id, @Body Member member);

    @DELETE("/members/delete/{id}")
    Call<Void> deleteMember(@Path("id") int id);

    // Book request management endpoints
    @GET("/book-requests")
    Call<List<BookRequest>> getBookRequests();

    @POST("/book-requests/add")
    Call<Void> createBookRequest(@Body BookRequest request);

    @PUT("/book-requests/{id}/status")
    Call<Void> updateBookRequestStatus(@Path("id") int id, @Body BookRequest request);

    // Staff authentication
    @POST("/staff/login")
    Call<Void> staffLogin(@Body StaffLoginRequest loginRequest);

    // Legacy employee endpoints (keeping for compatibility)
    @GET("/employees")
    Call<List<com.example.employeemanagementapp.Employee>> getEmployees();

    @POST("/employees/add")
    Call<Void> createEmployee(@Body com.example.employeemanagementapp.Employee employee);

    @DELETE("/employees/delete/{id}")
    Call<Void> deleteEmployee(@Path("id") int id);

    @GET("/employees/get/{id}")
    Call<com.example.employeemanagementapp.Employee> getEmployeeById(@Path("id") int id);

    @PUT("/employees/edit/{id}")
    Call<Void> updateEmployee(@Path("id") int id, @Body com.example.employeemanagementapp.Employee employee);
}

// Staff login request model
class StaffLoginRequest {
    private String username;
    private String password;

    public StaffLoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
