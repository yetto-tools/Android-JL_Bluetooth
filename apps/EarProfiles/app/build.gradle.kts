plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.umg.earprofiles"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.umg.earprofiles"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // JieLi SDK binaries reused from the reference app (same versions as btsmart).
    implementation(files(
        "../../../code/PiHome_V1.13.0_SDK_V4.2.0/btsmart/libs/jl_bluetooth_rcsp_V4.2.0_40250-release.aar",
        "../../../code/PiHome_V1.13.0_SDK_V4.2.0/btsmart/libs/jl_bt_ota_V1.10.0_10932-release.aar",
        "../../../code/PiHome_V1.13.0_SDK_V4.2.0/btsmart/libs/jl_eq_V1.1.0_10101-release.aar",
        "../../../code/PiHome_V1.13.0_SDK_V4.2.0/btsmart/libs/jldecryption_v0.4-release.aar",
        "../../../code/PiHome_V1.13.0_SDK_V4.2.0/btsmart/libs/jl-component-lib_V1.4.0_10400-release.aar"
    ))

    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.activity:activity-compose:1.9.3")
    // Needed by the JieLi SDK resources (its values reference AppCompat attributes).
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
