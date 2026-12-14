# PreCare AI: Android app

Jetpack Compose client for the PreCare maternal-health backend (`precare-backend`, Spring Boot).

## Run it

1. Start the backend (from `precare-backend/`):
   ```bash
   ./mvnw spring-boot:run          # http://localhost:8000
   ```
2. Open this folder in Android Studio and run the `app` configuration on an emulator.
   The debug build talks to `http://10.0.2.2:8000/` (your computer, as seen from the emulator).

On a **physical phone** on the same Wi-Fi, point the app at your computer's LAN IP:

```properties
# ~/.gradle/gradle.properties  (or pass -Pprecare.apiBaseUrl=... on the command line)
precare.apiBaseUrl=http://192.168.1.9:8000/
```

Release builds use `precare.releaseApiBaseUrl` and must use **HTTPS**: cleartext HTTP is only allowed in debug builds.

### Sign in with Google (optional)

"Continue with Google" appears on the sign-in and sign-up screens once the build is given the
**Web** OAuth client ID from Google Cloud Console:

```properties
precare.googleWebClientId=1234-abc.apps.googleusercontent.com
```

In [Google Cloud Console → Google Auth Platform → Clients](https://console.cloud.google.com/auth/clients):
1. Create a **Web application** client. Its ID goes here and in the backend's `GOOGLE_CLIENT_IDS`.
2. Create an **Android** client with package `com.example.precarepregrancyai` and the SHA-1 of the
   key that signs the APK (debug: `keytool -list -v -keystore ~/.android/debug.keystore -storepass android`).
   Without it Google's picker fails with a generic error.

## What talks to the backend

| Screen | Backend |
|---|---|
| Sign up / Sign in | `POST /auth/signup`, `POST /auth/login`, `POST /auth/google` (Google ID token from Credential Manager) |
| Forgot password | `POST /auth/forgot-password` (emails a 6-digit code) then `POST /auth/reset-password` with e-mail + code |
| Home | `GET /auth/me`, `GET /reports`, `GET /appointments`, `GET /emergency/active`, `POST /reports/upload` |
| Analysis result / AI decision | `GET /reports/{id}`, `POST /reports/{id}/confirm` |
| Book doctor | `GET /appointments/nearby-hospitals?lat&lon`, `POST /appointments/book` |
| Appointment | `GET /appointments`, `POST /appointments/{id}/confirm`, `POST /appointments/{id}/cancel` |
| Health tracking | `GET /health-tracking/history`, `POST /health-tracking/metrics` |
| Ask Maya | `GET /maya/chat/history`, `POST /maya/chat` |
| Emergency | `POST /emergency/trigger`, `POST /emergency/{id}/resolve` |
| Emergency contacts | `GET/POST /auth/emergency-contacts`, `DELETE /auth/emergency-contacts/{id}` |
| Profile / Settings | `GET/PATCH /auth/me`, `POST /auth/change-password`, `POST /auth/logout` |

## Code layout

```
app/src/main/java/com/example/precarepregrancyai/
├── PreCareApplication.kt     creates the AppContainer (manual DI)
├── data/
│   ├── AppContainer.kt       session, API client, repository, location
│   ├── SessionStore.kt       tokens encrypted with an Android Keystore key; signedIn flow
│   ├── PreCareRepository.kt  every backend call → Result<T> with a user-friendly error
│   └── LocationProvider.kt   last known location (no Play Services)
├── network/
│   ├── ApiClient.kt          OkHttp + Retrofit; bearer token; single-flight refresh on 401
│   ├── ApiService.kt         endpoints
│   └── ApiModels.kt          JSON models (snake_case via Gson naming policy)
├── navigation/NavGraph.kt    routes with ids; back to sign-in when the session ends
└── ui/
    ├── components/Common.kt  top bar, buttons, fields, error/loading, status colours
    ├── viewmodel/            one ViewModel per screen
    └── screens/              Compose screens
```

## Sessions

- The access token is short-lived. On a `401`, the app refreshes it once with the refresh token and retries the request. Concurrent requests share a single refresh.
- If the refresh token is rejected (expired, or revoked by sign-out elsewhere), the app clears the session and returns to sign-in.
- Tokens are stored encrypted with a Keystore key and are excluded from Android backups.

## Testing password reset locally

The backend emails a reset code. Without an e-mail provider, start the backend with
`PRECARE_DEV_LOG_EMAIL_BODIES=true` and the code is printed in its log. Never enable this where real users sign in.
