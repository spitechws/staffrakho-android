# StaffRakho Android App - Architecture Overview

## Project Information
- **App Name**: staffRakho (ApanaJob)
- **Package Name**: com.apanajob
- **Version**: 1.019 (versionCode: 19)
- **Target SDK**: 35 (Android 15)
- **Min SDK**: 24 (Android 7.0)
- **Language**: Kotlin
- **Build System**: Gradle with Kotlin DSL

## Architecture Pattern
- **MVVM (Model-View-ViewModel)** architecture
- Repository pattern for data layer
- ViewBinding and DataBinding enabled
- Navigation Component for fragment navigation

## Project Structure

### Package Organization
```
com.apanajob/
├── data/
│   ├── api/              # API interfaces and Retrofit setup
│   ├── models/           # Data models
│   └── repository/       # Repository classes
├── utility/              # Base classes and utilities
├── view/
│   ├── activity/         # Activities
│   ├── fragment/         # Fragments
│   ├── adapter/          # RecyclerView adapters
│   └── customView/       # Custom views
└── viewModel/            # ViewModels
```

## Key Components

### Activities
1. **SplashActivity** - Entry point, handles app initialization and routing
2. **IdentityActivity** - User type selection (Job Seeker/Employer)
3. **OnBoardingActivity** - Onboarding screens
4. **AuthActivity** - Authentication container
5. **JobseekerHomeActivity** - Main activity for job seekers
6. **EmployerHomeActivity** - Main activity for employers
7. **ChatActivity** - Messaging interface
8. **OpenProfileActivity** - Profile viewing

### Base Classes
- **BaseActivity**: Common functionality for all activities
  - Session management
  - Error dialogs
  - Locale management
  - Response validation
- **BaseFragment**: Common functionality for all fragments
  - Similar utilities as BaseActivity
  - Date picker helper
  - HTML to plain text conversion

### ViewModels
1. **AuthViewModel** - Authentication operations
2. **JobSeekerViewModel** - Job seeker specific operations
3. **EmployerViewModel** - Employer specific operations
4. **CommonViewModel** - Shared operations

### Repositories
1. **AuthRepository** - Authentication API calls
2. **JobSeekerRepository** - Job seeker API calls
3. **EmployerRepository** - Employer API calls
4. **CommonRepository** - Common API calls

### Data Models
- BaseResponse<T> - Generic API response wrapper
- SingleLiveEvent<T> - Single-use LiveData events
- UserProfileDataModel
- JobDataModel
- ChatMessage
- AppliedJobDataModel
- And more...

## Navigation Structure

### Job Seeker Navigation (job_seeker_nav.xml)
- HomeScreen (Dashboard)
- AppliedJobScreen
- MessageScreen
- MenuScreen
- JobDetailsScreen
- SearchJobScreen
- ProfileScreen
- RecentJobsFragment
- NewJobsFragment
- FavouriteFragment
- CompanyDetailFragment
- CMSScreen
- FeedbackScreen
- PDFScreen

### Employer Navigation (employer_nav.xml)
- HomeScreen (Dashboard)
- SearchEmployeeScreen
- PostJobScreen
- ApplicantsScreen
- UserProfileViewScreen
- VisitedProfileFragment
- NewProfileFragment
- ShortListedProfileFragment
- MessageScreen
- MenuScreen
- ProfileScreen
- CMSScreen
- FeedbackScreen
- AccountSettingFragment
- PDFScreen

### Auth Navigation (auth_nav.xml)
- SignInFragment
- RegisterFragment
- OtpVerificationScreen
- ForgetPasswordFragment
- ResetPasswordScreen

## API Integration

### Network Stack
- **Retrofit 2.9.0** for REST API calls
- **OkHttp** with custom logging interceptor
- **Gson** for JSON serialization
- Base URL: `https://staffrakho.com/api/`
- Media Base URL: `https://staffrakho.com/`

### API Services
- **ApiService** - Modern Retrofit interface
- **ApiInterface** - Legacy API wrapper class
- **ApiRequestRetrofitInterface** - Retrofit interface definitions
- **RetrofitClient** - Retrofit instance with custom interceptors

### Features
- Custom logging interceptor for request/response logging
- 40-second timeouts for all operations
- Retry on connection failure
- Bearer token authentication

## Firebase Integration

### Services Used
- **Firebase Authentication** - Social login (Google)
- **Firebase Cloud Messaging** - Push notifications
- **Firebase Analytics** - App analytics
- **Firebase Crashlytics** - Crash reporting
- **Firebase In-App Messaging**

### Configuration
- Project ID: `apanajob-new`
- Package: `com.apanajob`
- Configured via `google-services.json`

## Key Features

### User Types
1. **Job Seeker (seeker)**
   - Browse jobs
   - Apply for jobs
   - Save favorite jobs
   - View company details
   - Manage profile
   - Chat with employers

2. **Employer (employer)**
   - Post jobs
   - Search candidates
   - View applications
   - Manage job listings
   - Chat with job seekers
   - View candidate profiles

### Authentication
- Email/Phone + Password login
- Social login (Google)
- OTP verification
- Password reset functionality
- User registration with OTP

### Localization
- English (default)
- Hindi support
- Locale management via SessionManager

### Session Management
- **SessionManager** class handles:
  - User authentication tokens
  - User type (seeker/employer)
  - User profile data
  - Language preferences
  - Job IDs and navigation state

## Dependencies

### Core Android
- androidx.core:core-ktx:1.13.1
- androidx.appcompat:appcompat:1.7.0
- com.google.android.material:material:1.12.0
- androidx.constraintlayout:constraintlayout:2.1.4

### Networking
- retrofit2:retrofit:2.9.0
- retrofit2:converter-gson:2.9.0
- com.google.code.gson:gson:2.10.1
- okhttp3:logging-interceptor:4.9.1

### Image Loading
- com.github.bumptech.glide:glide:4.14.2
- com.github.dhaval2404:imagepicker:2.1

### Navigation
- androidx.navigation:navigation-fragment-ktx:2.7.7

### Firebase
- Firebase BOM:33.1.2
- firebase-auth:23.0.0
- firebase-messaging-ktx:24.0.0
- firebase-crashlytics
- firebase-analytics
- firebase-inappmessaging-ktx:21.0.0

### UI Components
- com.github.ozcanalasalvar:otpview:2.0.1
- androidx.swiperefreshlayout:swiperefreshlayout:1.1.0
- com.intuit.sdp:sdp-android:1.0.6 (Scalable DP)
- com.intuit.ssp:ssp-android:1.0.6 (Scalable SP)

### Other
- com.github.barteksc:android-pdf-viewer:2.8.2

## Build Configuration

### Build Features
- ViewBinding enabled
- DataBinding enabled
- Kotlin KAPT for annotation processing

### ProGuard
- Minification disabled in release builds
- ProGuard rules file present but minimal

### Lint
- Lint errors don't abort build
- Release build checks disabled

## Permissions

### Required Permissions
- INTERNET
- ACCESS_NETWORK_STATE
- READ_EXTERNAL_STORAGE (API ≤32)
- WRITE_EXTERNAL_STORAGE (API ≤32)

### Note on Media Permissions
- **READ_MEDIA_IMAGES/READ_MEDIA_VIDEO permissions have been removed** to comply with Google Play's Photo and Video Permissions policy
- The app now uses Android Photo Picker (API 33+) or ACTION_GET_CONTENT (older versions) for gallery image selection
- These approaches do not require READ_MEDIA_IMAGES permission
- Camera functionality still uses ImagePicker library (camera doesn't require READ_MEDIA_IMAGES permission)

### Queries
- WhatsApp package queries for sharing functionality

## Key Utilities

### AppConstant
- API endpoints
- User type constants
- Screen navigation constants
- Filter parameters

### AppHelper
- Network availability checks
- Various helper functions

### ValidationData
- Input validation utilities

### MediaUtility
- Media handling utilities (Java class)

## Adapters
- ApplicantsAdapter
- CategoryAdapter
- ChatAdapter
- DashboardCounterAdapter
- FamilyRelationAdapter
- JobsListAdapter
- MessageChannelAdapter
- OnBoardingAdapter
- PostJobAdapter
- UserProfileAdapter
- WorkExperienceAdapter

## Bottom Sheets
- CandidateFilterBottomSheet
- EmployerProfileEditBottomSheet
- FamilyMemberBottomSheet
- JobFilterBottomSheet
- JobManageBottomSheet
- JobSeekerProfileEditBottomSheet
- WorkExperienceBottomSheet

## Resources

### Layouts
- 69+ layout XML files
- Organized by feature

### Drawables
- Extensive drawable resources
- Custom icons and backgrounds
- Vector drawables

### Strings
- English strings (default)
- Hindi strings (values-hi)

### Themes
- Theme.ApanaJob
- Night mode support

## Testing
- JUnit for unit tests
- AndroidX Test for instrumentation tests
- Espresso for UI tests

## Code Quality
- SonarQube configuration present
- Project key: staffrakho-android

## Notable Implementation Details

1. **Dual API Interface Pattern**: Both modern ApiService and legacy ApiInterface exist
2. **Custom Logging**: Detailed request/response logging via custom interceptors
3. **Session Management**: SharedPreferences-based session management
4. **Navigation**: Fragment-based navigation with separate graphs per user type
5. **Error Handling**: Centralized error handling in BaseActivity/BaseFragment
6. **Locale Support**: Runtime locale switching for English/Hindi
7. **WhatsApp Integration**: Package queries suggest WhatsApp sharing functionality

## App Flow

1. **SplashActivity** → Checks session → Routes to:
   - IdentityActivity (if not logged in)
   - JobseekerHomeActivity (if job seeker)
   - EmployerHomeActivity (if employer)

2. **IdentityActivity** → User selects type → OnBoardingActivity

3. **OnBoardingActivity** → User selects Job Seeker or Employer → AuthActivity

4. **AuthActivity** → Handles authentication flows → Routes to respective home activity

5. **Home Activities** → Container for fragments with bottom navigation

## Security Notes
- Cleartext traffic enabled (usesCleartextTraffic="true")
- Bearer token authentication
- OTP-based registration
- Session management via SharedPreferences

