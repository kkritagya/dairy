# The Dairy - Ecommerce Management System

A modern Android application built with Jetpack Compose for managing dairy product sales and delivery. This app provides a complete authentication system with beautiful UI/UX for dairy product ecommerce.

## Features

### 🔐 Authentication System
- **Splash Screen**: Animated welcome screen with dairy branding
- **Login Screen**: Email and password authentication
- **Sign Up Screen**: Complete user registration with validation
- **Alternative Sign In**: Phone OTP and social media authentication options

### 🎨 Modern UI/UX
- Built with Jetpack Compose
- Material Design 3 components
- Smooth animations and transitions
- Responsive design for different screen sizes
- Beautiful dairy-themed color scheme

### 📱 Screens Overview

#### 1. Splash Screen
- Animated dairy logo and branding
- 2-second loading animation
- Automatic navigation to login screen

#### 2. Login Screen
- Email and password input fields
- Password visibility toggle
- Forgot password option
- Navigation to sign up and alternative sign in
- Form validation

#### 3. Sign Up Screen
- Full name, email, phone, and password fields
- Password confirmation
- Terms and conditions checkbox
- Real-time form validation
- Password matching validation

#### 4. Alternative Sign In Screen
- Phone number OTP authentication
- Google and Facebook sign-in options
- OTP verification flow
- Resend OTP functionality

#### 5. Home Screen
- Welcome message with user info
- Quick action buttons (Browse Products, My Orders)
- Profile access
- Logout functionality

## Technical Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM (Model-View-ViewModel)
- **Navigation**: Navigation Compose
- **State Management**: StateFlow
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 35 (Android 15)

## Project Structure

```
app/src/main/java/com/example/thedairy/
├── MainActivity.kt                 # Main activity with navigation setup
├── navigation/
│   └── NavGraph.kt                # Navigation configuration
├── ui/screens/
│   ├── SplashScreen.kt            # Animated splash screen
│   ├── LoginScreen.kt             # Email/password login
│   ├── SignUpScreen.kt            # User registration
│   ├── SignInScreen.kt            # Alternative authentication
│   └── HomeScreen.kt              # Main dashboard
├── viewmodel/
│   └── AuthViewModel.kt           # Authentication state management
└── ui/theme/
    └── Theme.kt                   # App theming
```

## Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- Android SDK 24 or higher
- Kotlin 1.9.0 or higher

### Installation

1. Clone the repository:
```bash
git clone https://github.com/yourusername/TheDairy.git
```

2. Open the project in Android Studio

3. Sync the project with Gradle files

4. Run the app on an emulator or physical device

### Building the Project

```bash
# Build debug version
./gradlew assembleDebug

# Build release version
./gradlew assembleRelease
```

## Dependencies

The project uses the following key dependencies:

```kotlin
// Navigation
implementation("androidx.navigation:navigation-compose:2.7.7")

// Icons Extended
implementation("androidx.compose.material:material-icons-extended:1.6.3")

// ViewModel
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
```

## Authentication Flow

1. **App Launch**: Splash screen displays for 2 seconds
2. **Login Options**: User can choose between:
   - Email/Password login
   - Create new account (Sign Up)
   - Alternative sign in methods
3. **Validation**: Real-time form validation
4. **Success**: Navigation to home screen
5. **Logout**: Returns to login screen

## Future Enhancements

- [ ] Backend integration with Firebase/API
- [ ] Real authentication with Firebase Auth
- [ ] Product catalog and shopping cart
- [ ] Order management system
- [ ] Payment integration
- [ ] Push notifications
- [ ] Offline support
- [ ] User profile management
- [ ] Delivery tracking
- [ ] Reviews and ratings

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Support

For support, email support@thedairy.com or create an issue in the repository.

---

**The Dairy** - Fresh dairy products at your doorstep! 🥛 