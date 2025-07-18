# Library Management System - Setup Guide

## 🚀 Quick Setup for Administrators

### Prerequisites
- Android Studio (latest version)
- Android device or emulator (API 21+)
- Backend server with REST API endpoints
- Git version control

---

## 📋 Installation Steps

### 1. **Clone and Setup Project**
```bash
# Clone the repository
git clone [your-repository-url]
cd EmployeeManagementApp2

# Open in Android Studio
# File → Open → Select project folder
```

### 2. **Configure API Endpoints**
Edit `app/src/main/java/com/example/employeemanagementapp/network/RetrofitClient.java`:

```java
// Update the BASE_URL to match your server
private static final String BASE_URL = "http://your-server-ip/comp2000";
```

### 3. **Update API Service**
Ensure your backend implements these endpoints:

#### **Member Management**
```
GET    /members              - Get all members
POST   /members/add          - Add new member
GET    /members/get/{id}     - Get member by ID
PUT    /members/edit/{id}    - Update member
DELETE /members/delete/{id}  - Delete member
```

#### **Authentication**
```
POST   /staff/login          - Staff authentication
```

#### **Book Requests (Future)**
```
GET    /book-requests        - Get all requests
POST   /book-requests/add    - Create request
PUT    /book-requests/{id}/status - Update status
```

### 4. **Database Setup**
The app automatically creates local SQLite database with these tables:

#### **Users Table** (Staff Authentication)
```sql
CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT,
    password TEXT,
    role TEXT
);
```

#### **Books Table** (Local Storage)
```sql
CREATE TABLE books (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    author TEXT NOT NULL,
    isbn TEXT UNIQUE,
    category TEXT,
    publication_year INTEGER,
    total_copies INTEGER DEFAULT 1,
    available_copies INTEGER DEFAULT 1,
    created_date DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

#### **Book Requests Table** (Local Storage)
```sql
CREATE TABLE book_requests (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    member_id INTEGER,
    book_id INTEGER,
    request_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    status TEXT DEFAULT 'pending',
    staff_id INTEGER,
    response_date DATETIME,
    FOREIGN KEY (book_id) REFERENCES books(id)
);
```

### 5. **Add Test Data**
Insert test staff accounts in the local database:

```sql
INSERT INTO users (username, password, role) VALUES 
('admin', 'admin123', 'staff'),
('librarian', 'lib123', 'staff'),
('assistant', 'assist123', 'staff');
```

---

## ⚙️ Configuration Options

### **API Configuration**
- **Base URL**: Set in `RetrofitClient.java`
- **Timeout**: Default 30 seconds
- **Retry Policy**: Automatic retry on network failure

### **Database Configuration**
- **Database Name**: `LibraryDB`
- **Version**: 2 (auto-upgrades from version 1)
- **Location**: `/data/data/com.example.employeemanagementapp/databases/`

### **Notification Configuration**
- **Channel ID**: `library_notifications`
- **Channel Name**: `Library Notifications`
- **Importance**: Default (user-configurable)

---

## 🔧 Build and Deploy

### **Development Build**
```bash
# In Android Studio
Build → Make Project
Run → Run 'app'
```

### **Release Build**
```bash
# Generate signed APK
Build → Generate Signed Bundle/APK
# Choose APK
# Create new keystore or use existing
# Select release build type
# Build APK
```

### **Testing Checklist**
- [ ] App launches without crashes
- [ ] Login works with test credentials
- [ ] Dashboard displays correctly
- [ ] Member management functions work
- [ ] Settings save properly
- [ ] Notifications display correctly
- [ ] Back navigation works
- [ ] Error handling works

---

## 📱 Device Deployment

### **Requirements**
- **Minimum Android**: 5.0 (API 21)
- **Target Android**: 14 (API 34)
- **Screen Size**: All sizes supported
- **Orientation**: Portrait (optimized)

### **Permissions Required**
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

### **Installation Methods**
1. **ADB Install**: `adb install app-release.apk`
2. **Direct APK**: Transfer and install manually
3. **Google Play**: Upload to Play Console (if applicable)

---

## 🔒 Security Configuration

### **Network Security**
- **HTTPS**: Recommended for production
- **Certificate Pinning**: Add for enhanced security
- **API Keys**: Store securely in `local.properties`

### **Data Protection**
- **Database Encryption**: SQLite encryption available
- **SharedPreferences**: Local storage for settings
- **Session Management**: Automatic timeout

### **Authentication**
- **Password Policy**: Enforce strong passwords
- **Session Timeout**: Configurable (default: 30 minutes)
- **Role-based Access**: Staff vs Admin roles

---

## 📊 Monitoring and Maintenance

### **Logging**
Enable detailed logging for debugging:
```java
// In Application class or activities
Log.d("LibraryApp", "Operation completed");
```

### **Error Tracking**
- **Crash Reporting**: Integrate Firebase Crashlytics
- **Analytics**: Google Analytics for usage tracking
- **Performance**: Monitor app performance

### **Backup Strategy**
- **Database Backup**: Regular SQLite backups
- **Settings Backup**: Export SharedPreferences
- **User Data**: Sync with server regularly

---

## 🚨 Troubleshooting

### **Common Build Issues**

#### **Gradle Sync Failed**
```bash
# Clean and rebuild
./gradlew clean
./gradlew build
```

#### **Missing Dependencies**
```gradle
// Check build.gradle for all required dependencies
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.9.0'
implementation 'com.squareup.retrofit2:retrofit:2.9.0'
```

#### **API Connection Issues**
- Verify server is running
- Check network connectivity
- Validate API endpoints
- Test with Postman/curl

### **Runtime Issues**

#### **App Crashes on Launch**
- Check logcat for error details
- Verify all activities in AndroidManifest.xml
- Ensure database migration works

#### **Login Problems**
- Verify database has test users
- Check API authentication endpoint
- Validate network permissions

#### **Member Management Issues**
- Test API endpoints independently
- Check JSON response format
- Verify database operations

---

## 📈 Performance Optimization

### **Memory Management**
- **Image Loading**: Use Glide or Picasso
- **RecyclerView**: Implement ViewHolder pattern
- **Database**: Use transactions for bulk operations

### **Network Optimization**
- **Caching**: Implement response caching
- **Compression**: Enable GZIP compression
- **Connection Pooling**: Configure OkHttp

### **UI Performance**
- **Layout Optimization**: Use ConstraintLayout
- **View Binding**: Enable view binding
- **Background Processing**: Use AsyncTask/Coroutines

---

## 🔄 Update Process

### **Version Management**
```gradle
// In build.gradle
android {
    defaultConfig {
        versionCode 1
        versionName "1.0"
    }
}
```

### **Database Migrations**
```java
// In DatabaseHelper.java
@Override
public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    // Handle database schema changes
}
```

### **API Versioning**
- **URL Versioning**: `/api/v1/members`
- **Header Versioning**: `Accept: application/vnd.library.v1+json`
- **Backward Compatibility**: Maintain old endpoints

---

## 📞 Support Resources

### **Documentation**
- **Technical README**: `README.md`
- **User Guide**: `USER_GUIDE.md`
- **API Documentation**: Your backend docs

### **Development Tools**
- **Android Studio**: Primary IDE
- **Postman**: API testing
- **SQLite Browser**: Database inspection
- **Git**: Version control

### **Contact Information**
- **Development Team**: [Your contact info]
- **IT Support**: [Support contact]
- **System Administrator**: [Admin contact]

---

## ✅ Deployment Checklist

### **Pre-Deployment**
- [ ] All tests pass
- [ ] API endpoints tested
- [ ] Database schema verified
- [ ] Security review completed
- [ ] Performance testing done
- [ ] Documentation updated

### **Deployment**
- [ ] Build signed APK
- [ ] Test on target devices
- [ ] Deploy to test environment
- [ ] User acceptance testing
- [ ] Production deployment
- [ ] Monitor for issues

### **Post-Deployment**
- [ ] Monitor app performance
- [ ] Collect user feedback
- [ ] Track error reports
- [ ] Plan future updates
- [ ] Schedule maintenance

---

**Note**: This setup guide is for administrators and developers. For end-user instructions, refer to `USER_GUIDE.md`. Keep this guide updated as the system evolves. 