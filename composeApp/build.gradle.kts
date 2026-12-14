plugins {
    alias(libs.plugins.kotlin.multiplatform);
    alias(libs.plugins.android.application);
    alias(libs.plugins.compose.multiplatform);
    alias(libs.plugins.kotlin.compose)
}
kotlin {
    androidTarget()
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach {
        target -> target.binaries.framework { baseName = "Shared"; isStatic = true
        export(project(":domain"))
        } }
    sourceSets {
        commonMain.dependencies {
            implementation(project(":feature:market"));
            api(project(":domain"));
            implementation(project(":data"));
            implementation(compose.runtime);
            implementation(compose.foundation);
            implementation(compose.material3) };
        androidMain.dependencies { implementation(libs.activity.compose)
        }
    }
}
android {
    namespace = "com.example.market";
    compileSdk = 36;
    defaultConfig {
        applicationId = "com.example.market";
        minSdk = 26;
        targetSdk = 36;
        versionCode = 1;
        versionName = "1.0"
    }
}
