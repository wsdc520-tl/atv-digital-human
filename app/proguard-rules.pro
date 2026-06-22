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
-keep class com.digitalhuman.atv.model.** { *; }
-keep class com.digitalhuman.atv.agent.** { *; }

# Keep CryptoUtils (Keystore encryption)
-keep class com.digitalhuman.atv.CryptoUtils { *; }

# Keep Compose UI components
-keep class com.digitalhuman.atv.MainActivity { *; }
-keep class com.digitalhuman.atv.MainScreen { *; }
-keep class com.digitalhuman.atv.AgentRole { *; }
-keep class com.digitalhuman.atv.ChatMessage { *; }

# Keep all @Composable functions
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
}

# Keep JSON serialization classes
-keepclassmembers class com.digitalhuman.agents.** {
    <fields>;
}
-keep class com.digitalhuman.agents.** { *; }
