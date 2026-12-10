plugins { alias(libs.plugins.android.library); alias(libs.plugins.kotlin.multiplatform) }
kotlin { androidTarget(); iosArm64(); iosSimulatorArm64(); jvm(); sourceSets { commonMain.dependencies { implementation(project(":domain")); implementation(libs.coroutines.core) } } }

android { namespace = "com.example.market.feature.research"; compileSdk = 36 }
