# ReviewsApp

Android project using Kotlin, Jetpack Compose, Retrofit 3, Kotlinx Serialization, Navigation Compose, Repository and ViewModel.

## Open and run
1. Extract the ZIP and open the `ReviewsApp` folder in Android Studio.
2. Use JDK 17 and allow Gradle sync.
3. Run on an emulator or device with API 26 or higher.

Package: `com.example.reviewsapp`

API base URL: `https://utbreviewsapi.azurewebsites.net/`

Endpoints: GET/POST `api/review`, GET/PUT/DELETE `api/review/{id}`.

The API is expected to return JSON fields `id`, `author`, `comment`, `score`, and `date`. The POST endpoint is expected to return the created review. This project source does not bundle the Gradle wrapper JAR; Android Studio can import and sync it using its Gradle tooling.
