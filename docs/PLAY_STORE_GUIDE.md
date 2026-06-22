# Play Store Publishing Guide for ATV Digital Human

## Pre-Publish Checklist

### ✅ Code Quality
- [x] ProGuard/R8 enabled (minifyEnabled=true)
- [x] Resources shrunk (shrinkResources=true)
- [x] No hardcoded secrets/API keys
- [x] All dependencies up-to-date
- [x] targetSdk=35 (Android 15)

### ✅ Security
- [x] API keys encrypted with Android Keystore
- [x] HTTPS-only network communication
- [x] No sensitive data in logs
- [x] Privacy Policy implemented
- [x] Terms of Service implemented

### ✅ Play Store Compliance
- [x] INTERNET permission declared
- [x] Data safety section prepared
- [x] Content rating questionnaire ready
- [x] App category selected (Education/Business)

### ✅ Assets Required
- [ ] App icon (512x512 PNG)
- [ ] Feature graphic (1024x500 PNG)
- [ ] Screenshots (minimum 2, recommended 8)
  - 1920x1080 for TV devices
  - Show: Home screen, Character selection, Chat interface, Settings
- [ ] Promotional video (optional, 720p+)

## App Store Listing

### Title
ATV Digital Human - AI Virtual Assistant

### Short Description
Interactive 3D virtual assistant with multi-agent AI characters for Android TV

### Full Description
Transform your Android TV into an intelligent virtual assistant experience. ATV Digital Human features:

✨ **3D Virtual Characters**: Beautiful animated digital humans powered by Google Filament
🤖 **Multi-Agent System**: Switch between different AI roles (Receptionist, Chef, Host, etc.)
🎙️ **Voice Interaction**: Natural conversation through voice commands
🔒 **Privacy First**: All API keys securely encrypted with Android Keystore
📺 **TV-Optimized**: Designed specifically for large screens with Leanback + Compose

Perfect for restaurants, hotels, retail stores, and home entertainment.

### Keywords
android tv, ai assistant, virtual human, digital avatar, chatbot, restaurant ai, voice assistant

## Data Safety Section

### Data Collected
- **API Keys**: Encrypted locally (not shared)
- **Conversation History**: Stored locally only
- **Usage Analytics**: Optional, anonymized

### Data Not Shared
- No personal data shared with third parties
- No advertising identifiers
- No user profiling

### Encryption
- All API keys encrypted with AES-256 via Android Keystore
- Network communications use HTTPS only
- Local storage uses Android's encrypted preferences

## Content Rating

### Questionnaire Answers
- Violence: No
- Fear: No
- Sexual Content: No
- Substance Use: No
- Gambling: No
- Interactive Elements: None (no social sharing, no in-app purchases)

### Estimated Age
Everyone (all ages)

## Publishing Steps

1. **Generate Signed Bundle/APK**
   ```bash
   ./gradlew assembleRelease
   ```

2. **Verify Signature**
   ```bash
   apksigner verify --verbose app-release-aligned-signed.apk
   ```

3. **Upload to Play Console**
   - Create new release (v1.0.0)
   - Upload APK/AAB
   - Fill in store listing
   - Complete data safety section
   - Submit for review

4. **Post-Submission**
   - Monitor review status (typically 1-3 days)
   - Respond to any reviewer questions
   - Track crash reports via Firebase Crashlytics (optional)

## Troubleshooting

### Rejection Reasons
- **Privacy Policy**: Ensure PrivacyPolicyFragment.kt is accessible from app settings
- **Data Collection**: Clearly document what data is collected and why
- **TV Optimization**: Verify leanback dependencies and TV-specific UI patterns

### Common Issues
- **ProGuard crashes**: Add `-keep` rules for reflection-heavy classes
- **Resource shrinking**: Test with `shrinkResources=false` if assets are removed
- **Signature verification**: Ensure consistent keystore across builds
