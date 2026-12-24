plugins {
    id("com.gradleup.shadow")

    `java-library`
}

repositories {
    mavenCentral()

    maven("https://repo.crazycrew.us/releases/")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks {
    compileJava {
        options.encoding = Charsets.UTF_8.name()
        options.release.set(25)
    }

    processResources {
        filteringCharset = Charsets.UTF_8.name()

        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }

    shadowJar {
        archiveClassifier.set("")

        duplicatesStrategy = DuplicatesStrategy.INCLUDE

        mergeServiceFiles()
    }

    build {
        dependsOn(shadowJar)
    }

    jar {
        enabled = false
    }
}