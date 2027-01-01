package com.ironfight.server.db

import com.ironfight.server.util.AppConfig
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.sql.Database as ExposedDatabase

/** Membuat pool Hikari, menjalankan migrasi Flyway, lalu menghubungkan Exposed. */
fun initDatabase(config: AppConfig): HikariDataSource {
    val hikari = HikariConfig().apply {
        jdbcUrl = config.databaseUrl
        username = config.databaseUser
        password = config.databasePassword
        maximumPoolSize = 10
        poolName = "ironfight-${config.region.lowercase()}"
        // Neon memutus koneksi idle ~5 menit: refresh koneksi sebelum itu.
        maxLifetime = 4 * 60_000L
        idleTimeout = 2 * 60_000L
        keepaliveTime = 60_000L
        validationTimeout = 5_000L
        connectionTimeout = 30_000L
    }
    val dataSource = HikariDataSource(hikari)

    Flyway.configure()
        .dataSource(dataSource)
        .locations("classpath:db/migration")
        .load()
        .migrate()

    ExposedDatabase.connect(dataSource)
    return dataSource
}
