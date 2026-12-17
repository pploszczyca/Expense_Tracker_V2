plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}

android {
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "3.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            val recordScreenshots = providers.gradleProperty("recordScreenshots").orElse("false")
            val snapshotsDirPath = layout.projectDirectory.dir("src/test/snapshots").asFile.absolutePath
            val screenshotFailureDirPath = layout.buildDirectory.dir("outputs/screenshots").get().asFile.absolutePath
            all {
                it.useJUnitPlatform()
                it.maxHeapSize = "2g"
                it.systemProperty("recordScreenshots", recordScreenshots.get())
                it.systemProperty("snapshotsDir", snapshotsDirPath)
                it.systemProperty("screenshotFailureDir", screenshotFailureDirPath)
            }
        }
    }

    defaultConfig {
        applicationId = "com.example.expensetrackerv2"
    }

    buildFeatures {
        compose = true
    }


    namespace = "com.example.expensetrackerv2"
}

dependencies {
    implementation(project(":useCases"))
    implementation(project(":database"))
    implementation(project(":navigation:navigation-contract"))
    implementation(project(":common:common-ui"))
    implementation(project(":common:common-kotlin"))

    implementation(project(":features:main"))
    implementation(project(":features:expense-form"))
    implementation(project(":features:expense-statistics"))
    implementation(project(":features:category-settings"))
    implementation(project(":features:settings"))

    implementation(libs.appcompat)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.lifecycle.runtime.ktx)
    implementation(libs.activity.compose)
    implementation(project(":domain"))
    androidTestImplementation(libs.android.test.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)

    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.android.test.junit)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.hilt.android.testing)
    kspTest(libs.hilt.android.compiler)
    testRuntimeOnly(libs.junit.vintage.engine)
    testRuntimeOnly(libs.junit.platform.launcher)
    implementation(libs.navigation.compose)

    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)

    implementation(libs.hilt.lifecycle.viewmodel.compose)

    implementation(libs.material3)

    implementation(libs.timber)
}
