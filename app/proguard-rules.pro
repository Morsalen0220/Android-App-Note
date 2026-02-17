# Keep model classes
-keep class com.yourpackage.noteslite.data.** { *; }

# Keep Google Auth classes
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# Remove logging
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}

# Optimize
-optimizationpasses 5
-overloadaggressively
-repackageclasses ''
-allowaccessmodification