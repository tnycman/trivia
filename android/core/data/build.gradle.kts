plugins {
    alias(libs.plugins.trivia.android.library)
}

android { namespace = "al.trivia.core.data" }

dependencies {
    api(project(":core:protocol"))
    api(project(":core:attestation"))
    api(project(":core:datastore"))
    implementation(project(":core:network"))
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.org.json) // Android's bundled org.json is a stub in local unit tests
    testImplementation(libs.okhttp.mockwebserver)
}
