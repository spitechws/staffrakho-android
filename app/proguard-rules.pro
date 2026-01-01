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

# Keep all string resources to prevent locale resources from being stripped
-keepclassmembers class **.R$string {
    public static <fields>;
}

# Keep all locale-specific resources
-keep class **.R$* { *; }

# Firebase Crashlytics
-keepattributes SourceFile,LineNumberTable
-keep public class * extends java.lang.Exception
-keep class com.google.firebase.crashlytics.** { *; }
-dontwarn com.google.firebase.crashlytics.**

# Firebase Analytics
-keep class com.google.firebase.analytics.** { *; }
-keep class com.google.android.gms.measurement.** { *; }
-dontwarn com.google.firebase.analytics.**
-dontwarn com.google.android.gms.measurement.**

# Retrofit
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
# This prevents obfuscation of interface names and methods
-keep interface com.apanajob.data.api.ApiRequestRetrofitInterface { 
    *; 
}
-keep interface com.apanajob.data.api.ApiService { 
    *; 
}

# Keep the entire API package to prevent any obfuscation issues
# DO NOT obfuscate anything in the API package
-keep class com.apanajob.data.api.** { *; }
-keep interface com.apanajob.data.api.** { *; }

# Prevent obfuscation of Retrofit interface class names and methods
-keepnames interface com.apanajob.data.api.ApiRequestRetrofitInterface
-keepnames interface com.apanajob.data.api.ApiService
-keepnames class com.apanajob.data.api.**
-keepnames interface com.apanajob.data.api.**

# Ensure generic signatures are preserved for API interfaces
# The Signature attribute (already set above) preserves generic type information

# Keep all methods in Retrofit interfaces (prevents method name obfuscation)
-keepclassmembers interface com.apanajob.data.api.ApiRequestRetrofitInterface { 
    *; 
}
-keepclassmembers interface com.apanajob.data.api.ApiService { 
    *; 
}

# Keep Retrofit call adapters
-keep class retrofit2.CallAdapter { *; }
-keep class retrofit2.CallAdapter$* { *; }
-keep class retrofit2.DefaultCallAdapterFactory { *; }
-keep class retrofit2.DefaultCallAdapterFactory$* { *; }
-keep class retrofit2.Converter { *; }
-keep class retrofit2.Converter$* { *; }

# Keep Retrofit service methods with their return types - preserve generics
# Remove allowobfuscation to preserve method signatures
-keepclassmembers interface * {
    @retrofit2.http.* <methods>;
}

# Keep all methods in Retrofit interfaces to preserve generic signatures
# Using * instead of <methods> to ensure full method signatures are preserved
-keepclassmembers interface com.apanajob.data.api.ApiRequestRetrofitInterface {
    *;
}
-keepclassmembers interface com.apanajob.data.api.ApiService {
    *;
}

# Explicitly keep Call interface with generic type parameter support
-keep interface retrofit2.Call
-keep class retrofit2.Call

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

# Gson - Keep JsonObject to preserve generic type parameters
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn sun.misc.**
-keep class com.google.gson.** { *; }
-keep class com.google.gson.JsonObject { *; }
-keep class com.google.gson.JsonObject$* { *; }
-keep class * implements com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Glide
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule {
 <init>(...);
}
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}
-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder {
  *** rewind();
}

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Suppress warnings for optional SSL/TLS security providers
# These are referenced by some libraries but not required at runtime
-dontwarn org.bouncycastle.jsse.BCSSLParameters
-dontwarn org.bouncycastle.jsse.BCSSLSocket
-dontwarn org.bouncycastle.jsse.provider.BouncyCastleJsseProvider
-dontwarn org.conscrypt.Conscrypt$Version
-dontwarn org.conscrypt.Conscrypt
-dontwarn org.conscrypt.ConscryptHostnameVerifier
-dontwarn org.openjsse.javax.net.ssl.SSLParameters
-dontwarn org.openjsse.javax.net.ssl.SSLSocket
-dontwarn org.openjsse.net.ssl.OpenJSSE
