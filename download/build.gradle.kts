plugins { alias(libs.plugins.android.library); alias(libs.plugins.kotlin.android) }
android { namespace = "dev.blaze.download"; compileSdk = 35; defaultConfig { minSdk = 24 }; compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 } }
kotlin { jvmToolchain(17) }
dependencies { implementation(project(":core")); implementation(libs.kotlinx.coroutines.core); implementation("com.squareup.okhttp3:okhttp:4.12.0") }
