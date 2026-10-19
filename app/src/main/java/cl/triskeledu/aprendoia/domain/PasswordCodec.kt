package cl.triskeledu.aprendoia.domain

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale

/** Solo para cuentas locales de práctica; para un producto real usar autenticación especializada. */
object PasswordCodec {
    fun newSalt(): String = ByteArray(16).also { SecureRandom().nextBytes(it) }
        .joinToString("") { "%02x".format(it) }

    fun hash(salt: String, password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest("$salt:$password".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(Locale.ROOT, it.toInt() and 0xff) }

    fun verify(salt: String, password: String, expected: String): Boolean =
        MessageDigest.isEqual(hash(salt, password).toByteArray(), expected.toByteArray())
}
