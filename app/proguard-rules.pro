# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# ============================================
# Retrofit - CRITICAL: Preserve generic type information
# This fixes "Call return type must be parameterized" error
# ============================================

# CRITICAL: Signature attribute MUST be kept to preserve generic type information
-keepattributes Signature
-keepattributes InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepattributes AnnotationDefault
-keepattributes Exceptions
-keepattributes *Annotation*

# Keep Retrofit Call with generic type parameters - DO NOT obfuscate
-keep class retrofit2.Call { *; }
-keep interface retrofit2.Call { *; }
-keep class retrofit2.Response { *; }
-keep interface retrofit2.http.* { *; }

# Keep all Retrofit interfaces with their generic signatures - DO NOT obfuscate
-keep interface org.staffrakho.data.api.ApiRequestRetrofitInterface { *; }
-keep interface org.staffrakho.data.api.ApiService { *; }

# CRITICAL: Keep ApiInterface wrapper class and ALL its methods
# This class wraps the Retrofit interface and must preserve method signatures
-keep class org.staffrakho.data.api.ApiInterface { *; }
-keepclassmembers class org.staffrakho.data.api.ApiInterface {
    <methods>;
    <fields>;
    <init>(...);
}
-keepnames class org.staffrakho.data.api.ApiInterface

# Keep the entire API package to prevent any obfuscation issues
-keep class org.staffrakho.data.api.** { *; }
-keep interface org.staffrakho.data.api.** { *; }

# Prevent obfuscation of Retrofit interface class names and methods
-keepnames interface org.staffrakho.data.api.ApiRequestRetrofitInterface
-keepnames interface org.staffrakho.data.api.ApiService
-keepnames class org.staffrakho.data.api.**
-keepnames interface org.staffrakho.data.api.**

# Keep all methods in Retrofit interfaces (prevents method name obfuscation)
-keepclassmembers interface org.staffrakho.data.api.ApiRequestRetrofitInterface { *; }
-keepclassmembers interface org.staffrakho.data.api.ApiService { *; }

# Keep Retrofit call adapters
-keep class retrofit2.CallAdapter { *; }
-keep class retrofit2.CallAdapter$* { *; }
-keep class retrofit2.DefaultCallAdapterFactory { *; }
-keep class retrofit2.DefaultCallAdapterFactory$* { *; }
-keep class retrofit2.Converter { *; }
-keep class retrofit2.Converter$* { *; }

# Keep Retrofit service methods with their return types - preserve generics
-keepclassmembers interface * {
    @retrofit2.http.* <methods>;
}

# Keep Retrofit classes
-keep class retrofit2.Retrofit { *; }
-keep class retrofit2.Retrofit$* { *; }
-keep class retrofit2.ServiceMethod { *; }
-keep class retrofit2.ServiceMethod$* { *; }
-keep class retrofit2.HttpServiceMethod { *; }
-keep class retrofit2.HttpServiceMethod$* { *; }
-keep class retrofit2.Utils { *; }

-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*

# ============================================
# Gson - Keep JsonObject for Retrofit responses
# ============================================

-keep class com.google.gson.** { *; }
-keep class com.google.gson.JsonObject { *; }
-keep class com.google.gson.JsonObject$* { *; }
-keep class * implements com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# ============================================
# CRITICAL: Keep ALL data models for Gson deserialization
# This fixes "Abstract classes can't be instantiated" error
# ============================================

# Keep ALL data models - DO NOT obfuscate (Gson needs to instantiate them)
-keepnames class org.staffrakho.data.models.** { *; }
-keep class org.staffrakho.data.models.** { *; }
-keepclassmembers class org.staffrakho.data.models.** { *; }

# CRITICAL: Keep BaseResponse class - Gson needs to instantiate it
-keep class org.staffrakho.data.models.BaseResponse { *; }
-keepclassmembers class org.staffrakho.data.models.BaseResponse {
    <init>();
    <init>(...);
    <fields>;
    <methods>;
}
-keepnames class org.staffrakho.data.models.BaseResponse

# Ensure all data models can be instantiated by Gson (preserve constructors)
-keepclassmembers class org.staffrakho.data.models.** {
    <init>();
    <init>(...);
}

# Keep all fields in data models (Gson needs them for deserialization)
-keepclassmembers class org.staffrakho.data.models.** {
    <fields>;
}

# ============================================
# Language/Locale Support - CRITICAL for release builds
# This fixes language switching not working in release mode
# ============================================

# Keep BaseApplication and locale-related methods
-keep class org.staffrakho.view.BaseApplication { *; }
-keepclassmembers class org.staffrakho.view.BaseApplication {
    *;
}

# Keep SessionManager locale methods - CRITICAL
-keep class org.staffrakho.utility.SessionManager { *; }
-keepclassmembers class org.staffrakho.utility.SessionManager {
    *;
}
-keepnames class org.staffrakho.utility.SessionManager

# Keep BaseActivity and BaseFragment locale methods
-keep class org.staffrakho.utility.BaseActivity { *; }
-keep class org.staffrakho.utility.BaseFragment { *; }
-keepclassmembers class org.staffrakho.utility.BaseActivity {
    *;
}
-keepclassmembers class org.staffrakho.utility.BaseFragment {
    *;
}
-keepnames class org.staffrakho.utility.BaseActivity
-keepnames class org.staffrakho.utility.BaseFragment

# CRITICAL: Keep attachBaseContext method in BaseActivity
-keepclassmembers class org.staffrakho.utility.BaseActivity {
    android.content.Context attachBaseContext(android.content.Context);
}

# Keep IdentityActivity - language switching screen
-keep class org.staffrakho.view.activity.IdentityActivity { *; }
-keepclassmembers class org.staffrakho.view.activity.IdentityActivity {
    *;
}
-keepnames class org.staffrakho.view.activity.IdentityActivity

# Preserve Locale and Configuration classes
-keep class java.util.Locale { *; }
-keep class android.content.res.Configuration { *; }
-keep class android.content.Context { *; }

# Keep locale related classes - CRITICAL for resource loading
-keep class android.content.res.Resources { *; }
-keep class android.content.res.AssetManager { *; }

# Keep LocaleHelper - CRITICAL for language switching
-keep class org.staffrakho.utility.LocaleHelper { *; }
-keepclassmembers class org.staffrakho.utility.LocaleHelper {
    *;
}
-keepclassmembers class android.content.Context {
    android.content.Context createConfigurationContext(android.content.res.Configuration);
}

# Keep all methods that use locale switching
-keepclassmembers class * {
    void setLocale(java.lang.String);
    void updateBaseContextLocale(android.content.Context);
    android.content.Context createConfigurationContext(android.content.res.Configuration);
    android.content.Context attachBaseContext(android.content.Context);
}

# CRITICAL: Keep setLocale methods with any parameters (for programmatic locale changes)
# This preserves methods like: Locale.setDefault(locale) and custom setLocale implementations
-keepclassmembers class * {
    public void setLocale(...);
}

# CRITICAL: Keep attachBaseContext method in all activities
-keepclassmembers class * extends android.app.Activity {
    android.content.Context attachBaseContext(android.content.Context);
}

# Preserve SharedPreferences for locale storage
-keep class android.content.SharedPreferences { *; }
-keep class android.content.SharedPreferences$Editor { *; }

# Keep all string resources to prevent locale resources from being stripped
-keepclassmembers class **.R$string {
    public static <fields>;
}

# Keep all locale-specific resources
# NOTE: This is specific to R classes, not all classes - this is safe
-keep class **.R$* { *; }

# ============================================
# IMPORTANT: COMMON MISTAKES TO AVOID
# ============================================
# ❌ DO NOT use overly broad rules like these - they can confuse resource shrinking:
#    -keepnames class **
#    -keep class ** { *; }
# These rules prevent R8 from properly analyzing and shrinking unused resources.
# Always use specific package/class patterns instead (e.g., org.staffrakho.data.models.**)
# ============================================

# ============================================
# Suppress warnings for optional SSL/TLS security providers
# These are referenced by OkHttp's platform detection code but are not required at runtime.
# OkHttp gracefully handles missing providers and falls back to Android's default SSL implementation.
# ============================================

-dontwarn org.bouncycastle.jsse.BCSSLParameters
-dontwarn org.bouncycastle.jsse.BCSSLSocket
-dontwarn org.bouncycastle.jsse.provider.BouncyCastleJsseProvider
-dontwarn org.conscrypt.Conscrypt$Version
-dontwarn org.conscrypt.Conscrypt
-dontwarn org.conscrypt.ConscryptHostnameVerifier
-dontwarn org.openjsse.javax.net.ssl.SSLParameters
-dontwarn org.openjsse.javax.net.ssl.SSLSocket
-dontwarn org.openjsse.net.ssl.OpenJSSE