# Keep class names readable for debugging
-keepnames class **

# Keep method names
-keepclassmembers class * {
    *;
}

# Print reports
-printmapping build/proguard-debug-mapping.txt
-printusage build/proguard-debug-usage.txt
