# Firebase Configuration Guide for Movie Ticket App

Follow these steps to set up Firebase for your project in Android Studio:

## 1. Create a Firebase Project
1. Go to the [Firebase Console](https://console.firebase.google.com/).
2. Click **Add project** and follow the instructions to create a new project.
3. Once the project is created, click the **Android** icon to add an Android app to your project.

## 2. Register Your App
1. **Android package name**: Use `com.example.ticket_app` (as defined in your `build.gradle.kts`).
2. **App nickname**: Movie Ticket App.
3. **Debug signing certificate SHA-1**: (Optional for Email/Password, but recommended). You can find this in Android Studio under Gradle > Tasks > android > signingReport.
4. Click **Register app**.

## 3. Add Google Services JSON
1. Download the `google-services.json` file.
2. Move it into your project's `app/` directory (e.g., `ticketapp/app/google-services.json`).

## 4. Enable Firebase Services
In the Firebase Console, you MUST enable the following services:

### A. Authentication
1. Go to **Build > Authentication**.
2. Click **Get Started**.
3. Enable **Email/Password** as a sign-in provider.

### B. Cloud Firestore
1. Go to **Build > Firestore Database**.
2. Click **Create database**.
3. Choose **Start in test mode** (for development) or production mode.
4. Create the following collections:
   - `users`: (id, name, email)
   - `movies`: (id, title, description, imageUrl, duration)
   - `showtimes`: (id, movieId, theaterId, time)
   - `theaters`: (id, name, location)
   - `tickets`: (id, userId, movieId, movieTitle, showtimeId, showtimeString, seatNumber, timestamp)

> [!NOTE]
> You should add some sample data to the `movies` and `showtimes` collections to see them in the app.

### C. Firebase Storage
1. Go to **Build > Storage**.
2. Click **Get Started**.
3. Setting rules: For development, you can set `.read` and `.write` to `true`.

### D. Firebase Cloud Messaging (FCM)
1. Go to **Project Settings > Cloud Messaging**.
2. Ensure **Firebase Cloud Messaging API (V1)** is enabled.

## 5. Final Step
1. Sync your project with Gradle files in Android Studio.
2. Build and Run the app!
