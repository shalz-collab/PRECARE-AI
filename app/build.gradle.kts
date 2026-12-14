plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Backend base URL. Override per machine in ~/.gradle/gradle.properties or with
// ./gradlew assembleDebug -Pprecare.apiBaseUrl=http://192.168.1.9:8000/
// Default 10.0.2.2 is the host machine as seen from the Android emulator.
val apiBaseUrl: String = (project.findProperty("precare.apiBaseUrl") as String?) ?: "http://10.0.2.2:8000/"
val releaseApiBaseUrl: String = (project.findProperty("precare.releaseApiBaseUrl") as String?) ?: apiBaseUrl

// Sign in with Google: the *Web* OAuth client ID from Google Cloud Console (the same ID the backend
// lists in GOOGLE_CLIENT_IDS). Not a secret. Empty = the "Continue with Google" button is hidden.
// ./gradlew assembleDebug -Pprecare.googleWebClientId=1234-abc.apps.googleusercontent.com
val googleWebClientId: String = (project.findProperty("precare.googleWebClientId") as String?)?.trim() ?: ""

android {
    namespace = "com.example.precarepregrancyai"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.precarepregrancyai"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"$googleWebClientId\"")
    }

    buildTypes {
        release {
            // Release builds must talk to an HTTPS server (cleartext is only allowed in debug).
            buildConfigField("String", "API_BASE_URL", "\"$releaseApiBaseUrl\"")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        // java.time on API 24/25
        isCoreLibraryDesugaringEnabled = true
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}