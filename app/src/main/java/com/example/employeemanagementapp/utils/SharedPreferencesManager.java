package com.example.employeemanagementapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPreferencesManager {
    private static final String PREF_NAME = "LibraryStaffPrefs";
    private static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";
    private static final String KEY_NEW_REQUEST_NOTIFICATIONS = "new_request_notifications";
    private static final String KEY_REQUEST_RESPONSE_NOTIFICATIONS = "request_response_notifications";
    private static final String KEY_STAFF_ID = "staff_id";
    private static final String KEY_STAFF_NAME = "staff_name";
    private static final String KEY_STAFF_ROLE = "staff_role";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    public SharedPreferencesManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    // Notification preferences
    public void setNotificationsEnabled(boolean enabled) {
        editor.putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled);
        editor.apply();
    }

    public boolean areNotificationsEnabled() {
        return sharedPreferences.getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
    }

    public void setNewRequestNotifications(boolean enabled) {
        editor.putBoolean(KEY_NEW_REQUEST_NOTIFICATIONS, enabled);
        editor.apply();
    }

    public boolean areNewRequestNotificationsEnabled() {
        return sharedPreferences.getBoolean(KEY_NEW_REQUEST_NOTIFICATIONS, true);
    }

    public void setRequestResponseNotifications(boolean enabled) {
        editor.putBoolean(KEY_REQUEST_RESPONSE_NOTIFICATIONS, enabled);
        editor.apply();
    }

    public boolean areRequestResponseNotificationsEnabled() {
        return sharedPreferences.getBoolean(KEY_REQUEST_RESPONSE_NOTIFICATIONS, true);
    }

    // Staff session management
    public void setStaffId(int staffId) {
        editor.putInt(KEY_STAFF_ID, staffId);
        editor.apply();
    }

    public int getStaffId() {
        return sharedPreferences.getInt(KEY_STAFF_ID, -1);
    }

    public void setStaffName(String staffName) {
        editor.putString(KEY_STAFF_NAME, staffName);
        editor.apply();
    }

    public String getStaffName() {
        return sharedPreferences.getString(KEY_STAFF_NAME, "");
    }

    public void setStaffRole(String staffRole) {
        editor.putString(KEY_STAFF_ROLE, staffRole);
        editor.apply();
    }

    public String getStaffRole() {
        return sharedPreferences.getString(KEY_STAFF_ROLE, "");
    }

    public void setLoggedIn(boolean loggedIn) {
        editor.putBoolean(KEY_IS_LOGGED_IN, loggedIn);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // Clear all preferences (for logout)
    public void clearAll() {
        editor.clear();
        editor.apply();
    }

    // Save staff session
    public void saveStaffSession(int staffId, String staffName) {
        setStaffId(staffId);
        setStaffName(staffName);
        setLoggedIn(true);
    }
    
    // Save staff session with role
    public void saveStaffSession(int staffId, String staffName, String role) {
        setStaffId(staffId);
        setStaffName(staffName);
        setStaffRole(role);
        setLoggedIn(true);
    }
} 