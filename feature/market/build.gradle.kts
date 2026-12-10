plugins { alias(libs.plugins.android.library); alias(libs.plugins.kotlin.multiplatform); alias(libs.plugins.compose.multiplatform); alias(libs.plugins.kotlin.compose) }
kotlin { androidTarget(); iosArm64(); iosSimulatorArm64(); jvm()
    sourceSets { commonMain.dependencies { implementation(project(":domain")); implementation(project(":core:designsystem")); implementation(compose.runtime); implementation(compose.animation); implementation(compose.foundation); implementation(compose.material3); implementation(compose.ui); implementation(libs.coroutines.core) } }
}

android { namespace = "com.example.market.feature.market"; compileSdk = 36 }
