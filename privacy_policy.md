# Privacy Policy for SecureSnap

**Last Updated:** 2025-09-16

Thank you for using SecureSnap. This privacy policy outlines how SecureSnap collects, uses, and protects your information. Our core principle is that **your data is yours**. The app is designed to store your data locally on your device and only share it with services that you explicitly configure.

## Data We Collect

When a security event is triggered (like a failed unlock attempt), SecureSnap collects the following information:

1.  **Photographs**: A photo is taken using your device's camera.
2.  **Location Data**: The approximate geographical location (latitude and longitude) of your device at the time of the event. This is only collected if you grant location permissions.
3.  **Device Metadata**:
    -   The timestamp of the event.
    -   The battery level of your device.
    -   The network status of your device (e.g., "WIFI" or "Mobile").

## How We Store Your Data

All data collected by SecureSnap is stored **locally and securely on your device**.

-   **Photos**: Captured photos are encrypted using the strong AES-256-GCM encryption standard, backed by the Android Keystore System. This means the photos are unreadable without your device's screen lock (PIN, pattern, or password).
-   **Metadata**: Event details (location, timestamp, etc.) are stored in a local Room database, which is part of the app's private, sandboxed storage. This data is not accessible by other apps on your device.

## How We Use and Share Your Data

SecureSnap **does not** automatically share your data with us or any third parties. The app's purpose is to alert *you* about potential security breaches.

You have the option to configure alert channels, which will transmit data off your device:

-   **Email (SMTP)**: If you configure the email alert feature, the app will send an email containing the captured photo and event metadata to the recipient address you specify. This data is transmitted via the SMTP server you provide. We do not have access to your SMTP credentials or the contents of these emails.
-   **Firebase (Optional)**: If you choose to enable the optional Firebase integration, event data will be uploaded to your own private Firebase project (Firestore for metadata, Firebase Storage for photos). The privacy of this data is governed by your own Firebase project settings and Google's Privacy Policy.

## Your Rights and Data Control

You have complete control over your data.

-   **Access and View**: You can view all captured events and their associated data at any time within the app.
-   **Deletion**: You can manually delete individual events or all events from within the app. You can also configure an auto-delete policy to have events automatically removed after a certain number of days.
-   **Export**: While a direct export feature is not yet implemented, all data is stored on your device. You can manually save photos from the detail screen.
-   **Permissions**: You can revoke any granted permissions (Camera, Location) at any time through your device's system settings. Doing so will limit the app's ability to collect data.

## Children's Privacy

SecureSnap is not intended for use by children under the age of 13. We do not knowingly collect any personal information from children.

## Changes to This Policy

We may update this privacy policy from time to time. We will notify you of any changes by posting the new policy in the app and updating the "Last Updated" date.

## Contact Us

If you have any questions about this privacy policy, please open an issue on our project's source code repository.
