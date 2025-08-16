package com.example.employeemanagementapp;

// DatabaseHelper.java
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

import com.example.employeemanagementapp.utils.Constants;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "LibraryDB";
    public static final String TABLE_USERS = "users";
    public static final String TABLE_BOOKS = "books";
    public static final String TABLE_BOOK_REQUESTS = "book_requests";
    public static final String TABLE_MEMBERS = "members";
    public static final String TABLE_ISSUED_BOOKS = "issued_books";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, 5);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Users table for staff authentication
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT, password TEXT, role TEXT, name TEXT, email TEXT)");
        
        // Books table
        db.execSQL("CREATE TABLE " + TABLE_BOOKS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "author TEXT NOT NULL, " +
                "isbn TEXT UNIQUE, " +
                "category TEXT, " +
                "publication_year INTEGER, " +
                "total_copies INTEGER DEFAULT 1, " +
                "available_copies INTEGER DEFAULT 1, " +
                "created_date DATETIME DEFAULT CURRENT_TIMESTAMP)");
        
        // Book requests table
        db.execSQL("CREATE TABLE " + TABLE_BOOK_REQUESTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "member_id INTEGER, " +
                "book_id INTEGER, " +
                "request_date DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "status TEXT DEFAULT 'pending', " +
                "staff_id INTEGER, " +
                "response_date DATETIME, " +
                "FOREIGN KEY (book_id) REFERENCES books(id))");
        
        // Members table for local member management
        db.execSQL("CREATE TABLE " + TABLE_MEMBERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE NOT NULL, " +
                "firstname TEXT NOT NULL, " +
                "lastname TEXT NOT NULL, " +
                "email TEXT NOT NULL, " +
                "contact TEXT, " +
                "membership_end_date TEXT NOT NULL, " +
                "created_date DATETIME DEFAULT CURRENT_TIMESTAMP)");
        
        // Issued books table for local book issuance management
        db.execSQL("CREATE TABLE " + TABLE_ISSUED_BOOKS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT NOT NULL, " +
                "book_title TEXT NOT NULL, " +
                "issue_date TEXT NOT NULL, " +
                "return_date TEXT NOT NULL, " +
                "created_date DATETIME DEFAULT CURRENT_TIMESTAMP)");
        
        // Add test users and members after creating tables
        addTestUsers(db);
        addSampleMembers(db);
        addSampleIssuedBooks(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Add new tables for library management
            db.execSQL("CREATE TABLE " + TABLE_BOOKS + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "title TEXT NOT NULL, " +
                    "author TEXT NOT NULL, " +
                    "isbn TEXT UNIQUE, " +
                    "category TEXT, " +
                    "publication_year INTEGER, " +
                    "total_copies INTEGER DEFAULT 1, " +
                    "available_copies INTEGER DEFAULT 1, " +
                    "created_date DATETIME DEFAULT CURRENT_TIMESTAMP)");
            
            db.execSQL("CREATE TABLE " + TABLE_BOOK_REQUESTS + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "member_id INTEGER, " +
                    "book_id INTEGER, " +
                    "request_date DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                    "status TEXT DEFAULT 'pending', " +
                    "staff_id INTEGER, " +
                    "response_date DATETIME, " +
                    "FOREIGN KEY (book_id) REFERENCES books(id))");
            
            // Add test users if they don't exist
            if (!hasTestUsers()) {
                addTestUsers(db);
            }
        }
        
        if (oldVersion < 3) {
            // Add name and email columns to users table
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN name TEXT");
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN email TEXT");
        }
        
        if (oldVersion < 4) {
            // Add members table for local member management
            db.execSQL("CREATE TABLE " + TABLE_MEMBERS + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT UNIQUE NOT NULL, " +
                    "firstname TEXT NOT NULL, " +
                    "lastname TEXT NOT NULL, " +
                    "email TEXT NOT NULL, " +
                    "contact TEXT, " +
                    "membership_end_date TEXT NOT NULL, " +
                    "created_date DATETIME DEFAULT CURRENT_TIMESTAMP)");
            
            // Add sample members directly without checking
            addSampleMembers(db);
        }
        
        if (oldVersion < 5) {
            // Add issued books table for local book issuance management
            db.execSQL("CREATE TABLE " + TABLE_ISSUED_BOOKS + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT NOT NULL, " +
                    "book_title TEXT NOT NULL, " +
                    "issue_date TEXT NOT NULL, " +
                    "return_date TEXT NOT NULL, " +
                    "created_date DATETIME DEFAULT CURRENT_TIMESTAMP)");
            
            // Add sample issued books directly without checking
            addSampleIssuedBooks(db);
        }
    }

    // Add test users to the database
    private void addTestUsers(SQLiteDatabase db) {
        // Test user 1: Admin
        ContentValues adminUser = new ContentValues();
        adminUser.put("username", "admin");
        adminUser.put("password", "admin123");
        adminUser.put("role", Constants.ROLE_ADMIN);
        db.insert(TABLE_USERS, null, adminUser);

        // Test user 2: Librarian
        ContentValues librarianUser = new ContentValues();
        librarianUser.put("username", "librarian");
        librarianUser.put("password", "lib123");
        librarianUser.put("role", Constants.ROLE_LIBRARIAN);
        db.insert(TABLE_USERS, null, librarianUser);

        // Test user 3: Assistant
        ContentValues assistantUser = new ContentValues();
        assistantUser.put("username", "assistant");
        assistantUser.put("password", "assist123");
        assistantUser.put("role", Constants.ROLE_ASSISTANT);
        db.insert(TABLE_USERS, null, assistantUser);

        // Test user 4: Manager
        ContentValues managerUser = new ContentValues();
        managerUser.put("username", "manager");
        managerUser.put("password", "manager123");
        managerUser.put("role", Constants.ROLE_MANAGER);
        db.insert(TABLE_USERS, null, managerUser);

        // Test user 5: Student Assistant
        ContentValues studentAssistantUser = new ContentValues();
        studentAssistantUser.put("username", "student_assistant");
        studentAssistantUser.put("password", "student123");
        studentAssistantUser.put("role", Constants.ROLE_STUDENT_ASSISTANT);
        db.insert(TABLE_USERS, null, studentAssistantUser);
        
        // Test user 6: Student (can request books)
        ContentValues studentUser = new ContentValues();
        studentUser.put("username", "student1");
        studentUser.put("password", "student123");
        studentUser.put("role", Constants.ROLE_STUDENT);
        db.insert(TABLE_USERS, null, studentUser);
        
        // Test user 7: Another Student
        ContentValues studentUser2 = new ContentValues();
        studentUser2.put("username", "student2");
        studentUser2.put("password", "student123");
        studentUser2.put("role", Constants.ROLE_STUDENT);
        db.insert(TABLE_USERS, null, studentUser2);
        
        // Test user 8: Another Student
        ContentValues studentUser3 = new ContentValues();
        studentUser3.put("username", "student3");
        studentUser3.put("password", "student123");
        studentUser3.put("role", Constants.ROLE_STUDENT);
        db.insert(TABLE_USERS, null, studentUser3);
    }
    
    // Add sample members to the database
    private void addSampleMembers(SQLiteDatabase db) {
        // Check if members already exist to avoid duplicates
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_MEMBERS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        
        // Only add if no members exist
        if (count == 0) {
            // Sample member 1
            ContentValues member1 = new ContentValues();
            member1.put("username", "john_doe");
            member1.put("firstname", "John");
            member1.put("lastname", "Doe");
            member1.put("email", "john.doe@email.com");
            member1.put("contact", "+1234567890");
            member1.put("membership_end_date", "2025-12-31");
            db.insert(TABLE_MEMBERS, null, member1);

            // Sample member 2
            ContentValues member2 = new ContentValues();
            member2.put("username", "jane_smith");
            member2.put("firstname", "Jane");
            member2.put("lastname", "Smith");
            member2.put("email", "jane.smith@email.com");
            member2.put("contact", "+1234567891");
            member2.put("membership_end_date", "2025-06-30");
            db.insert(TABLE_MEMBERS, null, member2);

            // Sample member 3
            ContentValues member3 = new ContentValues();
            member3.put("username", "mike_johnson");
            member3.put("firstname", "Mike");
            member3.put("lastname", "Johnson");
            member3.put("email", "mike.johnson@email.com");
            member3.put("contact", "+1234567892");
            member3.put("membership_end_date", "2024-12-31");
            db.insert(TABLE_MEMBERS, null, member3);

            // Sample member 4
            ContentValues member4 = new ContentValues();
            member4.put("username", "sarah_wilson");
            member4.put("firstname", "Sarah");
            member4.put("lastname", "Wilson");
            member4.put("email", "sarah.wilson@email.com");
            member4.put("contact", "+1234567893");
            member4.put("membership_end_date", "2025-09-15");
            db.insert(TABLE_MEMBERS, null, member4);

            // Sample member 5
            ContentValues member5 = new ContentValues();
            member5.put("username", "david_brown");
            member5.put("firstname", "David");
            member5.put("lastname", "Brown");
            member5.put("email", "david.brown@email.com");
            member5.put("contact", "+1234567894");
            member5.put("membership_end_date", "2025-03-20");
            db.insert(TABLE_MEMBERS, null, member5);
        }
    }
    
    // Add sample issued books to the database
    private void addSampleIssuedBooks(SQLiteDatabase db) {
        // Check if issued books already exist to avoid duplicates
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_ISSUED_BOOKS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        
        // Only add if no issued books exist
        if (count == 0) {
            // Sample issued book 1
            ContentValues book1 = new ContentValues();
            book1.put("username", "john_doe");
            book1.put("book_title", "The Great Gatsby");
            book1.put("issue_date", "2024-01-15");
            book1.put("return_date", "2024-02-15");
            db.insert(TABLE_ISSUED_BOOKS, null, book1);

            // Sample issued book 2
            ContentValues book2 = new ContentValues();
            book2.put("username", "jane_smith");
            book2.put("book_title", "To Kill a Mockingbird");
            book2.put("issue_date", "2024-01-20");
            book2.put("return_date", "2024-02-20");
            db.insert(TABLE_ISSUED_BOOKS, null, book2);

            // Sample issued book 3
            ContentValues book3 = new ContentValues();
            book3.put("username", "mike_johnson");
            book3.put("book_title", "1984");
            book3.put("issue_date", "2024-01-10");
            book3.put("return_date", "2024-02-10");
            db.insert(TABLE_ISSUED_BOOKS, null, book3);

            // Sample issued book 4
            ContentValues book4 = new ContentValues();
            book4.put("username", "sarah_wilson");
            book4.put("book_title", "Pride and Prejudice");
            book4.put("issue_date", "2024-01-25");
            book4.put("return_date", "2024-02-25");
            db.insert(TABLE_ISSUED_BOOKS, null, book4);

            // Sample issued book 5
            ContentValues book5 = new ContentValues();
            book5.put("username", "david_brown");
            book5.put("book_title", "The Catcher in the Rye");
            book5.put("issue_date", "2024-01-05");
            book5.put("return_date", "2024-02-05");
            db.insert(TABLE_ISSUED_BOOKS, null, book5);
        }
    }

    // Method to manually add test users (can be called from activities)
    public void addTestUsersManually() {
        SQLiteDatabase db = this.getWritableDatabase();
        addTestUsers(db);
    }
    
    // Method to update existing user roles to new constants
    public void updateUserRoles() {
        SQLiteDatabase db = this.getWritableDatabase();
        
        // Update admin user
        ContentValues adminUpdate = new ContentValues();
        adminUpdate.put("role", Constants.ROLE_ADMIN);
        db.update(TABLE_USERS, adminUpdate, "username = ?", new String[]{"admin"});
        
        // Update librarian user
        ContentValues librarianUpdate = new ContentValues();
        librarianUpdate.put("role", Constants.ROLE_LIBRARIAN);
        db.update(TABLE_USERS, librarianUpdate, "username = ?", new String[]{"librarian"});
        
        // Update assistant user
        ContentValues assistantUpdate = new ContentValues();
        assistantUpdate.put("role", Constants.ROLE_ASSISTANT);
        db.update(TABLE_USERS, assistantUpdate, "username = ?", new String[]{"assistant"});
        
        // Update manager user
        ContentValues managerUpdate = new ContentValues();
        managerUpdate.put("role", Constants.ROLE_MANAGER);
        db.update(TABLE_USERS, managerUpdate, "username = ?", new String[]{"manager"});
        
        // Update student assistant user
        ContentValues studentAssistantUpdate = new ContentValues();
        studentAssistantUpdate.put("role", Constants.ROLE_STUDENT_ASSISTANT);
        db.update(TABLE_USERS, studentAssistantUpdate, "username = ?", new String[]{"student_assistant"});
        
        // Update student users
        ContentValues studentUpdate = new ContentValues();
        studentUpdate.put("role", Constants.ROLE_STUDENT);
        db.update(TABLE_USERS, studentUpdate, "username IN (?, ?, ?)", new String[]{"student1", "student2", "student3"});
    }

    // User authentication methods
    public boolean insertUser(String username, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("username", username);
        contentValues.put("password", password);
        contentValues.put("role", role);
        long result = db.insert(TABLE_USERS, null, contentValues);
        return result != -1;
    }
    
    // Overloaded method to insert user with name and email
    public boolean insertUser(String username, String password, String role, String name, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("username", username);
        contentValues.put("password", password);
        contentValues.put("role", role);
        contentValues.put("name", name);
        contentValues.put("email", email);
        long result = db.insert(TABLE_USERS, null, contentValues);
        return result != -1;
    }

    // Method to check if test users exist
    public boolean hasTestUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count > 0;
    }
    
    // Method to check if sample members exist
    public boolean hasSampleMembers() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_MEMBERS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count > 0;
    }
    
    // Method to check if sample issued books exist
    public boolean hasSampleIssuedBooks() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_ISSUED_BOOKS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count > 0;
    }
    
    // Method to get all users for debugging
    public List<String> getAllUsers() {
        List<String> users = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT username, role FROM " + TABLE_USERS, null);
        
        if (cursor.moveToFirst()) {
            do {
                String username = cursor.getString(0);
                String role = cursor.getString(1);
                users.add(username + " (" + role + ")");
            } while (cursor.moveToNext());
        }
        cursor.close();
        return users;
    }

    // Book management methods
    public long insertBook(Book book) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("title", book.getTitle());
        contentValues.put("author", book.getAuthor());
        contentValues.put("isbn", book.getIsbn());
        contentValues.put("category", book.getCategory());
        contentValues.put("publication_year", book.getPublicationYear());
        contentValues.put("total_copies", book.getTotalCopies());
        contentValues.put("available_copies", book.getAvailableCopies());
        return db.insert(TABLE_BOOKS, null, contentValues);
    }

    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BOOKS + " ORDER BY title", null);
        
        if (cursor.moveToFirst()) {
            do {
                Book book = new Book();
                book.setId(cursor.getInt(0));
                book.setTitle(cursor.getString(1));
                book.setAuthor(cursor.getString(2));
                book.setIsbn(cursor.getString(3));
                book.setCategory(cursor.getString(4));
                book.setPublicationYear(cursor.getInt(5));
                book.setTotalCopies(cursor.getInt(6));
                book.setAvailableCopies(cursor.getInt(7));
                book.setCreatedDate(cursor.getString(8));
                books.add(book);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return books;
    }

    public Book getBookById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BOOKS + " WHERE id = ?", new String[]{String.valueOf(id)});
        
        if (cursor.moveToFirst()) {
            Book book = new Book();
            book.setId(cursor.getInt(0));
            book.setTitle(cursor.getString(1));
            book.setAuthor(cursor.getString(2));
            book.setIsbn(cursor.getString(3));
            book.setCategory(cursor.getString(4));
            book.setPublicationYear(cursor.getInt(5));
            book.setTotalCopies(cursor.getInt(6));
            book.setAvailableCopies(cursor.getInt(7));
            book.setCreatedDate(cursor.getString(8));
            cursor.close();
            return book;
        }
        cursor.close();
        return null;
    }

    public boolean updateBook(Book book) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("title", book.getTitle());
        contentValues.put("author", book.getAuthor());
        contentValues.put("isbn", book.getIsbn());
        contentValues.put("category", book.getCategory());
        contentValues.put("publication_year", book.getPublicationYear());
        contentValues.put("total_copies", book.getTotalCopies());
        contentValues.put("available_copies", book.getAvailableCopies());
        
        int result = db.update(TABLE_BOOKS, contentValues, "id = ?", new String[]{String.valueOf(book.getId())});
        return result > 0;
    }

    public boolean deleteBook(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_BOOKS, "id = ?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    // Book request management methods
    public long insertBookRequest(BookRequest request) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("member_id", request.getMemberId());
        contentValues.put("book_id", request.getBookId());
        contentValues.put("status", request.getStatus());
        return db.insert(TABLE_BOOK_REQUESTS, null, contentValues);
    }

    public List<BookRequest> getAllBookRequests() {
        List<BookRequest> requests = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BOOK_REQUESTS + " ORDER BY request_date DESC", null);
        
        if (cursor.moveToFirst()) {
            do {
                BookRequest request = new BookRequest();
                request.setId(cursor.getInt(0));
                request.setMemberId(cursor.getInt(1));
                request.setBookId(cursor.getInt(2));
                request.setRequestDate(cursor.getString(3));
                request.setStatus(cursor.getString(4));
                request.setStaffId(cursor.getInt(5));
                request.setResponseDate(cursor.getString(6));
                requests.add(request);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return requests;
    }

    public boolean updateBookRequestStatus(int requestId, String status, int staffId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("status", status);
        contentValues.put("staff_id", staffId);
        contentValues.put("response_date", "CURRENT_TIMESTAMP");
        
        int result = db.update(TABLE_BOOK_REQUESTS, contentValues, "id = ?", new String[]{String.valueOf(requestId)});
        return result > 0;
    }
    
    // Method to search books
    public List<Book> searchBooks(String query) {
        List<Book> books = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String searchQuery = "SELECT * FROM " + TABLE_BOOKS + 
                           " WHERE title LIKE ? OR author LIKE ? OR isbn LIKE ? OR category LIKE ?" +
                           " ORDER BY title";
        
        String[] searchArgs = {"%" + query + "%", "%" + query + "%", "%" + query + "%", "%" + query + "%"};
        Cursor cursor = db.rawQuery(searchQuery, searchArgs);
        
        if (cursor.moveToFirst()) {
            do {
                Book book = new Book();
                book.setId(cursor.getInt(0));
                book.setTitle(cursor.getString(1));
                book.setAuthor(cursor.getString(2));
                book.setIsbn(cursor.getString(3));
                book.setCategory(cursor.getString(4));
                book.setPublicationYear(cursor.getInt(5));
                book.setTotalCopies(cursor.getInt(6));
                book.setAvailableCopies(cursor.getInt(7));
                book.setCreatedDate(cursor.getString(8));
                books.add(book);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return books;
    }
    
    // Method to get book requests by status
    public List<BookRequest> getBookRequestsByStatus(String status) {
        List<BookRequest> requests = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_BOOK_REQUESTS;
        String[] args = null;
        
        if (!"all".equals(status)) {
            query += " WHERE status = ?";
            args = new String[]{status};
        }
        
        query += " ORDER BY request_date DESC";
        
        Cursor cursor = db.rawQuery(query, args);
        
        if (cursor.moveToFirst()) {
            do {
                BookRequest request = new BookRequest();
                request.setId(cursor.getInt(0));
                request.setMemberId(cursor.getInt(1));
                request.setBookId(cursor.getInt(2));
                request.setRequestDate(cursor.getString(3));
                request.setStatus(cursor.getString(4));
                request.setStaffId(cursor.getInt(5));
                request.setResponseDate(cursor.getString(6));
                requests.add(request);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return requests;
    }
    
    // Method to get book request count by status
    public int getBookRequestCountByStatus(String status) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT COUNT(*) FROM " + TABLE_BOOK_REQUESTS;
        String[] args = null;
        
        if (!"all".equals(status)) {
            query += " WHERE status = ?";
            args = new String[]{status};
        }
        
        Cursor cursor = db.rawQuery(query, args);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
    
    // Method to get pending book requests for notifications
    public List<BookRequest> getPendingBookRequests() {
        return getBookRequestsByStatus("pending");
    }
    
    // Method to get recent book requests (last 24 hours)
    public List<BookRequest> getRecentBookRequests() {
        List<BookRequest> requests = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_BOOK_REQUESTS + 
                      " WHERE request_date >= datetime('now', '-1 day')" +
                      " ORDER BY request_date DESC";
        
        Cursor cursor = db.rawQuery(query, null);
        
        if (cursor.moveToFirst()) {
            do {
                BookRequest request = new BookRequest();
                request.setId(cursor.getInt(0));
                request.setMemberId(cursor.getInt(1));
                request.setBookId(cursor.getInt(2));
                request.setRequestDate(cursor.getString(3));
                request.setStatus(cursor.getString(4));
                request.setStaffId(cursor.getInt(5));
                request.setResponseDate(cursor.getString(6));
                requests.add(request);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return requests;
    }
    
    // Member management methods
    public long insertMember(ApiMember member) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("username", member.getUsername());
        contentValues.put("firstname", member.getFirstname());
        contentValues.put("lastname", member.getLastname());
        contentValues.put("email", member.getEmail());
        contentValues.put("contact", member.getContact());
        contentValues.put("membership_end_date", member.getMembershipEndDate());
        return db.insert(TABLE_MEMBERS, null, contentValues);
    }

    public List<ApiMember> getAllMembers() {
        List<ApiMember> members = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_MEMBERS + " ORDER BY firstname, lastname", null);
        
        if (cursor.moveToFirst()) {
            do {
                ApiMember member = new ApiMember();
                member.setUsername(cursor.getString(1));
                member.setFirstname(cursor.getString(2));
                member.setLastname(cursor.getString(3));
                member.setEmail(cursor.getString(4));
                member.setContact(cursor.getString(5));
                member.setMembershipEndDate(cursor.getString(6));
                members.add(member);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return members;
    }

    public ApiMember getMemberByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_MEMBERS + " WHERE username = ?", new String[]{username});
        
        if (cursor.moveToFirst()) {
            ApiMember member = new ApiMember();
            member.setUsername(cursor.getString(1));
            member.setFirstname(cursor.getString(2));
            member.setLastname(cursor.getString(3));
            member.setEmail(cursor.getString(4));
            member.setContact(cursor.getString(5));
            member.setMembershipEndDate(cursor.getString(6));
            cursor.close();
            return member;
        }
        cursor.close();
        return null;
    }

    public boolean updateMember(ApiMember member) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("firstname", member.getFirstname());
        contentValues.put("lastname", member.getLastname());
        contentValues.put("email", member.getEmail());
        contentValues.put("contact", member.getContact());
        contentValues.put("membership_end_date", member.getMembershipEndDate());
        
        int result = db.update(TABLE_MEMBERS, contentValues, "username = ?", new String[]{member.getUsername()});
        return result > 0;
    }

    public boolean deleteMember(String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_MEMBERS, "username = ?", new String[]{username});
        return result > 0;
    }
    
    // Method to search members
    public List<ApiMember> searchMembers(String query) {
        List<ApiMember> members = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String searchQuery = "SELECT * FROM " + TABLE_MEMBERS + 
                           " WHERE username LIKE ? OR firstname LIKE ? OR lastname LIKE ? OR email LIKE ?" +
                           " ORDER BY firstname, lastname";
        
        String[] searchArgs = {"%" + query + "%", "%" + query + "%", "%" + query + "%", "%" + query + "%"};
        Cursor cursor = db.rawQuery(searchQuery, searchArgs);
        
        if (cursor.moveToFirst()) {
            do {
                ApiMember member = new ApiMember();
                member.setUsername(cursor.getString(1));
                member.setFirstname(cursor.getString(2));
                member.setLastname(cursor.getString(3));
                member.setEmail(cursor.getString(4));
                member.setContact(cursor.getString(5));
                member.setMembershipEndDate(cursor.getString(6));
                members.add(member);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return members;
    }
    
    // Issued book management methods
    public long insertIssuedBook(ApiBook book) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("username", book.getUsername());
        contentValues.put("book_title", book.getBookTitle());
        contentValues.put("issue_date", book.getIssueDate());
        contentValues.put("return_date", book.getReturnDate());
        return db.insert(TABLE_ISSUED_BOOKS, null, contentValues);
    }

    public List<ApiBook> getIssuedBooksByUsername(String username) {
        List<ApiBook> books = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ISSUED_BOOKS + " WHERE username = ? ORDER BY issue_date DESC", new String[]{username});
        
        if (cursor.moveToFirst()) {
            do {
                ApiBook book = new ApiBook();
                book.setId(cursor.getInt(0));
                book.setUsername(cursor.getString(1));
                book.setBookTitle(cursor.getString(2));
                book.setIssueDate(cursor.getString(3));
                book.setReturnDate(cursor.getString(4));
                books.add(book);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return books;
    }

    public boolean deleteIssuedBook(int bookId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_ISSUED_BOOKS, "id = ?", new String[]{String.valueOf(bookId)});
        return result > 0;
    }
    
    public boolean deleteIssuedBook(String username, String bookTitle) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_ISSUED_BOOKS, "username = ? AND book_title = ?", new String[]{username, bookTitle});
        return result > 0;
    }
}