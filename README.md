# SecureSnap - Android Intruder Capture App

SecureSnap is a modern, open-source Android application designed to enhance the security of your device. Inspired by apps like CrookCatcher, it is built from scratch with Kotlin, Jetpack components, and a focus on privacy and modern Android practices. When a failed unlock attempt is detected, SecureSnap silently captures a photo, gathers device metadata, and sends you an alert.

## ✨ Features

-   **Intruder Detection**: Uses the Device Administrator API to detect failed PIN/password/pattern unlock attempts.
-   **Modern Android Fallback**: Includes an optional, in-app lock screen trigger for devices (Android 10+) where system-level detection is restricted.
-   **Silent Capture**: Takes a photo using the front or back camera without any sound or visible indicator.
-   **Rich Data Logging**: Records timestamp, approximate GPS location, battery level, and network status for each event.
-   **Secure Local Storage**: All captured photos are encrypted on-device using the Android Keystore system. Event metadata is stored in a local Room database.
-   **Email Alerts**: Sends a detailed email alert with the captured photo as an attachment via a user-configured SMTP server.
-   **High Configurability**: An extensive settings screen to enable/disable the app, configure triggers, set data retention policies, and manage alert channels.
-   **Stealth Mode**: Option to hide the app icon from the launcher. The app can then be opened by dialing a secret code (`##1234##`).
-   **Privacy Focused**: Comes with a clear privacy policy. All data is stored locally and sent only to services you configure.

## 🛠️ Tech Stack & Architecture

-   **Language**: 100% [Kotlin](https://kotlinlang.org/)
-   **Architecture**: MVVM (Model-View-ViewModel) with a modular structure (UI, Data, Domain, Services).
-   **Core**: [Jetpack](https://developer.android.com/jetpack) components:
    -   **UI**: [View Binding](https://developer.android.com/topic/libraries/view-binding), [Navigation Component](https://developer.android.com/guide/navigation), [ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel), [LiveData](https://developer.android.com/topic/libraries/architecture/livedata) & [StateFlow](https://developer.android.com/kotlin/flow/stateflow-and-sharedflow).
    -   **Data**: [Room](https://developer.android.com/training/data-storage/room) for local database, [EncryptedFile](https://developer.android.com/reference/androidx/security/crypto/EncryptedFile) for secure photo storage.
    -   **Background Processing**: [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager) for reliable, battery-efficient background tasks.
-   **Camera**: [CameraX](https://developer.android.com/training/camerax) (Note: see `TODO.md` regarding background limitations).
-   **Networking**: [JavaMail API for Android](https://javaee.github.io/javamail/) for sending SMTP alerts.

## 🚀 Getting Started

### Prerequisites

-   Android Studio (latest stable version)
-   Android SDK (API 34+)
-   An Android device or emulator running API 23+

### Build and Run

1.  **Clone the repository:**
    ```bash
    git clone <repository-url>
    ```
2.  **Open in Android Studio:**
    Open the cloned project directory in Android Studio. Gradle will automatically sync and download the necessary dependencies.

3.  **Build the APK:**
    You can build the debug APK directly from the command line:
    ```bash
    ./gradlew assembleDebug
    ```
    The APK will be located in `app/build/outputs/apk/debug/`.

4.  **Run the app:**
    Use Android Studio to run the app on a connected device or emulator.

### Testing on an Emulator

1.  **Set a Lock Screen**: In the emulator's settings (`Settings -> Security`), set up a PIN, password, or pattern.
2.  **Launch the App**: Run the app and complete the onboarding flow, granting all permissions and activating the Device Administrator.
3.  **Configure SMTP**: Go to Settings -> Email (SMTP) Settings and configure a valid SMTP server (see below).
4.  **Test Detection**: Lock the emulator screen. Enter the wrong PIN/password. The `CaptureWorker` will be triggered. Check the app's "Events Log" to see the new entry. An email alert should be sent shortly after.

## ⚙️ Configuration

### SMTP Email Alerts

To receive email alerts, you must configure an SMTP server.

**Example for Gmail:**

1.  **Generate an App Password**: Due to modern security standards, you cannot use your regular Google password. You must generate an "App Password" for SecureSnap.
    -   Go to your Google Account settings: [https://myaccount.google.com/](https://myaccount.google.com/)
    -   Navigate to `Security -> 2-Step Verification` (you must have this enabled).
    -   At the bottom, click on `App passwords`.
    -   Select "Mail" for the app and "Other (Custom name)" for the device. Name it "SecureSnap" and click `Generate`.
    -   Copy the 16-character password. This is what you will use in the app.

2.  **Enter Settings in SecureSnap:**
    -   **SMTP Host**: `smtp.gmail.com`
    -   **Port**: `465` (for SSL) or `587` (for TLS)
    -   **Username**: Your full Gmail address (e.g., `youremail@gmail.com`).
    -   **Password**: The 16-character App Password you just generated.
    -   **Recipient Email**: The email address where you want to receive alerts.

### App-level Lock Screen (Android 10+ Fallback)

On Android 10 and newer, Google has restricted the ability for apps to detect failed unlock attempts from the system lock screen. SecureSnap provides a reliable fallback method.

-   **How to enable**: Go to `Settings -> Trigger Configuration` and enable the "Use App-level Lock" switch.
-   **How it works**: When this is enabled, opening the SecureSnap app itself will first present you with a PIN entry screen. A failed attempt on *this* screen will trigger a capture. This ensures the app remains functional even with modern Android restrictions.

### Optional: Firebase Integration

This project is set up to easily add Firebase for cloud-based alerts (push notifications) and storage.

1.  Go to the [Firebase Console](https://console.firebase.google.com/) and create a new Android project.
2.  Register the app with the package name `com.securesnap`.
3.  Download the `google-services.json` file.
4.  Place the `google-services.json` file in the `app/` directory of this project.
5.  Uncomment the Firebase dependencies in `app/build.gradle.kts` and the placeholder code in the relevant classes (e.g., `CaptureWorker`).
6.  Rebuild the project.

## Troubleshooting

-   **Build Error with JavaMail**: Ensure the `packagingOptions` in `app/build.gradle.kts` correctly excludes the conflicting `META-INF` files.
-   **Email Not Sending**:
    -   Double-check your SMTP host, port, username, and password.
    -   Ensure your email provider (like Gmail) is not blocking the login attempt. Using an App Password is the most common solution.
    -   Check the Logcat in Android Studio for detailed error messages from the `EmailAlertWorker`.
-   **Cannot Uninstall App**: If you have enabled the Device Administrator, you must deactivate it before you can uninstall SecureSnap. Go to `Settings -> Advanced -> Uninstall Helper` in the app, which will take you to the correct system setting to deactivate it.

## ⚖️ License

This project is licensed under the Apache 2.0 License. See the [LICENSE](LICENSE) file for details.
