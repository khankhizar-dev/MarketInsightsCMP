plugins { alias(libs.plugins.android.library); alias(libs.plugins.kotlin.multiplatform) }
kotlin { androidTarget(); iosArm64(); iosSimulatorArm64(); jvm()
    sourceSets { commonMain.dependencies { implementation(libs.ktor.client.core) }; commonTest.dependencies { implementation(kotlin("test")); implementation(libs.ktor.client.mock) } }
}

android { namespace = "com.example.market.core.network"; compileSdk = 36 }
