# Firebase Connection Guide

## 🔥 Firebase Setup Verification

### ✅ **What's Already Configured:**

1. **google-services.json** - ✅ Present in app folder
2. **Firebase Dependencies** - ✅ Added to build.gradle.kts
3. **Application Class** - ✅ Created with Firebase initialization
4. **AndroidManifest.xml** - ✅ Updated with Application class and permissions
5. **AuthViewModel** - ✅ Updated to use Firebase Authentication and Realtime Database
6. **FirebaseService** - ✅ Created for connection testing

### 🧪 **Testing Firebase Connection:**

1. **Build and Run** the app
2. **Splash Screen** will test Firebase connection
3. **Check Logcat** for any Firebase errors
4. **Try Login** with Firebase credentials

### 🔍 **Verification Steps:**

#### **Step 1: Check Firebase Console**
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select project: `the-dairy-fd0c9`
3. Verify these services are enabled:
   - ✅ Authentication
   - ✅ Realtime Database

#### **Step 2: Check Authentication**
1. Firebase Console → Authentication → Users
2. Create test users or verify existing ones
3. Note the UIDs for database setup

#### **Step 3: Check Realtime Database**
1. Firebase Console → Realtime Database
2. Set up database rules:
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

#### **Step 4: Add Test Users to Database**
```json
{
  "users": {
    "USER_UID_HERE": {
      "id": "USER_UID_HERE",
      "fullName": "Test Admin",
      "email": "admin@thedairy.com",
      "phone": "+1234567890",
      "role": "admin"
    }
  }
}
```

### 🚨 **Common Issues & Solutions:**

#### **Issue 1: "Firebase not initialized"**
**Solution:**
- Check `google-services.json` is in app folder
- Verify Application class is registered in AndroidManifest.xml
- Clean and rebuild project

#### **Issue 2: "Permission denied"**
**Solution:**
- Check Realtime Database rules
- Ensure user is authenticated
- Verify database path is correct

#### **Issue 3: "Network error"**
**Solution:**
- Check internet connection
- Verify Firebase project is active
- Check API key restrictions

#### **Issue 4: "Authentication failed"**
**Solution:**
- Verify user exists in Firebase Auth
- Check email/password is correct
- Ensure Authentication is enabled in Firebase Console

### 📱 **Testing the App:**

1. **Run the app**
2. **Splash screen** should load without errors
3. **Login screen** should appear
4. **Try login** with Firebase credentials
5. **Check navigation** to correct dashboard based on role

### 🔧 **Debug Commands:**

Add this to your code to debug Firebase connection:

```kotlin
// In any Activity or ViewModel
val firebaseService = FirebaseService()
viewModelScope.launch {
    val isConnected = firebaseService.testConnection()
    Log.d("Firebase", "Connection: $isConnected")
}
```

### 📊 **Expected Behavior:**

- ✅ **Splash Screen**: Loads and tests Firebase connection
- ✅ **Login Screen**: Shows "Enter your Firebase credentials"
- ✅ **Admin Login**: Redirects to Admin Dashboard
- ✅ **User Login**: Redirects to User Dashboard
- ✅ **Sign Up**: Creates new user with "user" role

### 🎯 **Success Indicators:**

1. **No Firebase errors** in Logcat
2. **Splash screen** loads successfully
3. **Login works** with Firebase credentials
4. **Role-based navigation** works correctly
5. **Database operations** succeed

---

## 🚀 **Next Steps:**

1. **Test with real Firebase credentials**
2. **Set up admin users** in Firebase Console
3. **Configure database rules** for security
4. **Test all authentication flows**
5. **Deploy to production**

Your Firebase connection should now be fully functional! 🎉 