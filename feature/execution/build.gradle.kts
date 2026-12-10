plugins { alias(libs.plugins.android.library); alias(libs.plugins.kotlin.multiplatform) }
kotlin { androidTarget(); iosArm64(); iosSimulatorArm64(); jvm(); sourceSets { commonMain.dependencies { implementation(project(":domain")) }; commonTest.dependencies { implementation(kotlin("test")) } } }

android { namespace = "com.example.market.feature.execution"; compileSdk = 36 }
