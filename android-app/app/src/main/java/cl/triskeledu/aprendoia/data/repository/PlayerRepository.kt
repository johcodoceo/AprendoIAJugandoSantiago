package cl.triskeledu.aprendoia.data.repository

import cl.triskeledu.aprendoia.data.local.PlayerDao
import cl.triskeledu.aprendoia.data.local.PlayerEntity
import cl.triskeledu.aprendoia.domain.PasswordCodec
import cl.triskeledu.aprendoia.domain.PlayerDraft
import cl.triskeledu.aprendoia.domain.PlayerEdit
import java.util.Locale

class DuplicateAliasException : Exception("Alias ocupado")
class PlayerNotFoundException : Exception("El jugador ya no existe")
class IncorrectCurrentPasswordException : Exception("Contraseña actual incorrecta")

class PlayerRepository(private val dao: PlayerDao) {
    val players = dao.observePlayers()

    private fun key(alias: String) = alias.trim().lowercase(Locale.ROOT)

    suspend fun add(input: PlayerDraft) {
        val aliasKey = key(input.alias)
        if (dao.findByAlias(aliasKey) != null) throw DuplicateAliasException()
        val salt = PasswordCodec.newSalt()
        dao.insert(
            PlayerEntity(
                name = input.name.trim(), alias = input.alias.trim(), aliasKey = aliasKey,
                passwordHash = PasswordCodec.hash(salt, input.password),
                salt = salt, avatarId = input.avatarId,
                email = input.email.trim(), phone = input.phone.trim(), address = input.address.trim()
            )
        )
    }

    suspend fun authenticatePlayer(alias: String, password: String): PlayerEntity? {
        val player = dao.findByAlias(key(alias)) ?: return null
        return player.takeIf { PasswordCodec.verify(it.salt, password, it.passwordHash) }
    }

    suspend fun edit(id: Long, input: PlayerEdit) {
        val player = dao.findById(id) ?: throw PlayerNotFoundException()
        val aliasKey = key(input.alias)
        if (dao.findByAlias(aliasKey)?.id?.let { it != id } == true) throw DuplicateAliasException()
        dao.update(player.copy(name = input.name.trim(), alias = input.alias.trim(), aliasKey = aliasKey, avatarId = input.avatarId,
            email = input.email?.trim() ?: player.email,
            phone = input.phone?.trim() ?: player.phone,
            address = input.address?.trim() ?: player.address))
    }

    suspend fun changePassword(id: Long, currentPassword: String, newPassword: String) {
        val player = dao.findById(id) ?: throw PlayerNotFoundException()
        if (!PasswordCodec.verify(player.salt, currentPassword, player.passwordHash)) {
            throw IncorrectCurrentPasswordException()
        }
        val nextSalt = PasswordCodec.newSalt()
        dao.update(player.copy(salt = nextSalt, passwordHash = PasswordCodec.hash(nextSalt, newPassword)))
    }

    suspend fun delete(id: Long) {
        dao.findById(id)?.let { dao.delete(it) } ?: throw PlayerNotFoundException()
    }
}
