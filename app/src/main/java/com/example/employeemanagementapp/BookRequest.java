package com.example.employeemanagementapp;

import com.google.gson.annotations.SerializedName;

public class BookRequest {
    @SerializedName("id")
    private int id;

    @SerializedName("memberId")
    private int memberId;

    @SerializedName("bookId")
    private int bookId;

    @SerializedName("requestDate")
    private String requestDate;

    @SerializedName("status")
    private String status; // pending, approved, denied

    @SerializedName("staffId")
    private int staffId;

    @SerializedName("responseDate")
    private String responseDate;

    // Additional fields for display purposes
    private String memberName;
    private String bookTitle;
    private String staffName;

    // Constructors
    public BookRequest() {}

    public BookRequest(int memberId, int bookId) {
        this.memberId = memberId;
        this.bookId = bookId;
        this.status = "pending";
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public String getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(String requestDate) {
        this.requestDate = requestDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public String getResponseDate() {
        return responseDate;
    }

    public void setResponseDate(String responseDate) {
        this.responseDate = responseDate;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public boolean isPending() {
        return "pending".equals(status);
    }

    public boolean isApproved() {
        return "approved".equals(status);
    }

    public boolean isDenied() {
        return "denied".equals(status);
    }

    @Override
    public String toString() {
        return "Request #" + id + " - " + memberName + " requests " + bookTitle + " (" + status + ")";
    }
} 