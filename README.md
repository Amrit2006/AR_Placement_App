# AR Placement App for Android

A minimal AR app that lets the user select a drill, view its details, and then place a 3D marker representing the drill on a detected horizontal plane using ARCore.

## Features

- Drill selection from a list.
- Drill details page with dummy description and tips.
- AR view to detect horizontal planes (ground).
- Tap-to-place functionality to position a 3D cube (drill marker) in the AR scene.
- Option to place only one marker at a time.

## How to Run

1.  **Prerequisites:**
    *   Android Studio (latest stable version recommended).
    *   An ARCore-compatible Android device.
    *   Ensure Google Play Services for AR is installed and up-to-date on the device.

2.  **Build and Run:**
    *   Clone or download this repository/ZIP file.
    *   Open the project in Android Studio.
    *   Let Gradle sync and build the project.
    *   Connect your ARCore-compatible device via USB (with USB debugging enabled).
    *   Select the device in Android Studio and click the "Run" button (or Shift+F10).

3.  **Using the App:**
    *   The app will open to the "Drill Selector" screen.
    *   Choose a drill.
    *   On the Drill Details screen, review the information and click "Start AR Drill".
    *   Grant camera permission if prompted.
    *   The AR view will open. Move your phone around slowly, pointing at a flat horizontal surface (like the floor) until a textured grid appears, indicating plane detection.
    *   Tap on the detected plane to place the drill marker (a 3D cube).
    *   (Optional: If configured, only one marker can be placed. You might need to implement a way to clear it if you want to place another.)

## Technologies Used

- Android (Kotlin)
- Jetpack Compose for UI
- ARCore SDK for Android
- Android Navigation Component (for Compose)

