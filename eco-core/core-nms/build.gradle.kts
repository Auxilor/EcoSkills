plugins {
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.21" apply false
}

group = "wiki.ecohub"
version = rootProject.version

subprojects {
    dependencies {
        compileOnly(project(":eco-core:core-plugin"))
    }
}
