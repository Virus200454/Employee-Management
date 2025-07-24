package com.example.employeemanagementapp.utils;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

import retrofit2.HttpException;

public class ErrorHandler {
    private static final String TAG = "ErrorHandler";
    
    /**
     * Handle network errors and provide user-friendly messages
     */
    public static String getErrorMessage(Throwable throwable) {
        if (throwable instanceof HttpException) {
            HttpException httpException = (HttpException) throwable;
            int code = httpException.code();
            
            switch (code) {
                case 400:
                    return "Bad request. Please check your input.";
                case 401:
                    return "Unauthorized. Please log in again.";
                case 403:
                    return "Access denied. You don't have permission.";
                case 404:
                    return "Resource not found.";
                case 500:
                    return "Server error. Please try again later.";
                case 502:
                    return "Bad gateway. Server is temporarily unavailable.";
                case 503:
                    return "Service unavailable. Please try again later.";
                default:
                    return "Network error (Code: " + code + ")";
            }
        } else if (throwable instanceof SocketTimeoutException) {
            return "Request timed out. Please check your connection.";
        } else if (throwable instanceof UnknownHostException) {
            return "No internet connection. Please check your network.";
        } else if (throwable instanceof IOException) {
            return "Network error. Please check your connection.";
        } else {
            return "An unexpected error occurred: " + throwable.getMessage();
        }
    }
    
    /**
     * Log error and show toast message
     */
    public static void handleError(Context context, String operation, Throwable throwable) {
        String errorMessage = getErrorMessage(throwable);
        Log.e(TAG, operation + " failed: " + throwable.getMessage(), throwable);
        Toast.makeText(context, operation + " failed: " + errorMessage, Toast.LENGTH_LONG).show();
    }
    
    /**
     * Log error and show toast message with custom message
     */
    public static void handleErrorWithCustomMessage(Context context, String message, Throwable throwable) {
        Log.e(TAG, message + ": " + throwable.getMessage(), throwable);
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }
    
    /**
     * Show offline mode message
     */
    public static void showOfflineMessage(Context context) {
        Toast.makeText(context, "Working in offline mode. Some features may be limited.", Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Show network error message
     */
    public static void showNetworkError(Context context) {
        Toast.makeText(context, "Network error. Please check your connection.", Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Show server error message
     */
    public static void showServerError(Context context) {
        Toast.makeText(context, "Server error. Please try again later.", Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Show timeout error message
     */
    public static void showTimeoutError(Context context) {
        Toast.makeText(context, "Request timed out. Please try again.", Toast.LENGTH_SHORT).show();
    }
} 