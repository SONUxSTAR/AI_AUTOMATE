# SecureSnap - TODO & Future Enhancements

This document lists known limitations, recommended hardening steps for a production release, and potential future features for the SecureSnap project.

## ❗ Important Limitations & Notes

-   **CameraX in Background Worker**: The current implementation of `CameraServiceImpl` uses a **placeholder/fake** method to "capture" a photo. Using CameraX in a `WorkManager` worker without a foreground service is highly unreliable on modern Android versions and is a common source of crashes and device-specific bugs.
    -   **Recommended Fix**: For a production-ready app, the `CaptureWorker` should start a short-lived **foreground service** to perform the camera capture. This is the Google-recommended approach for background camera access and is much more reliable.

-   **Device Admin Limitations**: The `README.md` and in-app text explain that the `DeviceAdminReceiver` for detecting failed unlocks is unreliable on Android 10+. The app-level lock screen is the primary, reliable fallback. This is a limitation of the Android OS, not a bug in the app.

-   **Stealth Mode (Hiding Icon)**: The method used to hide the app icon can sometimes have a noticeable delay or require a launcher restart to take effect. This behavior is dependent on the specific Android launcher being used.

## 🛡️ Security Hardening for Production

-   **SMTP Password Encryption**: The app currently stores the SMTP password in `SharedPreferences`. For a production app, this is **not secure**.
    -   **Required Fix**: The password should be encrypted using the `SecureStorageManager` (which uses the Android Keystore) before being saved to preferences. The `EmailAlertWorker` should then decrypt it just before use.

-   **ProGuard/R8 Obfuscation**: The provided `proguard-rules.pro` file is empty. For a production release, you should add rules to properly obfuscate the code, making it harder to reverse-engineer. You will need to add `-keep` rules for any classes that are serialized or accessed via reflection (like Room entities and the JavaMail library).
    -   **Example Rule for JavaMail**:
        ```
        -keep class com.sun.mail.** { *; }
        -keep class javax.activation.** { *; }
        ```

-   **Anti-Abuse Measures**:
    -   **Rate Limiting**: Implement rate limiting on capture triggers to prevent the app from filling up device storage or spamming email alerts if it's triggered repeatedly in a short period.
    -   **Max Events**: Consider adding a hard limit to the number of events that can be stored to prevent unbounded storage growth.

## ✨ Potential Future Enhancements

-   **Biometric Integration**:
    -   Allow users to protect the app's settings and event logs with their fingerprint or face unlock.
    -   Use biometric failure as an additional trigger for the app-level lock screen.

-   **More Alert Channels**:
    -   **Push Notifications**: Fully implement the Firebase integration for near real-time push notifications via FCM.
    -   **Other Services**: Add support for other alert services like Telegram, Discord webhooks, or Pushbullet.

-   **UI/UX Improvements**:
    -   **Onboarding Tutorial**: Create a more interactive, multi-page onboarding tutorial using a `ViewPager2`.
    -   **Theme Customization**: Allow the user to select different color themes.
    -   **Accessibility**: Perform a full accessibility audit to ensure compatibility with screen readers like TalkBack and support for dynamic font sizes.
    -   **Material You**: Add support for dynamic color theming based on the user's wallpaper on Android 12+.

-   **Advanced Features**:
    -   **Video Capture**: Add an option to record a short video clip instead of just a photo.
    -   **Audio Capture**: Record a short audio clip from the microphone.
    -   **"Fake Shutdown"**: Create a screen that mimics the device shutting down, while in reality, it's capturing data in the background.
    -   **Remote Wipe/Lock**: Integrate with Firebase Cloud Functions to allow for remote device wipe or lock commands (requires significant security considerations).
