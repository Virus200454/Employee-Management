# Library Management System - Android Application

## Overview
This Android application has been transformed from an Employee Management System to a comprehensive Library Management System for staff members. The app provides a complete solution for managing library operations including member management, book catalogue, and request handling.

## Features Implemented

### ✅ Completed Features

#### 1. **Authentication System**
- Staff login with local database and API authentication
- Session management using SharedPreferences
- Secure logout functionality

#### 2. **Member Management**
- **View all registered members** (fetched from REST API)
- **Add new members** with comprehensive form (name, email, phone, address)
- **Edit existing member details**
- **Delete member records**
- **Member status tracking** (active, suspended, expired)
- **Search and filter capabilities**

#### 3. **Staff Dashboard**
- Modern card-based navigation interface
- Quick access to all major functions
- Welcome message with staff name
- Responsive design following HCI principles

#### 4. **Notification System**
- **Push notification support** for book request responses
- **Configurable notification preferences**
- **Local notification storage**
- **Notification categories** (new requests, responses)

#### 5. **Settings Management**
- **Notification preferences** configuration
- **Local settings storage** using SharedPreferences
- **User-friendly settings interface**

### 🚧 In Progress Features

#### 6. **Book Catalogue Management**
- Database schema designed and implemented
- Model classes created (Book.java)
- Local SQLite storage ready
- UI components prepared

#### 7. **Book Request Management**
- Database schema designed and implemented
- Model classes created (BookRequest.java)
- API endpoints defined
- UI components prepared

## Technical Architecture

### **Design Pattern: MVVM (Model-View-ViewModel)**
- **Models**: Member, Book, BookRequest, Staff
- **Views**: Activities and Fragments
- **ViewModels**: Data management and business logic

### **Project Structure**
```
app/src/main/java/com/example/employeemanagementapp/
├── activities/          # Main activity classes
├── fragments/           # UI fragments for modular design
├── models/              # Data models (Member, Book, BookRequest)
├── database/            # SQLite database helper and DAOs
├── network/             # API service and Retrofit client
├── adapters/            # RecyclerView adapters
├── utils/               # Utility classes (NotificationHelper, SharedPreferencesManager)
└── viewmodels/          # ViewModels for MVVM pattern
```

### **Database Design**
- **Books Table**: title, author, ISBN, category, publication_year, copies
- **Book Requests Table**: member_id, book_id, request_date, status, staff_id
- **Users Table**: staff authentication and roles

### **API Integration**
- **RESTful API** using Retrofit
- **Background threading** with AsyncTask/ExecutorService
- **Error handling** and network state management
- **JSON serialization** with Gson

## Installation & Setup

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK 21+ (API Level 21)
- Java 11

### Build Instructions
1. Clone the repository
2. Open project in Android Studio
3. Sync Gradle dependencies
4. Update API base URL in `RetrofitClient.java`
5. Build and run on device/emulator

### Configuration
- **API Base URL**: Update in `RetrofitClient.java`
- **Database**: Automatically created on first run
- **Notifications**: Configure in Settings activity

## API Endpoints

### Member Management
- `GET /members` - Get all members
- `POST /members/add` - Add new member
- `GET /members/get/{id}` - Get member by ID
- `PUT /members/edit/{id}` - Update member
- `DELETE /members/delete/{id}` - Delete member

### Book Requests
- `GET /book-requests` - Get all requests
- `POST /book-requests/add` - Create new request
- `PUT /book-requests/{id}/status` - Update request status

### Authentication
- `POST /staff/login` - Staff authentication

## UI/UX Features

### **Responsive Design**
- Material Design components
- Card-based layouts
- Swipe-to-refresh functionality
- Floating action buttons
- Consistent color scheme

### **HCI Principles Applied**
- **Consistency**: Uniform design language throughout
- **Feedback**: Toast messages and loading indicators
- **Error Prevention**: Form validation and confirmation dialogs
- **Recognition**: Clear labels and intuitive icons
- **Flexibility**: Multiple ways to perform actions

### **Accessibility**
- Content descriptions for screen readers
- Proper contrast ratios
- Touch target sizes (minimum 48dp)
- Clear navigation structure

## Security Features

### **Authentication**
- Secure password handling
- Session management
- Role-based access control
- Automatic logout on session expiry

### **Data Protection**
- Local database encryption (SQLite)
- Secure API communication
- Input validation and sanitization
- Error handling without data exposure

## Testing Strategy

### **Unit Testing**
- Model class validation
- Database operations
- API service methods
- Utility functions

### **Integration Testing**
- API integration
- Database operations
- Fragment navigation
- Activity lifecycle

### **UI Testing**
- User interaction flows
- Form validation
- Navigation patterns
- Responsive design

## Future Enhancements

### **Phase 2 Features**
1. **Complete Book Management**
   - Add/edit/delete books
   - Book search and filtering
   - Category management
   - ISBN validation

2. **Advanced Request Management**
   - Request approval/denial workflow
   - Email notifications
   - Request history tracking
   - Bulk operations

3. **Reporting & Analytics**
   - Member statistics
   - Book usage reports
   - Request trends
   - Export functionality

### **Technical Improvements**
1. **Offline Support**
   - Local data caching
   - Sync when online
   - Conflict resolution

2. **Performance Optimization**
   - Lazy loading
   - Image caching
   - Database indexing
   - Memory management

3. **Advanced Features**
   - Barcode scanning
   - QR code generation
   - Multi-language support
   - Dark mode theme

## Contributing

### **Development Guidelines**
1. Follow MVVM architecture
2. Use meaningful commit messages
3. Add unit tests for new features
4. Follow Material Design guidelines
5. Document API changes

### **Code Standards**
- Java coding conventions
- Android best practices
- Material Design components
- Accessibility guidelines

## License
This project is developed for COMP2000 coursework at the university.

## Support
For technical support or questions, please refer to the project documentation or contact the development team.

---

**Note**: This is a comprehensive transformation of an existing Employee Management System into a Library Management System. The app maintains backward compatibility while adding extensive new functionality for library operations. 