plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(project(":common:common-kotlin"))
    implementation(libs.kotlinx.coroutines.android)

    api(libs.kotest.runner.junit5)
    api(libs.kotest.assertions.core)
    api(libs.kotest.assertions.table)
    api(libs.kotest.property)
    api(libs.mockk)
}
