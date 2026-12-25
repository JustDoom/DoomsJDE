plugins {
    `java-plugin`
}

dependencies {
    implementation(libs.atlantafx.base)

    implementation(libs.javafx.ikonli)
    implementation(libs.javafx.md)

    implementation(libs.cssfx)

    compileOnlyApi(project(":common"))
}