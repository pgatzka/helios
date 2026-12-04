import io.github.pgatzka.helios.buildlogic.service.DatabaseService
import io.github.pgatzka.helios.buildlogic.task.GenerateJooqTask

plugins {
    id("helios.java")
}

gradle.sharedServices.registerIfAbsent("databaseService", DatabaseService::class.java)

tasks {
    register<GenerateJooqTask>("generateJooq")
}