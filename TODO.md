# SecureSnap - TODO

This file tracks the development tasks for the SecureSnap application.

## Step 1: Project Setup (Completed)

-   [x] Configure Gradle build files with necessary dependencies.
-   [x] Create the package structure (`ui`, `data`, `domain`, `services`, `workers`).
-   [x] Add placeholder documentation (`LICENSE`, `README.md`, `privacy_policy.md`, `TODO.md`).
-   [x] Verify that the initial project builds successfully.

## Step 2: Core Features

-   [ ] Implement a `DeviceAdminReceiver` to detect failed unlock attempts.
-   [ ] Set up CameraX to capture a photo on a trigger.
-   [ ] Create a Room database to store event data (timestamp, photo path, etc.).
-   [ ] Implement an email alert mechanism using JavaMail (SMTP).
-   [ ] (Optional) Add a module for Firebase integration.
-   [ ] Implement secure storage for sensitive data using Android Keystore.

## Step 3: UI & Settings

-   [ ] Create `MainActivity` as the main entry point.
-   [ ] Develop `SettingsFragment` for app configuration.
-   [ ] Create `EventsListFragment` to display captured events.
-   [ ] Design `EventDetailActivity` to show the details of a single event.
-   [ ] Add vector placeholders for logos and icons.
-   [ ] Implement light/dark mode themes.
-   [ ] Handle runtime permissions for Camera and Location.

## Step 4: Workers, Tests & Final Build

-   [ ] Implement a `WorkManager` worker to handle background tasks like sending alerts.
-   [ ] Write unit tests for the ViewModel and database.
-   [ ] Write instrumentation tests for camera functionality and permissions.
-   [ ] Configure ProGuard/R8 rules for the release build.
-   [ ] Set up app signing for the release build.
