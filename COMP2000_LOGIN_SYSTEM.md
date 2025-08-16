# COMP2000 Library API Login System

## Overview

The login system has been updated to integrate with the COMP2000 Library Management API. Any member from the API can now login to the application using their username and a universal password.

## Login Process

### 1. Local Database Authentication (Priority 1)
- First checks against local database users
- Uses existing username/password combinations
- Supports different roles (admin, librarian, assistant, student, etc.)

### 2. COMP2000 API Authentication (Priority 2)
- If user not found in local database, checks COMP2000 Library API
- Fetches all members from `/members` endpoint
- Matches username against member list
- Uses universal password: `123456`

## Universal Password

**All COMP2000 Library members use the same password: `123456`**

This simplifies the login process and allows any member from the API to access the system.

## User Creation

When a COMP2000 member successfully logs in for the first time:

1. **Automatic Account Creation**: A local user account is created
2. **Role Assignment**: Members are given `ROLE_ASSISTANT` access
3. **Profile Information**: Name and email are copied from API data
4. **Future Logins**: Subsequent logins use local database (faster)

## Login Flow

```
User enters username/password
         ↓
Check local database
         ↓
If found → Login with local role
         ↓
If not found → Check COMP2000 API
         ↓
If username exists in API members
         ↓
Check password = "123456"
         ↓
If valid → Create local user account
         ↓
Login as ROLE_ASSISTANT
         ↓
Access Staff Dashboard
```

## Access Levels

### COMP2000 Members (ROLE_ASSISTANT)
- Access to Staff Dashboard
- Member Management (view, add, edit, delete)
- Book Issuance Management
- View their own profile
- Cannot access admin-only features

### Existing Local Users
- Maintain their original roles
- Full access based on assigned permissions

## Error Messages

- **Invalid Password**: "Invalid password. Use '123456' for member login."
- **Member Not Found**: "Member not found: [username]"
- **API Error**: "Failed to load members from API"
- **Network Error**: "Network error: [error message]"

## Security Considerations

1. **Universal Password**: All members share the same password
2. **API Dependency**: Requires network connectivity for first-time logins
3. **Local Storage**: User accounts are cached locally after first login
4. **Role Assignment**: All API members get assistant-level access

## Testing

To test the system:

1. **Add members via API** (using Postman or similar)
2. **Login with member username** and password `123456`
3. **Verify access** to member management features
4. **Check local database** for created user accounts

## API Endpoints Used

- `GET /members` - Fetch all members for authentication
- All member management endpoints for CRUD operations

## Benefits

✅ **Seamless Integration**: API members can login immediately
✅ **Automatic User Creation**: No manual account setup required
✅ **Consistent Access**: All members get appropriate permissions
✅ **Fallback Support**: Local users still work as before
✅ **Network Resilient**: Works offline after first login 