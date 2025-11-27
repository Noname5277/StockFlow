# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Basic ProGuard rules for Android
-keep class com.example.stockflow.model.** { *; }
-keep class com.example.stockflow.activities.** { *; }
-keep class com.example.stockflow.adapters.** { *; }

# Keep Gson working
-keepattributes Signature
-keepattributes *Annotation*
-keep class sun.misc.Unsafe { *; }
-keep class com.google.gson.stream.** { *; }

# Keep serializable models
-keepnames class com.example.stockflow.model.** { *; }

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile