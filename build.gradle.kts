// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    id("com.android.application") version "8.13.0" apply false
    id("org.jetbrains.kotlin.android") version "2.2.21" apply false
    id("com.google.android.libraries.mapsplatform.secrets-gradle-plugin") version "2.0.1" apply false
    // Agregar esta línea:
    id ("org.jetbrains.kotlin.plugin.compose") version "2.2.21" apply false
    id ("com.google.devtools.ksp") version "2.2.20-2.0.4" // usa versión según tu Kotlin

}
