package com.ewmson.preconnectpassword

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import net.fabricmc.loader.api.FabricLoader
import org.slf4j.LoggerFactory
import java.nio.file.Files
import java.nio.file.Path
import java.security.SecureRandom
import java.util.*

@Serializable
data class PreConnectConfig(
    val password: String,
    val dialogTitle: String = "Login to Server :3",
    val prompt: String = "You are not yet allowlisted, please enter the password.",
    val wrongPasswordMessage: String = "Wrong password, try again. :(",
    val disconnectMessage: String = "Disconnected from server. :(",
) {
    companion object {
        private val LOGGER = LoggerFactory.getLogger(PreConnectPassword.MOD_ID)

        private val JSON = Json {
            prettyPrint = true
            encodeDefaults = true
            ignoreUnknownKeys = true
        }

        val path: Path =
            FabricLoader.getInstance().configDir.resolve("${PreConnectPassword.MOD_ID}.json")
        
        fun load(): PreConnectConfig {
            if (Files.notExists(path)) {
                val defaults = PreConnectConfig(password = generatePassword())
                Files.createDirectories(path.parent)
                Files.writeString(path, JSON.encodeToString(serializer(), defaults))
                LOGGER.info("[PreConnectPassword] Generated a random password in {}", path)
                return defaults
            }

            val config = try {
                JSON.decodeFromString(serializer(), Files.readString(path))
            } catch (e: SerializationException) {
                throw IllegalStateException("Could not read config file $path: ${e.message}", e)
            }
            require(config.password.isNotBlank()) { "Config file $path: password must not be empty" }
            return config
        }

        private fun generatePassword(): String {
            val bytes = ByteArray(18)
            SecureRandom().nextBytes(bytes)
            return Base64.getEncoder().withoutPadding().encodeToString(bytes)
        }
    }
}
