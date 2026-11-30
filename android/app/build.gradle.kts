import java.util.Properties

plugins {
    alias(libs.plugins.trivia.android.application)
    alias(libs.plugins.trivia.android.compose)
    alias(libs.plugins.trivia.hilt)
}

// Upload key for Google Play (research 22): kept out of git; CI writes this file from secrets.
val uploadKey = rootProject.file("keystore.properties").takeIf { it.exists() }?.let { file ->
    Properties().apply { file.inputStream().use(::load) }
}

android {
    namespace = "al.trivia.app"
    defaultConfig {
        applicationId = "al.trivia.app"
        versionCode = providers.environmentVariable("VERSION_CODE").orNull?.toInt() ?: 1
        versionName = "0.1.0"
    }
    signingConfigs {
        if (uploadKey != null) {
            create("upload") {
                storeFile = rootProject.file(uploadKey.getProperty("storeFile"))
                storePassword = uploadKey.getProperty("storePassword")
                keyAlias = uploadKey.getProperty("keyAlias")
                keyPassword = uploadKey.getProperty("keyPassword")
            }
        }
    }
    buildTypes {
        // Play internal testing, owner only (research 22, option A): debug's demo wiring, not debuggable, upload-signed.
        create("internal") {
            isDebuggable = false
            matchingFallbacks += "release"
            signingConfig = signingConfigs.findByName("upload")
        }
    }
    sourceSets {
        getByName("internal").setRoot("src/debug")
    }
}

dependencies {
    implementation(project(":core:designsystem"))
    implementation(project(":core:data"))
    implementation(project(":core:datastore"))
    implementation(project(":core:network"))
    implementation(project(":feature:auth:impl"))
    implementation(project(":feature:home:impl"))
    implementation(project(":feature:liveshow:impl"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.datastore.preferences)
    testImplementation(libs.junit)
}
