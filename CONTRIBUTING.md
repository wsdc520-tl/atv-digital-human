# Contributing to ATV Digital Human

Thank you for your interest in contributing!

## Development Setup

### Prerequisites
- Android Studio Hedgehog(2023.1.1) or newer
- JDK 17+
- Android SDK 35(target) / 23(min)
- Gradle 8.2+

### Build Steps
```bash
# Clone repository
git clone https://github.com/YOUR_USERNAME/atv-digital-human.git
cd atv-digital-human

# Configure keystore (create keystore/release.jks)
# Edit local.properties with keystore paths

# Build Debug APK
./gradlew assembleDebug

# Build Release APK
./gradlew assembleRelease

# Sign and align APK
./gradlew bundleRelease
```

### Project Structure
```
app/src/main/java/com/digitalhuman/atv/
├── MainActivity.kt          # Main entry point
├── MainScreen.kt            # Compose UI
├── AgentRole.kt             # Role model
├── ChatMessage.kt           # Message model
├── CryptoUtils.kt           # Encryption utilities
├── agents/                  # AI Agent logic
│   └── AgentManager.kt
├── ui/                      # Compose UI components
└── rendering/               # Filament 3D rendering
```

## Code Style
- Kotlin coding conventions
- Compose-first UI approach
- MVVM architecture pattern

## Pull Request Process
1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open Pull Request

## Reporting Issues
- Use GitHub Issues
- Include: Android TV device model, Android version, reproduction steps
- Screenshots/videos welcome

## License
By contributing, you agree that your contributions will be licensed under MIT License.
