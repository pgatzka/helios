package io.github.pgatzka.helios.buildlogic.task

import io.github.pgatzka.helios.buildlogic.HeliosStrategy
import io.github.pgatzka.helios.buildlogic.service.DatabaseService
import org.flywaydb.core.Flyway
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.services.ServiceReference
import org.gradle.api.tasks.*
import org.jooq.codegen.GenerationTool
import org.jooq.meta.jaxb.*
import org.jooq.meta.jaxb.Target
import org.testcontainers.postgresql.PostgreSQLContainer

abstract class GenerateJooqTask : DefaultTask() {

    init {
        migrationsDirectory.convention(project.layout.projectDirectory.dir("src/main/resources/db/migration"))
        outputDirectory.convention(project.layout.buildDirectory.dir("generated-sources/jooq"))
    }

    @get:ServiceReference("databaseService")
    abstract val databaseService: Property<DatabaseService>

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    @get:IgnoreEmptyDirectories
    abstract val migrationsDirectory: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun run() {
        val database = databaseService.map { it.container() }.get()

        migrate(database)
        generate(database)

    }

    private fun migrate(database: PostgreSQLContainer) {
        Flyway.configure()
            .dataSource(database.jdbcUrl, database.username, database.password)
            .locations(migrationsDirectory.map { "filesystem:${it.asFile.absolutePath}" }.get())
            .load()
            .migrate()
    }

    private fun generate(database: PostgreSQLContainer) {
        val configuration = Configuration()
            .withJdbc(
                Jdbc()
                    .withUrl(database.jdbcUrl)
                    .withUsername(database.username)
                    .withPassword(database.password)
            )
            .withGenerator(
                Generator()
                    .withDatabase(
                        Database()
                            .withInputSchema("public")
                            .withExcludes("flyway_schema_history")
                    )
                    .withTarget(
                        Target()
                            .withDirectory(outputDirectory.get().asFile.absolutePath)
                    )
                    .withGenerate(
                        Generate()
                            .withPojos(true)
                            .withPojosAsJavaRecordClasses(true)
                            .withPojosEqualsAndHashCode(false)
                            .withPojosToString(false)
                            .withFluentSetters(true)
                            .withGlobalObjectReferences(false)
                    )
                    .withStrategy(Strategy().withName(HeliosStrategy::class.java.canonicalName))
            )

        GenerationTool.generate(configuration)
    }

}