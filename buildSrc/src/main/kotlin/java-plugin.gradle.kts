plugins {
    id("org.openjfx.javafxplugin")
    id("com.gradleup.shadow")

    `java-library`
}

repositories {
    mavenCentral()

    maven("https://repo.crazycrew.us/releases/")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(27))
}

javafx {
    version = "27"

    modules(
        "javafx.controls",
        "javafx.fxml",
        "javafx.graphics"
    )
}

tasks {
    compileJava {
        options.encoding = Charsets.UTF_8.name()
        options.release.set(27)
    }

    processResources {
        filteringCharset = Charsets.UTF_8.name()

        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }

    shadowJar {
        archiveClassifier.set("")

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE

        filesMatching("META-INF/services/**") {
            duplicatesStrategy = DuplicatesStrategy.INCLUDE
        }

        mergeServiceFiles()
    }

    build {
        dependsOn(shadowJar)
    }

    jar {
        enabled = false
    }
}