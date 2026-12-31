package com.ironfight.server.db

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp

/** Tabel refresh_tokens. Hanya hash SHA-256 token yang disimpan. */
object RefreshTokensTable : Table("refresh_tokens") {
    val id = uuid("id")
    val accountId = uuid("account_id").references(AccountsTable.id)
    val tokenHash = varchar("token_hash", 64).uniqueIndex()
    val expiresAt = timestamp("expires_at")
    val revokedAt = timestamp("revoked_at").nullable()
    val createdAt = timestamp("created_at")

    override val primaryKey = PrimaryKey(id)
}
