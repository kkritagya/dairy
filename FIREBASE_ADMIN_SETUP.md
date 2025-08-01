# Firebase Admin Setup Guide

## 🔥 How to Set Up Admin Users in Firebase Realtime Database

### 1. **Firebase Console Setup**

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project "TheDairy"
3. Go to **Authentication** → **Users**
4. Create admin users with email/password

### 2. **Realtime Database Structure**

Set up your Realtime Database with this structure:

```json
{
  "users": {
    "USER_ID_1": {
      "id": "USER_ID_1",
      "fullName": "Admin User",
      "email": "admin@thedairy.com",
      "phone": "+1234567890",
      "role": "admin"
    },
    "USER_ID_2": {
      "id": "USER_ID_2", 
      "fullName": "Manager User",
      "email": "manager@thedairy.com",
      "phone": "+1234567891",
      "role": "admin"
    },
    "USER_ID_3": {
      "id": "USER_ID_3",
      "fullName": "Regular User",
      "email": "user@example.com", 
      "phone": "+1234567892",
      "role": "user"
    }
  }
}
```

### 3. **Step-by-Step Setup**

#### **Step 1: Create Admin Users in Authentication**
1. Firebase Console → Authentication → Users
2. Click "Add User"
3. Enter admin email and password
4. Repeat for all admin accounts

#### **Step 2: Get User UIDs**
1. After creating users, note their UIDs
2. UID looks like: `abc123def456ghi789`

#### **Step 3: Add to Realtime Database**
1. Firebase Console → Realtime Database
2. Create `users` node
3. Add each user with their UID as key
4. Set `role: "admin"` for admin users

### 4. **Example Admin Users**

```json
{
  "users": {
    "abc123def456ghi789": {
      "id": "abc123def456ghi789",
      "fullName": "Admin User",
      "email": "admin@thedairy.com", 
      "phone": "+1234567890",
      "role": "admin"
    },
    "xyz789ghi456def123": {
      "id": "xyz789ghi456def123",
      "fullName": "Manager User",
      "email": "manager@thedairy.com",
      "phone": "+1234567891", 
      "role": "admin"
    }
  }
}
```

### 5. **Database Rules**

Set up security rules in Realtime Database:

```json
{
  "rules": {
    "users": {
      "$uid": {
        ".read": "auth != null && auth.uid == $uid",
        ".write": "auth != null && auth.uid == $uid"
      }
    }
  }
}
```

### 6. **Testing Admin Login**

1. Use admin email/password in the app
2. App will check Firebase Authentication
3. Then check role in Realtime Database
4. If role = "admin" → Admin Dashboard
5. If role = "user" → User Dashboard

### 7. **Troubleshooting**

- **Authentication fails**: Check email/password in Firebase Auth
- **Role not found**: Check user exists in Realtime Database
- **Permission denied**: Check database security rules
- **Default role**: If user not in database, defaults to "user"

### 8. **Security Notes**

- Admin roles are stored in Realtime Database
- Only authenticated users can access their own data
- New signups automatically get "user" role
- Admin accounts must be manually created in Firebase Console

---

## 🎯 **Quick Test**

1. Create admin user in Firebase Auth
2. Add user data to Realtime Database with `role: "admin"`
3. Login with admin credentials in app
4. Should redirect to Admin Dashboard with product management 