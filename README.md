# 🎭 ATV Digital Human - Android TV Virtual Assistant

> **AI-powered 3D virtual human assistant for Android TV/Google TV devices**
> 
> Multi-agent role system with restaurant scenario support (front desk, chef, waiter, manager)

[![Platform](https://img.shields.io/badge/platform-Android%20TV-blue.svg)](https://www.android.com/tv/)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)
[![API](https://img.shields.io/badge/AI-API--Ready-orange.svg)](#-configuration)

---

## ✨ Features

### 🎯 Core Capabilities
- **3D Virtual Human** - Real-time animated avatar displayed on large screen
- **Multi-Agent System** - Switch between different character roles dynamically
- **Restaurant Scenario** - Pre-built agents: Chef, Front Desk, Waiter, Manager
- **Voice-Ready** - D-pad navigation optimized for TV remote control
- **AI-Powered** - Integrates with OpenAI-compatible APIs for intelligent responses

### 📺 TV-Optimized Experience
- **D-Pad Navigation** - Full remote control support with focus management
- **Large Screen UI** - Designed for 10-foot user experience
- **High Contrast** - Accessible color scheme for living room viewing
- **Smooth Animations** - 60fps avatar rendering on supported devices

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────┐
│                 Android TV Device               │
├─────────────────────────────────────────────────┤
│                                                 │
│  ┌──────────┐  ┌──────────┐  ┌──────────────┐ │
│  │  Avatar  │  │  Chat UI │  │  Agent Menu  │ │
│  │ Renderer │  │  Module  │  │  Module      │ │
│  └────┬─────┘  └────┬─────┘  └──────┬───────┘ │
│       │             │               │          │
│  ┌────▼─────────────▼───────────────▼──────┐   │
│  │         Conversation Manager            │   │
│  │    (Handles context & role switching)   │   │
│  └──────────────────┬──────────────────────┘   │
│                     │                          │
│  ┌──────────────────▼──────────────────────┐   │
│  │           AI Agent Client               │   │
│  │    (OpenAI-compatible API integration)  │   │
│  └─────────────────────────────────────────┘   │
│                                                 │
└─────────────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────┐
│              External AI API                    │
│         (OpenAI / Claude / Custom)              │
└─────────────────────────────────────────────────┘
```

---

## 📦 Installation

### From Play Store (Recommended)
1. Open Google Play Store on your Android TV
2. Search for "ATV Digital Human"
3. Install and launch

### Manual APK Installation
1. Download `app-release-aligned-signed.apk` from releases
2. Transfer to TV via USB or network sharing
3. Enable "Unknown Sources" in Developer Options
4. Install using `adb install app-release-aligned-signed.apk`

### Build from Source
```bash
# Clone repository
git clone https://github.com/yourusername/atv-digital-human.git
cd atv-digital-human

# Build release APK
./gradlew assembleRelease

# The signed APK will be in:
# app/build/outputs/apk/release/app-release-aligned-signed.apk
```

---

## ⚙️ Configuration

### 1. Obtain API Key
Sign up for an OpenAI-compatible API service:
- **OpenAI**: [platform.openai.com](https://platform.openai.com)
- **Alternative**: Any OpenAI-compatible endpoint

### 2. Configure in App
1. Launch the app on your TV
2. Navigate to ⚙️ Settings (use D-pad)
3. Enter your API Key in the "AI API Key" field
4. Select your preferred model (gpt-4, gpt-3.5-turbo, etc.)
5. Choose default agent role

### 3. Agent Roles
Available pre-configured roles:

| Role | Emoji | Description |
|------|-------|-------------|
| Chef Wang | 👨‍🍳 | Recipe recommendations, cooking tips |
| Front Desk | 👩‍💼 | Reservations, general inquiries |
| Waiter Li | 🧑‍🍳 | Menu suggestions, dish introductions |
| Manager Zhang | 👨‍💼 | VIP service, feedback handling |

Custom roles can be added via JSON configuration in `app/src/main/assets/agents/`.

---

## 🎮 Controls

### Remote Navigation
- **Directional Pad**: Navigate between UI elements
- **OK/Select**: Confirm selection, send message
- **Back**: Return to previous screen
- **Menu**: Access additional options

### Voice Commands (Future)
- "Hey Digital, show me the menu"
- "Book a table for 4"
- "What's today's special?"

---

## 📱 Supported Devices

| Device Type | Requirements | Notes |
|-------------|--------------|-------|
| Android TV | API 23+ | Full feature support |
| Google TV | API 23+ | Optimized UI |
| Fire TV | API 23+ | Compatible |
| NVIDIA Shield | API 23+ | Best performance |

**Minimum Requirements:**
- Android 6.0 (API 23) or higher
- 2GB RAM recommended
- Internet connection for AI features

---

## 🔒 Privacy & Security

- **Data Encryption**: API keys stored using AES-256 encryption
- **No Telemetry**: We don't collect usage data
- **Local Processing**: Conversations stay on device unless sent to AI API
- **Transparent**: Full source code available under MIT License

See our [Privacy Policy](privacy_policy.html) and [Terms of Service](terms_of_service.html) for details.

---

## 🛠️ Development

### Project Structure
```
atv-digital-human/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/atvdigitalhuman/
│   │   │   ├── MainActivity.kt          # Entry point
│   │   │   ├── AvatarRenderer.kt        # 3D rendering
│   │   │   ├── ConversationManager.kt   # Chat logic
│   │   │   └── AgentClient.kt           # AI API client
│   │   ├── res/
│   │   │   ├── layout/                  # UI layouts
│   │   │   └── values/                  # Strings, colors
│   │   └── assets/
│   │       └── agents/                  # Role definitions
│   └── build.gradle.kts
├── screenshots/                         # Play Store assets
├── privacy_policy.html                  # Privacy policy
├── terms_of_service.html               # Terms of service
└── README.md                            # This file
```

### Tech Stack
- **Language**: Kotlin
- **Min SDK**: 23 (Android 6.0)
- **Target SDK**: 35 (Android 15)
- **Architecture**: MVVM
- **3D Rendering**: OpenGL ES 2.0
- **Networking**: Retrofit + OkHttp
- **Encryption**: AES-256 (javax.crypto)

### Building
```bash
# Clean build
./gradlew clean

# Debug build
./gradlew assembleDebug

# Release build (requires signing config)
./gradlew assembleRelease

# Run tests
./gradlew test
```

---

## 🚀 Roadmap

- [x] Basic 3D avatar rendering
- [x] Multi-agent role system
- [x] TV D-pad navigation
- [x] Play Store compliance
- [ ] Voice recognition integration
- [ ] Multi-language support (EN/ZH/JP)
- [ ] Custom avatar upload
- [ ] Social sharing features
- [ ] Offline mode with local LLM

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

Copyright (c) 2024 ATV Digital Human Contributors

---

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📧 Contact

For questions, support, or business inquiries:
- GitHub Issues: [Report a bug](https://github.com/yourusername/atv-digital-human/issues)
- Email: support@atvdigitalhuman.example.com

---

## 🙏 Acknowledgments

- Android TV team for the excellent platform
- OpenAI for the powerful language models
- All contributors who make this project possible
