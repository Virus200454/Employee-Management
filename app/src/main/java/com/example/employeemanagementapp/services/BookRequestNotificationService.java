package com.example.employeemanagementapp.services;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;

import com.example.employeemanagementapp.BookRequest;
import com.example.employeemanagementapp.DatabaseHelper;
import com.example.employeemanagementapp.utils.NotificationHelper;
import com.example.employeemanagementapp.utils.SharedPreferencesManager;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Background service for handling book request notifications
 * Checks for new requests periodically and sends notifications
 */
public class BookRequestNotificationService extends Service {
    
    private static final String TAG = "BookRequestNotificationService";
    private static final long CHECK_INTERVAL = 30; // Check every 30 minutes
    
    private ScheduledExecutorService scheduler;
    private Handler mainHandler;
    private DatabaseHelper databaseHelper;
    private NotificationHelper notificationHelper;
    private SharedPreferencesManager prefsManager;
    
    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Service created");
        
        scheduler = Executors.newScheduledThreadPool(1);
        mainHandler = new Handler(Looper.getMainLooper());
        databaseHelper = new DatabaseHelper(this);
        notificationHelper = new NotificationHelper(this);
        prefsManager = new SharedPreferencesManager(this);
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "Service started");
        
        // Start periodic checking for new requests
        startPeriodicCheck();
        
        // Return START_STICKY to restart service if killed
        return START_STICKY;
    }
    
    private void startPeriodicCheck() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                checkForNewRequests();
            } catch (Exception e) {
                Log.e(TAG, "Error checking for new requests", e);
            }
        }, 0, CHECK_INTERVAL, TimeUnit.MINUTES);
    }
    
    private void checkForNewRequests() {
        // Only check if notifications are enabled
        if (!prefsManager.areNotificationsEnabled() || !prefsManager.areNewRequestNotificationsEnabled()) {
            return;
        }
        
        // Get pending requests from database
        List<BookRequest> pendingRequests = databaseHelper.getPendingBookRequests();
        
        if (pendingRequests != null && !pendingRequests.isEmpty()) {
            // Show notification on main thread
            mainHandler.post(() -> {
                notificationHelper.showPendingRequestsNotification(pendingRequests.size());
                Log.d(TAG, "Showing notification for " + pendingRequests.size() + " pending requests");
            });
        }
    }
    
    /**
     * Manually trigger a check for new requests
     */
    public void triggerCheck() {
        scheduler.schedule(() -> {
            try {
                checkForNewRequests();
            } catch (Exception e) {
                Log.e(TAG, "Error in manual check", e);
            }
        }, 0, TimeUnit.SECONDS);
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "Service destroyed");
        
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
        }
    }
    
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
} 