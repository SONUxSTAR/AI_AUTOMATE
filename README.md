# SecureSnap - Anti-Theft & Intruder Capture (Project Setup)

This is the initial project setup for SecureSnap, an Android application designed to enhance device security.

This repository contains the foundational structure for the SecureSnap app. The project is configured with the necessary Gradle files, dependencies, and package structure to begin development.

## Project Structure

-   **`app/`**: The main application module.
-   **`app/src/main/java/com/securesnap/`**: The root package for the application source code.
    -   **`ui/`**: For UI-related classes (Activities, Fragments, ViewModels).
    -   **`data/`**: For data sources (database, network, preferences).
    -   **`domain/`**: For business logic and use cases.
    -   **`services/`**: For background services and broadcast receivers.
    -   **`workers/`**: For WorkManager tasks.
-   **`build.gradle.kts`**: Project and app-level Gradle build scripts.
-   **`LICENSE`**: Apache 2.0 License.
-   **`privacy_policy.md`**: Placeholder for the privacy policy.
-   **`TODO.md`**: A list of tasks to be completed.

## Build Instructions

To build the project, you can use the following Gradle command:

```bash
./gradlew assembleDebug
```

This will build the debug version of the app. At this stage, the app is an empty shell with no functionality.

## Next Steps

The next steps will involve implementing the core features of the app, including:
-   DeviceAdminReceiver for detecting failed unlock attempts.
-   CameraX for capturing photos.
-   Room for storing event data.
-   Email alerts using SMTP.

Stay tuned for further development!
