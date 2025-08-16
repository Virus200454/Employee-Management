package com.example.employeemanagementapp.utils;

public class Constants {
    // API Endpoints
    public static final String BASE_URL = "http://10.224.41.11/comp2000";
    
    // Request Status
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_APPROVED = "approved";
    public static final String STATUS_DENIED = "denied";
    
    // User Roles
    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_LIBRARIAN = "librarian";
    public static final String ROLE_ASSISTANT = "assistant";
    public static final String ROLE_MANAGER = "manager";
    public static final String ROLE_STUDENT_ASSISTANT = "student_assistant";
    public static final String ROLE_STUDENT = "student";
    
    // Member Status
    public static final String MEMBER_STATUS_ACTIVE = "active";
    public static final String MEMBER_STATUS_SUSPENDED = "suspended";
    public static final String MEMBER_STATUS_EXPIRED = "expired";
    
    // Book Categories
    public static final String[] BOOK_CATEGORIES = {
        "Fiction",
        "Non-Fiction",
        "Science Fiction",
        "Mystery",
        "Romance",
        "Biography",
        "History",
        "Science",
        "Technology",
        "Philosophy",
        "Religion",
        "Children",
        "Young Adult",
        "Reference",
        "Other"
    };
    
    // Intent Extras
    public static final String EXTRA_MEMBER_ID = "member_id";
    public static final String EXTRA_BOOK_ID = "book_id";
    public static final String EXTRA_REQUEST_ID = "request_id";
    public static final String EXTRA_MEMBER = "member";
    public static final String EXTRA_BOOK = "book";
    public static final String EXTRA_REQUEST = "request";
    public static final String EXTRA_USERNAME = "username";
    
    // Fragment Tags
    public static final String FRAGMENT_MEMBER_LIST = "member_list";
    public static final String FRAGMENT_ADD_MEMBER = "add_member";
    public static final String FRAGMENT_EDIT_MEMBER = "edit_member";
    public static final String FRAGMENT_BOOK_LIST = "book_list";
    public static final String FRAGMENT_ADD_BOOK = "add_book";
    public static final String FRAGMENT_EDIT_BOOK = "edit_book";
    public static final String FRAGMENT_REQUEST_LIST = "request_list";
    public static final String FRAGMENT_SETTINGS = "settings";
    
    // Notification IDs
    public static final int NOTIFICATION_NEW_REQUEST = 1001;
    public static final int NOTIFICATION_REQUEST_RESPONSE = 1002;
    public static final int NOTIFICATION_GENERAL = 1003;
    
    // Database
    public static final String DATABASE_NAME = "LibraryDB";
    public static final int DATABASE_VERSION = 2;
    
    // Shared Preferences
    public static final String PREF_NAME = "LibraryStaffPrefs";
    
    // Validation
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MAX_TITLE_LENGTH = 200;
    public static final int MAX_AUTHOR_LENGTH = 100;
    public static final int MAX_ISBN_LENGTH = 13;
    
    // UI
    public static final int REQUEST_CODE_ADD_MEMBER = 1001;
    public static final int REQUEST_CODE_EDIT_MEMBER = 1002;
    public static final int REQUEST_CODE_ADD_BOOK = 1003;
    public static final int REQUEST_CODE_EDIT_BOOK = 1004;
    public static final int REQUEST_CODE_SETTINGS = 1005;
} 