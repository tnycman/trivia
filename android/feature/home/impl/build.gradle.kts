plugins {
    alias(libs.plugins.trivia.android.feature)
}

android { namespace = "al.trivia.feature.home.impl" }

dependencies {
    implementation(project(":core:data"))
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
