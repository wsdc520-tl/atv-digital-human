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

# Keep CryptoUtils (Keystore encryption)
-keep class com.example.digitalhuman.CryptoUtils { *; }

# Keep Compose UI components
-keep class com.example.digitalhuman.MainActivity { *; }
-keep class com.example.digitalhuman.MainScreen { *; }
-keep class com.example.digitalhuman.AgentRole { *; }
-keep class com.example.digitalhuman.ChatMessage { *; }

# Keep all @Composable functions
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
}
