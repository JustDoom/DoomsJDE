plugins {
    `java-plugin`

    application
}

application {
    mainClass.set("Main")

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

    compileOnly(project(":client"))
    compileOnly(project(":common"))
}

tasks {
    shadowJar {
        val plugins = subprojects.map { project -> project.tasks.shadowJar }

        dependsOn(plugins)

        plugins.forEach { plugin ->
            from(zipTree(plugin.flatMap { project -> project.archiveFile })) { exclude("META-INF/MANIFEST.MF") }
        }
    }

    register("runParseley", JavaExec::class) {
        description = "Runs the client instance."
        group = "parseley"

        classpath = files(shadowJar.flatMap { it.archiveFile })
        mainClass.set("Main")

        jvmArgs = listOf(
            "-Xmx1g",
            "-Dawt.useSystemAAFontSettings=on",
            "-Dswing.aatext=true",
        )
    }
}