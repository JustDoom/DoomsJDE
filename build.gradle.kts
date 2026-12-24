plugins {
    `java-plugin`

    application
}

application {
    mainClass = "Main"

    applicationDefaultJvmArgs = listOf(
        "-Xmx1g",
        "-Dawt.useSystemAAFontSettings=on",
        "-Dswing.aatext=true",
    )
}

dependencies {
    testImplementation(platform(libs.junit.bom))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    implementation(libs.bundles.fifesoft)
    implementation(libs.bundles.formdev)
    implementation(libs.bundles.jackson)

    api(project(":common"))
}

tasks {
    jar {
        manifest {
            attributes["Main-Class"] = application.mainClass
        }
    }

    test {
        useJUnitPlatform()
    }
}