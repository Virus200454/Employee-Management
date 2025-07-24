package com.example.employeemanagementapp.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.example.employeemanagementapp.R;
import com.example.employeemanagementapp.StaffDashboardActivity;
import com.example.employeemanagementapp.utils.PermissionHelper;

public class NotificationHelper {
    private static final String CHANNEL_ID = "library_notifications";
    private static final String CHANNEL_NAME = "Library Notifications";
    private static final String CHANNEL_DESCRIPTION = "Notifications for library management system";
    
    private Context context;
    private NotificationManager notificationManager;

    public NotificationHelper(Context context) {
        this.context = context;
        this.notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        // Don't create channel immediately to avoid ANR
        // createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(CHANNEL_DESCRIPTION);
            notificationManager.createNotificationChannel(channel);
        }
    }

    public void showBookRequestNotification(String memberName, String bookTitle, String status) {
        // Check if we have notification permission
        if (!PermissionHelper.hasNotificationPermission(context)) {
            return; // Don't show notification if permission not granted
        }

        // Create notification channel if needed
        createNotificationChannel();

        String title = "Book Request " + status.substring(0, 1).toUpperCase() + status.substring(1);
        String message = memberName + "'s request for '" + bookTitle + "' has been " + status;

        Intent intent = new Intent(context, StaffDashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

    public void showMemberRequestResponseNotification(String bookTitle, String status) {
        // Check if we have notification permission
        if (!PermissionHelper.hasNotificationPermission(context)) {
            return;
        }

        createNotificationChannel();

        String title = "Book Request " + status.substring(0, 1).toUpperCase() + status.substring(1);
        String message = "Your request for '" + bookTitle + "' has been " + status;

        Intent intent = new Intent(context, com.example.employeemanagementapp.StudentRequestsActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

    public void showNewBookRequestNotification(String memberName, String bookTitle) {
        // Check if we have notification permission
        if (!PermissionHelper.hasNotificationPermission(context)) {
            return; // Don't show notification if permission not granted
        }

        // Create notification channel if needed
        createNotificationChannel();

        String title = "New Book Request";
        String message = memberName + " has requested to borrow '" + bookTitle + "'";

        Intent intent = new Intent(context, StaffDashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

    public void showGeneralNotification(String title, String message) {
        // Check if we have notification permission
        if (!PermissionHelper.hasNotificationPermission(context)) {
            return; // Don't show notification if permission not granted
        }

        // Create notification channel if needed
        createNotificationChannel();

        Intent intent = new Intent(context, StaffDashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }
    
    public void showPendingRequestsNotification(int count) {
        // Check if we have notification permission
        if (!PermissionHelper.hasNotificationPermission(context)) {
            return;
        }

        createNotificationChannel();

        String title = "Pending Book Requests";
        String message = "You have " + count + " pending book request" + (count > 1 ? "s" : "") + " to review";

        Intent intent = new Intent(context, com.example.employeemanagementapp.BookRequestActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message));

        notificationManager.notify(1001, builder.build()); // Fixed ID for pending requests
    }
    
    public void showRequestActionNotification(String action, String memberName, String bookTitle) {
        // Check if we have notification permission
        if (!PermissionHelper.hasNotificationPermission(context)) {
            return;
        }

        createNotificationChannel();

        String title = "Request " + action.substring(0, 1).toUpperCase() + action.substring(1);
        String message = memberName + "'s request for '" + bookTitle + "' has been " + action;

        Intent intent = new Intent(context, com.example.employeemanagementapp.BookRequestActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message));

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }
} 