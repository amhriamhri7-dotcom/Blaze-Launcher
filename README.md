# Blaze Launcher

Android launcher project for Minecraft: Java Edition, written in Kotlin with Jetpack Compose.

## Modules
`core` shared models; `auth` Microsoft/Xbox/Minecraft sign-in; `versions` Mojang and loader metadata; `download` verified artifacts and asset indexes; `launch` argument and process primitives; `mods` content folders; `worlds` local saves; `controls` touch profiles; `ui` Android app.

## Build
- JDK 17
- Android SDK Platform 35
- Run `gradle :ui:assembleDebug` or open the project in Android Studio.

GitHub Actions builds a debug APK and publishes it as a workflow artifact.

## Current implementation status
Implemented foundations include Microsoft device-code OAuth polling, Xbox/XSTS/Minecraft token exchange, profile retrieval, Mojang version manifest/detail parsing, Fabric/Quilt metadata discovery, SHA-1 verified downloads, asset-index parsing, rule-filtered library artifact discovery, JVM process argument primitives, local mods/resource-pack/shader-pack folder management, world listing/backup, and touch-control profile models.

**Not yet a complete playable launcher.** Forge/OptiFine/LiteLoader installer patching, full Mojang argument/rule handling, Java runtime provisioning and Android ABI adaptation, native library extraction/relocation, LWJGL + GL4ES/VirGL/Zink renderer integration, persistent Room database, WorkManager download orchestration, secure credential storage, and device-level end-to-end launch tests remain to be implemented. The JVM process adapter is not sufficient by itself to launch Minecraft on Android. Do not enter real account credentials into debug builds.
