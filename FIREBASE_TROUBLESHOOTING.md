# Firebase Authentication Troubleshooting Guide

## 🔥 **Current Status: Firebase Integration Complete**

### ✅ **What's Working:**
- ✅ Firebase dependencies added correctly
- ✅ google-services.json configured
- ✅ Firebase initialization in Application class
- ✅ AuthViewModel with Firebase Authentication
- ✅ Debug logging added throughout
- ✅ Build successful

### 🧪 **Testing Steps:**

#### **Step 1: Run the App**
1. Install and run the app on your device/emulator
2. Watch the splash screen for Firebase connection status
3. Check Logcat for detailed Firebase logs

#### **Step 2: Check Logcat**
Filter Logcat by these tags to see Firebase activity:
- `TheDairyApplication` - Firebase initialization
- `FirebaseService` - Firebase connection tests
- `AuthViewModel` - Authentication attempts

#### **Step 3: Test Firebase Console**
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select project: `the-dairy-fd0c9`
3. Check these services are enabled:
   - ✅ Authentication
   - ✅ Realtime Database

### 🚨 **Common Issues & Solutions:**

#### **Issue 1: "Firebase not initialized"**
**Symptoms:** App crashes on startup
**Solution:**
- Check `google-services.json` is in app folder
- Verify Application class is registered in AndroidManifest.xml
- Check Logcat for initialization errors

#### **Issue 2: "Authentication failed"**
**Symptoms:** Login fails with Firebase error
**Solutions:**
1. **Check Firebase Console** → Authentication → Users
2. **Verify user exists** in Firebase Authentication
3. **Check email/password** is correct
4. **Ensure Authentication is enabled** in Firebase Console

#### **Issue 3: "Permission denied"**
**Symptoms:** Database operations fail
**Solutions:**
1. **Check Realtime Database rules:**
```json
{
  "rules": {
    "users": {
      "$uid": {
        ".read": "auth != null && auth.uid == $uid",
        ".write": "auth != null && auth.uid == $uid"
      }
    },
    "test": {
      ".read": true,
      ".write": true
    }
  }
}
```

#### **Issue 4: "Network error"**
**Symptoms:** Firebase connection fails
**Solutions:**
- Check internet connection
- Verify Firebase project is active
- Check API key restrictions

### 📱 **Debug Information:**

#### **Expected Logcat Output:**
```
D/TheDairyApplication: Firebase initialized successfully
D/FirebaseService: FirebaseService initialized
D/FirebaseService: Testing Firebase connection...
D/FirebaseService: Successfully wrote to database
D/FirebaseService: Successfully removed from database
D/AuthViewModel: Login attempt for email: admin@thedairy.com
D/AuthViewModel: Starting Firebase authentication...
D/AuthViewModel: Firebase auth result: [USER_UID]
D/AuthViewModel: Getting user role for ID: [USER_UID]
D/AuthViewModel: Found user role: admin
D/AuthViewModel: Navigating to: admin_dashboard
```

#### **Error Logcat Output:**
```
E/AuthViewModel: Login error: [ERROR_MESSAGE]
E/FirebaseService: Firebase connection test failed: [ERROR_MESSAGE]
```

### 🎯 **Testing Admin Login:**

#### **Step 1: Create Admin User**
1. Firebase Console → Authentication → Users → Add User
2. Email: `admin@thedairy.com`
3. Password: `admin123`

#### **Step 2: Add to Database**
1. Firebase Console → Realtime Database
2. Add this structure:
```json
{
  "users": {
    "[USER_UID]": {
      "id": "[USER_UID]",
      "fullName": "Admin User",
      "email": "admin@thedairy.com",
      "phone": "+1234567890",
      "role": "admin"
    }
  }
}
```

#### **Step 3: Test in App**
1. Run app
2. Enter credentials: `admin@thedairy.com` / `admin123`
3. Should redirect to Admin Dashboard

### 🔧 **Manual Testing:**

#### **Test 1: Firebase Connection**
- Splash screen should show "Firebase connected!"
- Check Logcat for connection logs

#### **Test 2: User Sign Up**
- Try creating a new user account
- Should create user in Firebase Auth
- Should save user data to Realtime Database
- Should show success message
- Should redirect to Login Screen after 2 seconds

#### **Test 3: Admin Login**
- Use admin credentials from Firebase Console
- Should authenticate with Firebase
- Should check role in Realtime Database
- Should redirect to Admin Dashboard

### 📊 **Success Indicators:**

1. ✅ **Splash Screen**: Shows "Firebase connected!"
2. ✅ **Logcat**: No Firebase errors
3. ✅ **Sign Up**: Creates user in Firebase Auth and Database
4. ✅ **Login**: Authenticates with Firebase
5. ✅ **Role Check**: Reads role from Realtime Database
6. ✅ **Navigation**: Redirects to correct dashboard

### 🚀 **Next Steps:**

1. **Run the app** and check splash screen status
2. **Check Logcat** for Firebase logs
3. **Test sign up** with a new user
4. **Test login** with existing user
5. **Verify role-based navigation** works

---

## 🎉 **If Everything Works:**

Your Firebase authentication is fully functional! You can:
- ✅ Create new users (sign up)
- ✅ Login existing users
- ✅ Check user roles from database
- ✅ Navigate based on roles (admin/user)
- ✅ Manage products as admin

---

## 🆘 **If Issues Persist:**

1. **Check Logcat** for specific error messages
2. **Verify Firebase Console** settings
3. **Test with simple credentials** first
4. **Check internet connection**
5. **Restart the app** after Firebase changes

Your Firebase integration should now be working correctly! 🎉 