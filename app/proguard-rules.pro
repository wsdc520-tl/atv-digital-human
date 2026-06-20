# Retrofit
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keepattributes Signature
-keepattributes Exceptions

# OkHttp
-dontwarn okhttp3.**
-keep class okhttp3.** { *; }

# Gson
-keepattributes Signature
-keepattributes Annotations
-keep class com.google.gson.examples.android.model.** { *; }

# Filament 3D
-dontwarn com.google.android.filament.**
-keep class com.google.android.filament.** { *; }

# Keep model classes
-keep class com.example.digitalhuman.model.** { *; }
-keep class com.example.digitalhuman.agent.** { *; }
