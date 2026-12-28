package com.ironfight.server.auth

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.exceptions.JWTVerificationException
import java.time.Duration
import java.time.Instant
import java.util.Date

/** Identitas dari access token yang sudah terverifikasi. */
data class AuthPrincipal(val accountId: String, val username: String)

/** Access token HS256. Klaim: sub=accountId, username, iat, exp (+ iss). */
class JwtConfig(secret: ByteArray, private val accessTtl: Duration) {
    private val algorithm = Algorithm.HMAC256(secret)
    private val verifier = JWT.require(algorithm).withIssuer(ISSUER).build()

    fun issueAccessToken(accountId: String, username: String, now: Instant = Instant.now()): String =
        JWT.create()
            .withIssuer(ISSUER)
            .withSubject(accountId)
            .withClaim("username", username)
            .withIssuedAt(Date.from(now))
            .withExpiresAt(Date.from(now.plus(accessTtl)))
            .sign(algorithm)

    fun verifyAccessToken(token: String): AuthPrincipal? {
        return try {
            val decoded = verifier.verify(token)
            val username = decoded.getClaim("username").asString() ?: return null
            AuthPrincipal(accountId = decoded.subject, username = username)
        } catch (e: JWTVerificationException) {
            null
        }
    }

    companion object {
        const val ISSUER = "ironfight-server"
    }
}
