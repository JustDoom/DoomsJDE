plugins {
    `java-plugin`
}

dependencies {
    implementation(libs.bundles.jackson)

    api(libs.configurate.jackson)
    api(libs.jspecify)
}