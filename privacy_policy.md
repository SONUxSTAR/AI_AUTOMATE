# Privacy Policy for SecureSnap

**Last Updated:** September 14, 2025

Thank you for using SecureSnap. This privacy policy explains what information the app collects, how it's used, and how it's handled. The core principle of SecureSnap is that **you are in control of your data**.

## What Information We Collect

When a failed unlock attempt is detected on your device, SecureSnap is designed to capture the following information:

1.  **A Photograph**: A photo is taken using your device's front-facing camera.
2.  **Location Data**: The approximate geographical coordinates (latitude and longitude) of your device at the time of the event. This is only collected if you have granted the app Location permissions.
3.  **Device Metadata**:
    -   The exact timestamp of the event.
    -   The battery level of your device.
    -   The type of network connection (e.g., Wi-Fi, Mobile Data).

## How We Store Your Information

All information collected by SecureSnap is stored **locally on your device** in the app's private, sandboxed storage. This storage is not accessible by other apps on your device.

-   **Photos** are saved as image files in the app's private directory.
-   **Metadata** (location, timestamp, etc.) is stored in a local, encrypted database within the app's private directory.
-   **Sensitive Configuration**: Any passwords you provide for alert channels (such as for your email account) are encrypted using the Android Keystore System before being saved. This is a high-security standard for storing credentials on-device.

**We do not have a central server.** Your data is not automatically uploaded or backed up to any cloud service managed by us.

## How We Use and Transmit Your Information

The information collected is used for one purpose: **to alert you about a potential security breach of your device.**

SecureSnap **only transmits your data to destinations that you explicitly configure**. You are in full control of where your data is sent. The app provides the following alert channels:

1.  **Email (SMTP)**: If you configure the email alert channel, the app will send an email containing the collected information (including the photo as an attachment) to the recipient address you specify, using the SMTP server credentials you provide. The connection to your SMTP server is secured using STARTTLS.
2.  **Firebase (Optional)**: If you choose to set up and integrate the optional Firebase module, the data will be transmitted to your own personal Firebase project.

If you do not configure any alert channels, your data will **never leave your device**.

## Data Deletion

You can delete any or all captured event data at any time from within the app. The app will also include a feature for an automatic deletion policy for old events. When you uninstall the app, all associated data stored in its private directory is permanently deleted by the Android operating system.

## Permissions

SecureSnap requires the following permissions to function correctly:

-   **Camera**: To take a photo of the intruder.
-   **Location**: To record the device's location during an event.
-   **Device Administrator**: To detect failed unlock attempts.

We will not use these permissions for any purpose other than the core functionality described above.

## Changes to This Policy

We may update this privacy policy in the future. We will notify you of any changes by posting the new policy within the app and updating the "Last Updated" date.

## Contact Us

If you have any questions about this Privacy Policy, please open an issue on our project's code repository.
