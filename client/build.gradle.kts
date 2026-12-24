plugins {
    `java-plugin`
}

dependencies {
    implementation(libs.atlantafx.base)
    implementation(libs.cssfx)

    compileOnlyApi(project(":common"))
}