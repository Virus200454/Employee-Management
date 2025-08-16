# COMP2000 Library Management API Integration

This document describes the integration of the COMP2000 Library Management API with the Android application.

## API Base URL
```
http://10.224.41.18/comp2000/library/
```

## Integrated Features

### 1. Member Management
- **Get all members**: `GET /members`
- **Get specific member**: `GET /members/{username}`
- **Add new member**: `POST /members`
- **Update member**: `PUT /members/{username}`
- **Delete member**: `DELETE /members/{username}`

### 2. Book Issuance Management
- **Get books by member**: `GET /books/{username}`
- **Issue book**: `POST /books`
- **Return book**: `DELETE /books`

## Data Models

### ApiMember
```java
public class ApiMember {
    private String username;
    private String firstname;
    private String lastname;
    private String email;
    private String contact;
    private String membershipEndDate;
}
```

### ApiBook
```java
public class ApiBook {
    private int id;
    private String username;
    private String bookTitle;
    private String issueDate;
    private String returnDate;
}
```

## Updated Activities

### 1. MemberManagementActivity
- Uses `ApiMember` instead of `Member`
- Displays members with username, full name, email, contact, and membership status
- Added "View Books" option to see books issued to each member

### 2. MemberListFragment
- Updated to use `ApiMemberAdapter`
- Integrates with COMP2000 API endpoints
- Shows membership status based on end date

### 3. AddMemberFragment
- Updated form fields to match API structure
- Includes username, firstname, lastname, email, contact, and membership end date
- Sets default membership end date to 1 year from current date

### 4. EditMemberFragment
- Loads member data from API using username
- Updates member information through API

### 5. BookIssuanceActivity (New)
- Displays books issued to a specific member
- Allows issuing new books with issue and return dates
- Enables returning books
- Shows book status (On Time, Due Soon, Overdue)

## API Response Handling

### Success Responses
- Member operations return `ApiResponse` with message
- Book operations return `ApiResponse` with message
- List operations return arrays of objects

### Error Handling
- Network errors are displayed to users
- Failed API calls show appropriate error messages
- Offline fallback to local data when possible

## Key Features

### 1. Membership Status
- Automatically determines if membership is active or expired
- Color-coded status indicators (green for active, red for expired)

### 2. Book Status
- Calculates if books are on time, due soon, or overdue
- Color-coded status indicators for easy identification

### 3. Date Management
- Uses ISO date format (YYYY-MM-DD) for all dates
- Automatic date calculations for default values

### 4. User Experience
- Swipe-to-refresh functionality
- Loading indicators during API calls
- Empty state handling
- Intuitive navigation between member and book management

## Usage

1. **View Members**: Navigate to Member Management to see all library members
2. **Add Member**: Use the floating action button to add new members
3. **Edit Member**: Tap on a member to edit their information
4. **View Books**: Tap "View Books" to see books issued to a specific member
5. **Issue Book**: Use the floating action button in Book Issuance to issue new books
6. **Return Book**: Long press on a book to return it

## Network Configuration

The application is configured to allow cleartext traffic for the API endpoint:
```xml
android:usesCleartextTraffic="true"
```

## Dependencies

- Retrofit 2 for API communication
- Gson for JSON serialization/deserialization
- Material Design components for UI
- AndroidX libraries for modern Android development

## Testing

Test the API integration using:
1. Postman or curl to verify API endpoints
2. Android emulator or device to test the full application flow
3. Network connectivity testing for offline scenarios 