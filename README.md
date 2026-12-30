# Blaze Launcher

An Android launcher foundation for Minecraft: Java Edition, built with Kotlin and Jetpack Compose.

## Modules

- `:core`: shared domain models, result types, and dispatchers
- `:auth`: Microsoft/Xbox/Minecraft authentication
- `:versions`: Minecraft version and loader metadata
- `:download`: libraries, assets, and Java runtime downloads
- `:launch`: JVM argument construction and launch integration
- `:mods`: mods, resource packs, and shaders
- `:worlds`: local world/save management
- `:controls`: touch and gamepad controls
- `:ui`: Android application and Compose interface

## Build requirements

- Android Studio
- JDK 17
- Android SDK Platform 35

## Status

This commit establishes the Gradle multi-module layout and the first shared core types. It is not yet a playable launcher. Authentication, metadata resolution, verified downloads, Android-compatible Java runtimes, native renderer integration, and end-to-end launch testing are subsequent implementation stages.

A working Minecraft Java launcher on Android requires a compatible JVM and native graphics/runtime components; the Android UI alone is not sufficient.
