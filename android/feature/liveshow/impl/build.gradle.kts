plugins {
    alias(libs.plugins.trivia.android.feature)
}

android { namespace = "al.trivia.feature.liveshow.impl" }

dependencies {
    implementation(project(":core:data"))
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.media3.common)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui.compose)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
