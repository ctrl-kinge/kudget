plugins {
    // Lets Gradle auto-provision the JDK 21 toolchain when it isn't already
    // installed (this machine runs JDK 24; CI runs 21). Keeps the build
    // reproducible on any JDK.
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.9.0"
}

rootProject.name = "kudget"
