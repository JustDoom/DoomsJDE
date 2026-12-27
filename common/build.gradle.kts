plugins {
    `java-plugin`
}

dependencies {
    api(libs.directory.watcher)
    api(libs.configurate.jackson)
    api(libs.bundles.tinylog)
    api(libs.jspecify)
}