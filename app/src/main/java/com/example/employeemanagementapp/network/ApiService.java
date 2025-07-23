package com.example.employeemanagementapp.network;

import com.example.employeemanagementapp.ApiMember;
import com.example.employeemanagementapp.ApiBook;
import com.example.employeemanagementapp.BookRequest;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {
    // COMP2000 Library Management API - Members Endpoints
    @GET("members")
    Call<List<ApiMember>> getMembers();

    @GET("members/{username}")
    Call<ApiMember> getMemberByUsername(@Path("username") String username);

    @POST("members")
    Call<ApiResponse> createMember(@Body ApiMember member);

    @PUT("members/{username}")
    Call<ApiResponse> updateMember(@Path("username") String username, @Body ApiMember member);

    @DELETE("members/{username}")
    Call<ApiResponse> deleteMember(@Path("username") String username);

    // COMP2000 Library Management API - Books Issued Endpoints
    @GET("books/{username}")
    Call<List<ApiBook>> getBooksByUsername(@Path("username") String username);

    @POST("books")
    Call<ApiResponse> issueBook(@Body ApiBook book);

    @DELETE("books")
    Call<ApiResponse> returnBook(@Body ApiBook book);

    // Legacy endpoints for backward compatibility
    @GET("/book-requests")
    Call<List<BookRequest>> getBookRequests();

    @POST("/book-requests/add")
    Call<Void> createBookRequest(@Body BookRequest request);

    @PUT("/book-requests/{id}/status")
    Call<Void> updateBookRequestStatus(@Path("id") int id, @Body BookRequest request);

    // Staff authentication
    @POST("/staff/login")
    Call<Void> staffLogin(@Body StaffLoginRequest loginRequest);

    // Legacy employee endpoints (DEPRECATED - keeping for compatibility)
    /**
     * @deprecated Use member endpoints instead. Employee management has been replaced with library member management.
     */
    @Deprecated
    @GET("/employees")
    Call<List<com.example.employeemanagementapp.Employee>> getEmployees();

    /**
     * @deprecated Use member endpoints instead. Employee management has been replaced with library member management.
     */
    @Deprecated
    @POST("/employees/add")
    Call<Void> createEmployee(@Body com.example.employeemanagementapp.Employee employee);

    /**
     * @deprecated Use member endpoints instead. Employee management has been replaced with library member management.
     */
    @Deprecated
    @DELETE("/employees/delete/{id}")
    Call<Void> deleteEmployee(@Path("id") int id);

    /**
     * @deprecated Use member endpoints instead. Employee management has been replaced with library member management.
     */
    @Deprecated
    @GET("/employees/get/{id}")
    Call<com.example.employeemanagementapp.Employee> getEmployeeById(@Path("id") int id);

    /**
     * @deprecated Use member endpoints instead. Employee management has been replaced with library member management.
     */
    @Deprecated
    @PUT("/employees/edit/{id}")
    Call<Void> updateEmployee(@Path("id") int id, @Body com.example.employeemanagementapp.Employee employee);
}
