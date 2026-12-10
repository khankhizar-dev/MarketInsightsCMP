plugins { alias(libs.plugins.android.library); alias(libs.plugins.kotlin.multiplatform); alias(libs.plugins.compose.multiplatform); alias(libs.plugins.kotlin.compose) }
kotlin { androidTarget(); iosArm64(); iosSimulatorArm64(); jvm()
    sourceSets { commonMain.dependencies { implementation(compose.runtime); implementation(compose.foundation); implementation(compose.material3); implementation(compose.ui) } }
}

android { namespace = "com.example.market.core.designsystem"; compileSdk = 36 }
