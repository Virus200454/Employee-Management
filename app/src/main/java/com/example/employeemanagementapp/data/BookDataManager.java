package com.example.employeemanagementapp.data;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;

import com.example.employeemanagementapp.Book;
import com.example.employeemanagementapp.BookRequest;
import com.example.employeemanagementapp.DatabaseHelper;
import com.example.employeemanagementapp.network.ApiService;
import com.example.employeemanagementapp.network.RetrofitClient;
import com.example.employeemanagementapp.utils.ErrorHandler;
import com.example.employeemanagementapp.utils.NetworkUtils;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookDataManager {
    private static final String TAG = "BookDataManager";
    
    private Context context;
    private DatabaseHelper databaseHelper;
    private ApiService apiService;
    private boolean isOnline;
    
    public interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String error);
        void onOfflineData(T data);
    }
    
    public BookDataManager(Context context) {
        this.context = context;
        this.databaseHelper = new DatabaseHelper(context);
        this.apiService = RetrofitClient.getApiService();
        this.isOnline = NetworkUtils.isNetworkAvailable(context);
    }
    
    private void updateNetworkStatus() {
        this.isOnline = NetworkUtils.isNetworkAvailable(context);
    }
    
    // Book Management Methods
    
    public void getAllBooks(DataCallback<List<Book>> callback) {
        updateNetworkStatus();
        // COMP2000 API doesn't have book management endpoints, use local data
        List<Book> localBooks = getLocalBooks();
        if (!localBooks.isEmpty()) {
            callback.onOfflineData(localBooks);
        } else {
            // No local data, provide fake data
            callback.onOfflineData(getFakeBooks());
        }
    }
    
    public void searchBooks(String query, DataCallback<List<Book>> callback) {
        updateNetworkStatus();
        // COMP2000 API doesn't have book search endpoints, use local search
        List<Book> localResults = databaseHelper.searchBooks(query);
        if (!localResults.isEmpty()) {
            callback.onOfflineData(localResults);
        } else {
            callback.onOfflineData(searchFakeBooks(query));
        }
    }
    
    public void addBook(Book book, DataCallback<Boolean> callback) {
        updateNetworkStatus();
        // COMP2000 API doesn't have book management endpoints, save locally only
        long result = databaseHelper.insertBook(book);
        if (result != -1) {
            callback.onOfflineData(true);
        } else {
            callback.onError("Failed to save book");
        }
    }
    
    public void updateBook(Book book, DataCallback<Boolean> callback) {
        updateNetworkStatus();
        // COMP2000 API doesn't have book management endpoints, update locally only
        boolean success = databaseHelper.updateBook(book);
        if (success) {
            callback.onOfflineData(true);
        } else {
            callback.onError("Failed to update book");
        }
    }
    
    public void deleteBook(int bookId, DataCallback<Boolean> callback) {
        updateNetworkStatus();
        // COMP2000 API doesn't have book management endpoints, delete locally only
        boolean success = databaseHelper.deleteBook(bookId);
        if (success) {
            callback.onOfflineData(true);
        } else {
            callback.onError("Failed to delete book");
        }
    }
    
    // Book Request Management Methods
    
    public void getAllBookRequests(DataCallback<List<BookRequest>> callback) {
        updateNetworkStatus();
        if (isOnline) {
            apiService.getBookRequests().enqueue(new Callback<List<BookRequest>>() {
                @Override
                public void onResponse(Call<List<BookRequest>> call, Response<List<BookRequest>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        // Save to local database
                        saveRequestsToLocal(response.body());
                        callback.onSuccess(response.body());
                    } else {
                        // API failed, try local data
                        List<BookRequest> localRequests = getLocalRequests();
                        if (!localRequests.isEmpty()) {
                            callback.onOfflineData(localRequests);
                        } else {
                            callback.onOfflineData(getFakeBookRequests());
                        }
                    }
                }
                
                @Override
                public void onFailure(Call<List<BookRequest>> call, Throwable t) {
                    ErrorHandler.handleError(context, "Loading book requests", t);
                    List<BookRequest> localRequests = getLocalRequests();
                    if (!localRequests.isEmpty()) {
                        callback.onOfflineData(localRequests);
                    } else {
                        callback.onOfflineData(getFakeBookRequests());
                    }
                }
            });
        } else {
            // Offline mode
            List<BookRequest> localRequests = getLocalRequests();
            if (!localRequests.isEmpty()) {
                callback.onOfflineData(localRequests);
            } else {
                callback.onOfflineData(getFakeBookRequests());
            }
        }
    }
    
    public void createBookRequest(BookRequest request, DataCallback<Boolean> callback) {
        updateNetworkStatus();
        if (isOnline) {
            apiService.createBookRequest(request).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        // Also save to local database
                        long result = databaseHelper.insertBookRequest(request);
                        callback.onSuccess(result != -1);
                    } else {
                        // API failed, save locally only
                        long result = databaseHelper.insertBookRequest(request);
                        if (result != -1) {
                            callback.onOfflineData(true);
                        } else {
                            callback.onError("Failed to save request locally");
                        }
                    }
                }
                
                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    ErrorHandler.handleError(context, "Creating book request", t);
                    // Save locally only
                    long result = databaseHelper.insertBookRequest(request);
                    if (result != -1) {
                        callback.onOfflineData(true);
                    } else {
                        callback.onError("Failed to create book request");
                    }
                }
            });
        } else {
            // Offline mode - save locally only
            long result = databaseHelper.insertBookRequest(request);
            if (result != -1) {
                callback.onOfflineData(true);
            } else {
                callback.onError("Failed to create book request");
            }
        }
    }
    
    public void updateBookRequestStatus(int requestId, String status, int staffId, DataCallback<Boolean> callback) {
        updateNetworkStatus();
        if (isOnline) {
            BookRequest request = new BookRequest();
            request.setId(requestId);
            request.setStatus(status);
            request.setStaffId(staffId);
            
            apiService.updateBookRequestStatus(requestId, request).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        // Also update local database
                        boolean success = databaseHelper.updateBookRequestStatus(requestId, status, staffId);
                        callback.onSuccess(success);
                    } else {
                        // API failed, update locally only
                        boolean success = databaseHelper.updateBookRequestStatus(requestId, status, staffId);
                        if (success) {
                            callback.onOfflineData(true);
                        } else {
                            callback.onError("Failed to update request status locally");
                        }
                    }
                }
                
                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    ErrorHandler.handleError(context, "Updating request status", t);
                    // Update locally only
                    boolean success = databaseHelper.updateBookRequestStatus(requestId, status, staffId);
                    if (success) {
                        callback.onOfflineData(true);
                    } else {
                        callback.onError("Failed to update request status");
                    }
                }
            });
        } else {
            // Offline mode - update locally only
            boolean success = databaseHelper.updateBookRequestStatus(requestId, status, staffId);
            if (success) {
                callback.onOfflineData(true);
            } else {
                callback.onError("Failed to update request status");
            }
        }
    }
    
    // Local Database Methods
    
    private List<Book> getLocalBooks() {
        return databaseHelper.getAllBooks();
    }
    
    private List<BookRequest> getLocalRequests() {
        return databaseHelper.getAllBookRequests();
    }
    
    private void saveBooksToLocal(List<Book> books) {
        for (Book book : books) {
            databaseHelper.insertBook(book);
        }
    }
    
    private void saveRequestsToLocal(List<BookRequest> requests) {
        for (BookRequest request : requests) {
            databaseHelper.insertBookRequest(request);
        }
    }
    
    // Fake Data Methods
    
    private List<Book> getFakeBooks() {
        List<Book> fakeBooks = new ArrayList<>();
        
        fakeBooks.add(new Book("The Great Gatsby", "F. Scott Fitzgerald", "978-0743273565", "Fiction", 1925, 3));
        fakeBooks.add(new Book("To Kill a Mockingbird", "Harper Lee", "978-0446310789", "Fiction", 1960, 2));
        fakeBooks.add(new Book("1984", "George Orwell", "978-0451524935", "Fiction", 1949, 4));
        fakeBooks.add(new Book("Pride and Prejudice", "Jane Austen", "978-0141439518", "Romance", 1813, 2));
        fakeBooks.add(new Book("The Hobbit", "J.R.R. Tolkien", "978-0547928241", "Fantasy", 1937, 3));
        fakeBooks.add(new Book("The Catcher in the Rye", "J.D. Salinger", "978-0316769488", "Fiction", 1951, 2));
        fakeBooks.add(new Book("Lord of the Flies", "William Golding", "978-0399501487", "Fiction", 1954, 3));
        fakeBooks.add(new Book("Animal Farm", "George Orwell", "978-0451526342", "Fiction", 1945, 2));
        fakeBooks.add(new Book("The Alchemist", "Paulo Coelho", "978-0062315007", "Fiction", 1988, 3));
        fakeBooks.add(new Book("The Little Prince", "Antoine de Saint-Exupéry", "978-0156013987", "Children's", 1943, 4));
        
        return fakeBooks;
    }
    
    private List<Book> searchFakeBooks(String query) {
        List<Book> allFakeBooks = getFakeBooks();
        List<Book> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        
        for (Book book : allFakeBooks) {
            if (book.getTitle().toLowerCase().contains(lowerQuery) ||
                book.getAuthor().toLowerCase().contains(lowerQuery) ||
                (book.getIsbn() != null && book.getIsbn().toLowerCase().contains(lowerQuery)) ||
                (book.getCategory() != null && book.getCategory().toLowerCase().contains(lowerQuery))) {
                results.add(book);
            }
        }
        
        return results;
    }
    
    private List<BookRequest> getFakeBookRequests() {
        List<BookRequest> fakeRequests = new ArrayList<>();
        
        // Create fake requests for the fake books
        List<Book> fakeBooks = getFakeBooks();
        
        for (int i = 0; i < Math.min(5, fakeBooks.size()); i++) {
            BookRequest request = new BookRequest(i + 1, i + 1);
            request.setId(i + 1);
            request.setMemberId(i + 1);
            request.setBookId(i + 1);
            request.setStatus("pending");
            request.setRequestDate("2024-01-15 10:30:00");
            request.setBookTitle(fakeBooks.get(i).getTitle());
            request.setMemberName("Member " + (i + 1));
            fakeRequests.add(request);
        }
        
        // Add some approved and denied requests
        if (fakeBooks.size() > 5) {
            BookRequest approvedRequest = new BookRequest(6, 6);
            approvedRequest.setId(6);
            approvedRequest.setMemberId(6);
            approvedRequest.setBookId(6);
            approvedRequest.setStatus("approved");
            approvedRequest.setRequestDate("2024-01-14 09:15:00");
            approvedRequest.setResponseDate("2024-01-14 14:30:00");
            approvedRequest.setBookTitle(fakeBooks.get(5).getTitle());
            approvedRequest.setMemberName("Member 6");
            fakeRequests.add(approvedRequest);
            
            BookRequest deniedRequest = new BookRequest(7, 7);
            deniedRequest.setId(7);
            deniedRequest.setMemberId(7);
            deniedRequest.setBookId(7);
            deniedRequest.setStatus("denied");
            deniedRequest.setRequestDate("2024-01-13 16:45:00");
            deniedRequest.setResponseDate("2024-01-14 11:20:00");
            deniedRequest.setBookTitle(fakeBooks.get(6).getTitle());
            deniedRequest.setMemberName("Member 7");
            fakeRequests.add(deniedRequest);
        }
        
        return fakeRequests;
    }
} 