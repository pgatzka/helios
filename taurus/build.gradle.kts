import io.github.pgatzka.helios.buildlogic.service.DatabaseService
import io.github.pgatzka.helios.buildlogic.task.GenerateJooqTask

plugins {
    id("helios.java")
    alias(libs.plugins.org.springframework.boot)
    alias(libs.plugins.io.spring.dependency.management)
}

gradle.sharedServices.registerIfAbsent("databaseService", DatabaseService::class.java)

val generateJooqTask = tasks.register<GenerateJooqTask>("generateJooq") {
    description = "Generates the JOOQ sources"
}

tasks {
    compileJava {
        dependsOn(generateJooqTask)
    }
}

sourceSets {
    main {
        java {
            srcDir(generateJooqTask.flatMap { it.outputDirectory })
        }
    }
}

dependencies {
    implementation(libs.bundles.taurus.implementation)
    developmentOnly(libs.bundles.taurus.developmentOnly)
    testImplementation(libs.bundles.taurus.testImplementation)
    testRuntimeOnly(libs.bundles.taurus.testRuntimeOnly)
    runtimeOnly(libs.bundles.taurus.runtimeOnly)
}

