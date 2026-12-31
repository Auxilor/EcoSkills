import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("io.papermc.paperweight.userdev")
}

group = "wiki.ecohub"
version = rootProject.version

dependencies {
    implementation(project(":eco-core:core-nms:v26_1_1", configuration = "shadow"))
    paperweight.paperDevBundle("26.1.2.build.+")
}

tasks {
    shadowJar {
        relocate(
            "wiki.ecohub.ecoskills.proxy.v26_1_1",
            "wiki.ecohub.ecoskills.proxy.v26_1_2",
        )

        duplicatesStrategy = DuplicatesStrategy.FAIL
    }

    compileJava {
        options.release.set(25)
    }

    compileKotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_25)
        }
    }
}
