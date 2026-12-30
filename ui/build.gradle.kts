plugins { alias(libs.plugins.android.application); alias(libs.plugins.kotlin.android); alias(libs.plugins.kotlin.compose) }
android { namespace = "dev.blaze.launcher"; compileSdk = 35
 defaultConfig { applicationId = "dev.blaze.launcher"; minSdk = 24; targetSdk = 34; versionCode = 1; versionName = "0.1.0" }
 buildFeatures { compose = true }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin { jvmToolchain(17) }
dependencies {
 implementation(project(":core")); implementation(project(":auth")); implementation(project(":versions")); implementation(project(":download")); implementation(project(":launch")); implementation(project(":mods")); implementation(project(":worlds")); implementation(project(":controls"))
 implementation("com.squareup.okhttp3:okhttp:4.12.0"); implementation(platform(libs.androidx.compose.bom)); implementation(libs.androidx.core.ktx); implementation(libs.androidx.activity.compose); implementation(libs.androidx.compose.ui); implementation(libs.androidx.compose.material3); implementation(libs.androidx.lifecycle.runtime.ktx); debugImplementation(libs.androidx.compose.ui.tooling)
}
