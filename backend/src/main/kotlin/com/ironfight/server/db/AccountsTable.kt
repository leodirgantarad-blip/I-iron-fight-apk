package com.ironfight.server.db

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp

/** Tabel accounts (lihat V1__init.sql). */
object AccountsTable : Table("accounts") {
    val id = uuid("id")
    val username = varchar("username", 24).uniqueIndex()
    val usernameLower = varchar("username_lower", 24).uniqueIndex()
    val passwordHash = text("password_hash")
    val createdAt = timestamp("created_at")
    val lastLoginAt = timestamp("last_login_at").nullable()

    override val primaryKey = PrimaryKey(id)
}

/** Tabel account_bans: expiresAt null berarti ban permanen. */
object AccountBansTable : Table("account_bans") {
    val accountId = uuid("account_id")
    val reason = text("reason")
    val expiresAt = timestamp("expires_at").nullable()

    override val primaryKey = PrimaryKey(accountId)
}
