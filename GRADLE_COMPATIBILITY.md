# Gradle compatibility

- Android Gradle Plugin: 8.11.2
- Gradle distribution: 8.13
- JDK: 17
- AndroidX: enabled (`android.useAndroidX=true`)

Do not run this AGP 8.11.2 project on Gradle 9.x. The earlier reported failure came from
AGP 8.11.2 reaching for a Gradle internal API removed in Gradle 9.6. The project pins Gradle
8.13 to stay on the compatible Gradle 8 line.

This archive includes a small bootstrap `gradlew` script that downloads and caches the pinned
Gradle distribution. It is not the generated Gradle Wrapper JAR distribution; it exists to
make the archive runnable without requiring a preinstalled Gradle executable. The official
wrapper can be generated later with `gradle wrapper --gradle-version 8.13` if a local Gradle
installation is available.
