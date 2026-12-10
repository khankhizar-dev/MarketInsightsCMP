plugins { alias(libs.plugins.android.library); alias(libs.plugins.kotlin.multiplatform) }
kotlin { androidTarget(); iosArm64(); iosSimulatorArm64(); jvm()
    sourceSets { commonMain.dependencies { implementation(project(":core:common")); implementation(libs.coroutines.core) }; commonTest.dependencies { implementation(kotlin("test")); implementation(libs.coroutines.test) } }
}

android { namespace = "com.example.market.domain"; compileSdk = 36 }
