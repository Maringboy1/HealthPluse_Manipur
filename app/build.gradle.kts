import com.example.build.CopyApkToProjectRoot
import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.google.services)
}

val signingProperties = Properties()
val signingPropertiesFile = rootProject.file("keystore.properties")
if (signingPropertiesFile.exists()) {
  signingPropertiesFile.inputStream().use(signingProperties::load)
}

val releaseStoreFile = signingProperties.getProperty("storeFile")
  ?.takeIf(String::isNotBlank)
  ?.let(rootProject::file)
val googleMapsApiKey = providers.gradleProperty("GOOGLE_MAPS_API_KEY")
  .orElse(providers.environmentVariable("GOOGLE_MAPS_API_KEY"))
  .getOrElse("")

val releaseSigningConfigurationReady = !signingProperties.getProperty("storePassword").isNullOrBlank() &&
  !signingProperties.getProperty("keyPassword").isNullOrBlank() &&
  !signingProperties.getProperty("keyAlias").isNullOrBlank() &&
  releaseStoreFile?.isFile == true

android {
  namespace = "com.example.hackathon"
  compileSdk = 36
  defaultConfig {
    applicationId = "com.example.hackathon"
    minSdk = 24
    targetSdk = 36
    versionCode = 1
    versionName = "1.0"
    buildConfigField(
      "String",
      "GOOGLE_MAPS_API_KEY",
      "\"${googleMapsApiKey.replace("\\", "\\\\").replace("\"", "\\\"")}\""
    )
  }

  flavorDimensions += "audience"
  productFlavors {
    create("user") {
      dimension = "audience"
      buildConfigField("boolean", "IS_ADMIN_APP", "false")
      manifestPlaceholders["appLabel"] = "HealthPulse Manipur"
    }
    create("admin") {
      dimension = "audience"
      applicationIdSuffix = ".admin"
      buildConfigField("boolean", "IS_ADMIN_APP", "true")
      manifestPlaceholders["appLabel"] = "HealthPulse Manipur Admin"
    }
  }

  signingConfigs {
    create("release") {
      if (releaseSigningConfigurationReady) {
        storeFile = releaseStoreFile
        storePassword = signingProperties.getProperty("storePassword")
        keyAlias = signingProperties.getProperty("keyAlias")
        keyPassword = signingProperties.getProperty("keyPassword")
      }
    }
  }
  buildTypes {
    release {
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      if (releaseSigningConfigurationReady) {
        signingConfig = signingConfigs.getByName("release")
      } else {
        logger.warn("Release APK will be unsigned: release keystore configuration or file is missing.")
      }
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
    aidl = false
    buildConfig = true
    shaders = false
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }

  lint {
    abortOnError = false
    disable += "MissingTranslation"
  }
}

androidComponents {
  onVariants(selector().withBuildType("release")) { variant ->
    val audience = variant.productFlavors
      .firstOrNull { it.first == "audience" }
      ?.second
    val apkName = when (audience) {
      "admin" -> "Admin.apk"
      "user" -> "HealthPulse_Manipur.apk"
      else -> return@onVariants
    }
    val packageTaskName = "package${variant.name.replaceFirstChar { it.uppercase() }}"
    val copyApkToProjectRoot = tasks.register<CopyApkToProjectRoot>(
      "copy${variant.name.replaceFirstChar { it.uppercase() }}ApkToProjectRoot"
    ) {
      apkDirectory.set(layout.buildDirectory.dir("outputs/apk/$audience/${variant.buildType}"))
      destinationApk.set(layout.projectDirectory.file(apkName))
      releaseSigningReady.set(releaseSigningConfigurationReady)
      dependsOn(packageTaskName)
    }
    val assembleTaskName = "assemble${variant.name.replaceFirstChar { it.uppercase() }}"
    tasks.configureEach {
      if (name == assembleTaskName) {
        finalizedBy(copyApkToProjectRoot)
      }
    }
  }
}

kotlin {
  jvmToolchain(17)
}

dependencies {
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)
  androidTestImplementation(composeBom)

  // Core Android dependencies
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)

  // Arch Components
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
<<<<<<< HEAD
  implementation(libs.androidx.datastore.preferences)
=======
>>>>>>> origin/main

  // Compose
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.material.icons.extended)
  // Tooling
  debugImplementation(libs.androidx.compose.ui.tooling)
  // Instrumented tests
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  // Local tests: jUnit, coroutines, Android runner
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation("org.json:json:20240303")

  // Instrumented tests: jUnit rules and runners
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.test.espresso.core)

  // Navigation
  implementation(libs.androidx.navigation3.ui)
  implementation(libs.androidx.navigation3.runtime)
  implementation(libs.androidx.lifecycle.viewmodel.navigation3)

  // WorkManager (Background Sync Queue)
  implementation(libs.androidx.work.runtime.ktx)

  // Firebase (Authentication & Cloud Firestore)
  val firebaseBom = platform(libs.firebase.bom)
  implementation(firebaseBom)
  implementation(libs.firebase.auth)
  implementation(libs.firebase.firestore)
  implementation(libs.firebase.functions)
  implementation(libs.firebase.messaging)
  implementation(libs.firebase.storage)

  // Animated MediBot assistant artwork
  implementation(libs.coil.compose)
  implementation(libs.coil.gif)

  // Native interactive facility map
  implementation(libs.maplibre.android)
<<<<<<< HEAD

  // Appointment ticket QR code
  implementation("com.google.zxing:core:3.5.3")
=======
>>>>>>> origin/main
}
