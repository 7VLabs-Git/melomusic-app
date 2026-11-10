# File: app/proguard-rules.pro
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*
-keep class com.melomusic.app.data.** { *; }
-keep class com.melomusic.app.UserPlaylist { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# Security Hardening: Strip all debug logging in release builds to prevent credential/URL leakage
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# AndroidX Security Crypto rules
-keep class androidx.security.crypto.** { *; }
