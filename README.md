# AutoPilot Pro — Phase 1

Android Kotlin + Jetpack Compose starter for email/password authentication.

## APK build
GitHub Actions builds a debug APK on pushes to main and on manual dispatch. The APK is uploaded as the `AutoPilot-Pro-debug-APK` artifact when the build succeeds.

## Firebase setup required for real authentication
Create a Firebase project, register Android package `com.autopilotpro.app`, download `google-services.json`, add it to `app/google-services.json`, and enable Email/Password in Firebase Authentication. The current project is compile-configured without the Firebase config file, but authentication will not work until Firebase is configured.

Google sign-in is not implemented yet; it requires OAuth client setup and the Google credential flow. Browser automation, VPN, scheduler, and production backend are also not implemented in this starter phase.
