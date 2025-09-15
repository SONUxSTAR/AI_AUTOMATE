# SecureSnap - Anti-Theft & Intruder Capture

SecureSnap is a from-scratch, original Android application designed to enhance device security by capturing information about unauthorized access attempts. When a wrong PIN, password, or pattern is entered, SecureSnap silently takes a photo, records the location, and sends you an alert.

This project was built to demonstrate modern Android development practices, including Kotlin, Jetpack components (ViewModel, WorkManager, Room, CameraX), and a clean, modular architecture.

## Features

-   **Intruder Detection**: Detects failed unlock attempts using the Device Administrator API.
-   **Silent Capture**: On a failed attempt, silently captures a photo from the front-facing camera.
-   **Rich Data Collection**: Records a timestamp, approximate GPS location (if permitted), device battery level, and network status for each event.
-   **Local Storage**: All captured events (photo + metadata) are stored securely in the app's private storage and logged in a local Room database.
-   **Email Alerts**: Can be configured to send an immediate email alert with the event details and the captured photo as an attachment.
-   **Secure Configuration**: All sensitive information, such as your email password for SMTP, is encrypted and stored securely on-device using the Android Keystore system.
-   **Event History**: Browse all captured events directly within the app.
-   **Stealth Mode**: An experimental feature to hide the app's icon from the launcher for discretion.

---

## Screenshot

Here is a sample of the event detail screen, showing a captured photo and the associated metadata.

```xml
<!-- This is a mock XML layout representing a screenshot -->
<ScrollView
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">

        <ImageView
            android:layout_width="match_parent"
            android:layout_height="300dp"
            android:background="#CCCCCC"
            android:scaleType="center"
            android:src="@drawable/ic_placeholder_logo" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="Timestamp"
            android:textAppearance="?attr/textAppearanceSubtitle1" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="September 14, 2025 at 11:17 PM" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="Location"
            android:textAppearance="?attr/textAppearanceSubtitle1" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Lat: 37.422, Lon: -122.084" />

    </LinearLayout>
</ScrollView>
```

---

## Getting Started

### Prerequisites

-   Android Studio Iguana | 2023.2.1 or newer
-   Android SDK 34
-   An Android device or emulator running API 23+

### Building the Project

1.  Clone the repository:
    ```bash
    git clone https://github.com/your-username/securesnap.git
    ```
2.  Open the project in Android Studio.
3.  Let Gradle sync the dependencies.
4.  Build the debug version of the app using the command line:
    ```bash
    ./gradlew assembleDebug
    ```
    Or, use the "Build" menu in Android Studio.

### Installing and Running

1.  Connect an Android device or start an emulator.
2.  Run the app from Android Studio.
3.  The app will install and launch.

---

## Configuration

### 1. Initial Setup & Permissions

On the first run, the app will be disabled. To enable it:

1.  Go to the app's **Settings** screen (top-right menu).
2.  Tap the **"Enable SecureSnap"** switch.
3.  You will be taken to a system screen to activate **Device Administrator** permission. This is required for the app to monitor login attempts. Tap **"Activate"**.
4.  Grant any other runtime permissions the app requests (Camera, Location).

**IMPORTANT NOTE ON MODERN ANDROID:** The ability for apps to detect failed PIN/pattern/password attempts has been heavily restricted since Android 10 for privacy reasons. While SecureSnap implements the official `DeviceAdminReceiver` API, its `onPasswordFailed()` callback may not trigger reliably on all modern devices or with all screen lock types. For guaranteed functionality on older devices it should work as expected. The `TODO.md` file contains suggestions for alternative trigger mechanisms for modern Android.

### 2. Setting Up Email Alerts

To receive email alerts, you must configure your SMTP server settings.

1.  Go to **Settings -> Alert Channels**.
2.  Enable the **"Enable Email Alerts"** switch.
3.  Fill in the following details for your email provider:
    -   **SMTP Host**: e.g., `smtp.gmail.com`
    -   **SMTP Port**: e.g., `587` (for TLS) or `465` (for SSL)
    -   **SMTP Username**: Your full email address (e.g., `you@gmail.com`)
    -   **SMTP Password**: Your email password or an **app-specific password**.
        -   **Gmail Users**: You MUST generate an "App Password" from your Google Account security settings. Your regular password will not work due to Google's security policies.
    -   **Recipient Email**: The email address where you want to receive the alerts.

Your password is encrypted and stored securely in the Android Keystore.

### 3. (Optional) Firebase Integration

The project is structured to support Firebase alerts as an optional module.

1.  Go to the [Firebase Console](https://console.firebase.google.com/) and create a new Android project.
2.  Download the `google-services.json` file.
3.  Place the `google-services.json` file in the `app/` directory of this project.
4.  Uncomment the line `include(":features:firebase-alerter")` in your `settings.gradle.kts` file.
5.  Sync the project with Gradle.
6.  The Firebase alert channel can now be implemented in the new module.

---

## Testing

You can run the provided tests to verify functionality.

-   **Unit Tests**: Run from the command line or Android Studio. These test the ViewModels and do not require a device.
    ```bash
    ./gradlew testDebugUnitTest
    ```
-   **Instrumentation Tests**: These tests must run on a device or emulator.
    ```bash
    ./gradlew connectedDebugAndroidTest
    ```

---

## Important: Uninstalling the App

Because SecureSnap is a Device Administrator, you **cannot** uninstall it directly. You must first deactivate its admin privileges.

1.  Go to your phone's **Settings -> Security -> Device admin apps**.
2.  Find **SecureSnap** in the list and tap on it.
3.  Select **"Deactivate"**.
4.  You can now uninstall the app as you normally would.

---

## License

This project is licensed under the Apache 2.0 License. See the [LICENSE](LICENSE) file for details.

This is an original work. It does not contain any copyrighted code or assets from any other application. All branding, code, and resources were created from scratch for this project.
