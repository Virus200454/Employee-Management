# Library Management System - User Guide

## 📱 Getting Started

### First Time Setup
1. **Launch the App**: Open the Library Management System app on your device
2. **Login**: Use your staff credentials to access the system
   - **Test Credentials** (automatically available):
     - Username: `admin` | Password: `admin123`
     - Username: `librarian` | Password: `lib123`
     - Username: `assistant` | Password: `assist123`
     - Username: `manager` | Password: `manager123`
     - Username: `student` | Password: `student123`
3. **Dashboard**: After successful login, you'll see the main dashboard with four main sections

### 🔐 Test Credentials
The app automatically creates test user accounts when first launched. You can use any of the following credentials to login:

| Role | Username | Password |
|------|----------|----------|
| **Admin** | `admin` | `admin123` |
| **Librarian** | `librarian` | `lib123` |
| **Assistant** | `assistant` | `assist123` |
| **Manager** | `manager` | `manager123` |
| **Student Assistant** | `student` | `student123` |

**Note**: All test accounts have 'staff' role and full access to the system.

---

## 🏠 Staff Dashboard

The dashboard is your central hub for all library operations. It features a modern card-based interface with four main sections:

### Navigation Cards:
- **📚 Members** - Manage library members
- **📖 Books** - Manage book catalogue (Coming Soon)
- **📋 Requests** - Handle book borrowing requests (Coming Soon)
- **⚙️ Settings** - Configure app preferences

### Quick Actions:
- **Menu Button** (top-right): Access logout and settings
- **Welcome Message**: Shows your name and current session status

---

## 👥 Member Management

### Viewing Members
1. **Access**: Tap the "Members" card on the dashboard
2. **Member List**: View all registered library members
3. **Member Information Displayed**:
   - Full Name
   - Email Address
   - Phone Number
   - Membership Status (Active/Suspended/Expired)

### Adding New Members
1. **Navigate**: From member list, tap the floating "+" button
2. **Fill Form**:
   - **Full Name** (Required): Enter the member's complete name
   - **Email Address** (Required): Valid email format
   - **Phone Number** (Required): Contact number
   - **Address** (Optional): Physical address
3. **Save**: Tap "Save Member" to add to database
4. **Confirmation**: Success message will appear

### Editing Members
1. **Select Member**: Tap on any member in the list
2. **Choose Action**: Select "Edit Member" from options
3. **Modify Details**: Update any field as needed
4. **Save Changes**: Tap "Update Member" to save

### Member Actions
**Tap a member** to see these options:
- **Edit Member**: Modify member information
- **View Details**: See complete member profile
- **Delete Member**: Remove from system (with confirmation)

**Long press a member** to:
- **Quick Delete**: Direct delete option with confirmation

### Member Status
Members are automatically assigned these statuses:
- **🟢 Active**: Normal membership
- **🟡 Suspended**: Temporarily restricted
- **🔴 Expired**: Membership expired

---

## ⚙️ Settings & Preferences

### Accessing Settings
1. **Method 1**: Tap "Settings" card on dashboard
2. **Method 2**: Use menu button → Settings

### Notification Preferences
Configure how you receive notifications:

#### **Enable Notifications** (Master Switch)
- **On**: Receive all notifications
- **Off**: Disable all notifications

#### **New Book Requests**
- **On**: Get notified when members request books
- **Off**: No notifications for new requests

#### **Request Responses**
- **On**: Get notified when requests are approved/denied
- **Off**: No notifications for responses

### Settings Features:
- **Real-time Updates**: Changes apply immediately
- **Local Storage**: Settings saved on your device
- **Persistent**: Settings remain after app restart

---

## 🔔 Notification System

### Types of Notifications
1. **New Book Request**: When a member requests a book
2. **Request Response**: When you approve/deny a request
3. **General Notifications**: System updates and alerts

### Notification Actions
- **Tap Notification**: Opens the relevant section
- **Swipe Away**: Dismiss individual notifications
- **Settings**: Configure notification preferences

### Notification Management
- **Enable/Disable**: Control via Settings
- **Categories**: Choose which types to receive
- **Sound & Vibration**: System default settings

---

## 🔐 Authentication & Security

### Login Process
1. **Enter Credentials**: Username and password
2. **Authentication**: System validates with server
3. **Session Creation**: Secure session established
4. **Dashboard Access**: Redirected to main interface

### Session Management
- **Automatic Logout**: After period of inactivity
- **Manual Logout**: Via menu → Logout
- **Session Persistence**: Remains active until logout

### Security Features
- **Password Protection**: Secure credential storage
- **Session Validation**: Continuous authentication checks
- **Secure API**: Encrypted communication with server

---

## 📱 App Navigation

### Navigation Patterns
- **Back Button**: Returns to previous screen
- **Home Navigation**: Always accessible via back button
- **Fragment Navigation**: Smooth transitions between sections

### Gesture Support
- **Swipe to Refresh**: Pull down to refresh member list
- **Tap to Select**: Choose items and options
- **Long Press**: Quick actions and context menus

---

## 🚧 Upcoming Features

### Book Management (Coming Soon)
- **Add Books**: Add new books to catalogue
- **Edit Books**: Update book information
- **Delete Books**: Remove books from system
- **Search Books**: Find books by title, author, ISBN
- **Category Management**: Organize books by category

### Book Request Management (Coming Soon)
- **View Requests**: See all pending book requests
- **Approve/Deny**: Process member requests
- **Request History**: Track all request activities
- **Bulk Operations**: Handle multiple requests

---

## 🆘 Troubleshooting

### Common Issues

#### **Login Problems**
- **Invalid Credentials**: Use the test credentials provided above
- **Network Error**: Ensure internet connection
- **Server Unavailable**: Contact IT support

#### **Member Management Issues**
- **Can't Add Member**: Check required fields
- **Can't Edit**: Ensure member exists
- **Delete Fails**: Check member dependencies

#### **Notification Issues**
- **No Notifications**: Check settings and permissions
- **Too Many Notifications**: Adjust preferences
- **Wrong Notifications**: Review notification settings

### Error Messages
- **"Network Error"**: Check internet connection
- **"Invalid Input"**: Verify form data
- **"Server Error"**: Contact system administrator
- **"Permission Denied"**: Check user role

### Performance Tips
- **Regular Refresh**: Swipe down to refresh data
- **Close Unused Tabs**: Return to dashboard when done
- **Restart App**: If experiencing issues
- **Clear Cache**: If app becomes slow

---

## 📞 Support & Contact

### Getting Help
1. **Check This Guide**: Review relevant sections
2. **Contact IT Support**: For technical issues
3. **System Administrator**: For account problems
4. **Library Management**: For operational questions

### System Requirements
- **Android Version**: 5.0 (API 21) or higher
- **Internet Connection**: Required for API operations
- **Storage Space**: Minimum 50MB free space
- **Permissions**: Internet and notification access

### Updates & Maintenance
- **App Updates**: Install when available
- **Data Backup**: Regular backups recommended
- **System Maintenance**: Scheduled maintenance windows
- **Feature Updates**: New features added regularly

---

## 📋 Quick Reference

### Keyboard Shortcuts (if applicable)
- **Search**: Use search bar in member list
- **Refresh**: Pull down to refresh
- **Back**: Use back button or gesture

### Common Tasks
1. **Add Member**: Dashboard → Members → + → Fill Form → Save
2. **Edit Member**: Members → Tap Member → Edit → Update
3. **Delete Member**: Members → Long Press → Delete → Confirm
4. **Change Settings**: Dashboard → Settings → Toggle Options
5. **Logout**: Menu → Logout → Confirm

### Status Indicators
- **🟢 Green**: Active/Normal status
- **🟡 Yellow**: Warning/Suspended status
- **🔴 Red**: Error/Expired status
- **⚪ Gray**: Inactive/Disabled status

### Test Credentials Quick Reference
```
admin / admin123
librarian / lib123
assistant / assist123
manager / manager123
student / student123
```

---

## 🔄 Data Management

### Data Synchronization
- **Real-time Sync**: Changes sync immediately
- **Offline Support**: Basic functionality when offline
- **Conflict Resolution**: Automatic when online

### Data Export (Future Feature)
- **Member Lists**: Export to CSV/PDF
- **Reports**: Generate usage statistics
- **Backup**: Create data backups

---

**Note**: This user guide covers the current functionality of the Library Management System. As new features are added, this guide will be updated accordingly. For the most current information, always refer to the latest version of this guide. 