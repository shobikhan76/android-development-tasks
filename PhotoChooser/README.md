# PhotoChooser

Kotlin + Jetpack Compose photo app: choose an image with Android Photo Picker, take a photo using the external camera app, preview it with Coil 3, and publish a copy to Pictures/PhotoChooser using MediaStore.

Requirements: Android Studio, JDK 17, Android API 29+, Kotlin 2.2.0.

No CAMERA or broad storage permissions are requested. The app delegates capture to the external camera app and uses FileProvider for the private output URI.
