package com.example.employeemanagementapp;

import com.google.gson.annotations.SerializedName;

public class ApiBook {
    @SerializedName("id")
    private int id;

    @SerializedName("username")
    private String username;

    @SerializedName("book_title")
    private String bookTitle;

    @SerializedName("issue_date")
    private String issueDate;

    @SerializedName("return_date")
    private String returnDate;

    // Constructors
    public ApiBook() {}

    public ApiBook(String username, String bookTitle, String issueDate, String returnDate) {
        this.username = username;
        this.bookTitle = bookTitle;
        this.issueDate = issueDate;
        this.returnDate = returnDate;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(String issueDate) {
        this.issueDate = issueDate;
    }

    public String getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(String returnDate) {
        this.returnDate = returnDate;
    }

    @Override
    public String toString() {
        return bookTitle + " - Issued to: " + username;
    }
} 