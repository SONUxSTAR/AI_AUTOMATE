# SecureSnap - TODO & Future Improvements

This document lists potential features, improvements, and hardening steps that could be taken to enhance the SecureSnap application.

## High Priority / Core Functionality

-   **[ ] Implement Alternative Trigger for Modern Android**: The `DeviceAdminReceiver`'s `onPasswordFailed()` is unreliable on Android 10+. A high-priority task is to implement the fallback "app-level lock screen" mentioned in the original requirements. This would involve creating a custom lock screen that the user can optionally enable, which would give the app a 100% reliable way to detect failed attempts.
-   **[ ] Full Implementation of Alert Channels**: The `CaptureWorker` currently has a placeholder comment for triggering alerts. This needs to be connected to a system that queues and manages sending alerts, potentially with retry logic.
-   **[ ] Onboarding Flow**: Create a first-run experience that guides the user through granting permissions (Camera, Location) and activating Device Admin, explaining why each is necessary.

## Security Hardening

-   **[ ] Root Detection**: Add a check to detect if the device is rooted. If it is, warn the user that the app's security cannot be guaranteed, as a root user could bypass its protections.
-   **[ ] Anti-Tampering**: Implement checks to ensure the app hasn't been modified or repackaged (e.g., signature verification).
-   **[ ] Obfuscate Sensitive Strings**: While passwords are encrypted, other strings in the app (like server URLs or API keys if they were used) could be further obfuscated.
-   **[ ] More Granular Foreground Service Notifications**: Improve the foreground service notifications to be more descriptive about what the app is doing (e.g., "Capturing photo...", "Getting location...", "Sending alert...").

## Feature Enhancements

-   **[ ] Secret Code to Launch**: For "Stealth Mode", implement a way to launch the app by dialing a secret code (e.g., `*#*#1234#*#*`) from the phone's dialer. This requires another `BroadcastReceiver`.
-   **[ ] Video Capture**: Add an option to capture a short video clip instead of just a photo.
-   **[ ] More Alert Channels**: Implement additional alert channels, such as:
    -   SMS alerts (using `SmsManager`)
    -   Telegram, Signal, or Discord bots
    -   Push notifications via a service like Pushover or Gotify.
-   **[ ] Remote Wipe/Lock Commands**: A more advanced feature would be to allow the user to send a command (e.g., via a special email or SMS) to remotely lock the device or wipe its data. This requires significantly more permissions and security considerations.
-   **[ ] Auto-Delete Policy**: Implement the logic for the "Auto-delete Events" setting, allowing users to have events older than a certain number of days automatically removed from the database and storage.

## UI/UX Improvements

-   **[ ] Real Map View**: In the `EventDetailActivity`, replace the location text with a real, interactive `MapView` (e.g., from Google Maps or OpenStreetMap) to show a pin at the captured location. This would require setting up an API key.
-   **[ ] Better Error Handling**: Provide more specific feedback to the user when something fails (e.g., "SMTP Host not found," "Invalid password," "Could not get a location fix").
-   **[ ] Dark Mode Polish**: Review and polish all UI elements for a more consistent and appealing look in dark mode.
-   **[ ] Tablet Layouts**: Create dedicated layouts for tablets to make better use of the larger screen space (e.g., a two-pane view for the event list and detail).

## Play Store Submission Checklist

-   **[ ] Finalize App Icon and Branding**: Replace the placeholder icon with a final, polished logo.
-   **[ ] Add Privacy Policy URL**: Add a link to the `privacy_policy.md` (hosted online) in the app's settings and in the Google Play Console listing.
-   **[ ] Review Dependencies**: Check for any outdated dependencies and update them. Ensure all licenses of third-party libraries are compatible.
-   **[ ] Proguard/R8 Testing**: Thoroughly test the release build of the app with Proguard/R8 enabled to ensure no critical code has been stripped away.
-   **[ ] App Bundle Generation**: Generate an Android App Bundle (`.aab`) for submission, not an APK.
-   **[ ] Fill out Data Safety Section**: Carefully and accurately fill out the Data Safety section in the Google Play Console, detailing what data is collected, why, and whether it's shared.
