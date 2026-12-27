plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
val signingPath = providers.environmentVariable("GUIAVET_KEYSTORE_PATH").orNull
val signingPassword = providers.environmentVariable("GUIAVET_KEYSTORE_PASSWORD").orNull
val signingReady = !signingPath.isNullOrBlank() && !signingPassword.isNullOrBlank()

android {
    namespace = "br.com.guiavetpro"
    compileSdk = 35
    defaultConfig {
        applicationId = "br.com.guiavetpro"
        minSdk = 23
        targetSdk = 34
        versionCode = 2
        versionName = "0.2.0"
    }
    signingConfigs {
        if (signingReady) {
            create("guiavetPermanent") {
                storeFile = file(requireNotNull(signingPath))
                storePassword = signingPassword
                keyAlias = "guiavet-pro"
                keyPassword = signingPassword
                storeType = "PKCS12"
            }
        }
    }
    buildTypes {
        getByName("release") {
            if (signingReady) signingConfig = signingConfigs.getByName("guiavetPermanent")
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    testImplementation("junit:junit:4.13.2")
}
