package com.ewmson.preconnectpassword

import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents
import net.minecraft.resources.Identifier
import org.slf4j.LoggerFactory

object PreConnectPassword : ModInitializer {
    const val MOD_ID: String = "ewmson_preconnectpassword"

    private val LOGGER = LoggerFactory.getLogger(MOD_ID)


    override fun onInitialize() {
        ServerConfigurationConnectionEvents.CONFIGURE.register { handler, server ->
            val allowList = AllowList(server.playerList)
            val playerProfile = handler.owner

            LOGGER.info("[PreConnectPassword] Player profile is ${playerProfile.name} ${playerProfile.id}")
            if (allowList.isUserAllowListed(playerProfile)) {
                // let them continue through everything
                return@register
            }

            handler.addTask(InputPasswordTask())
//            impl.disconnect(Component.literal("AHHHHHHH"))
        }
    }

    fun id(path: String): Identifier = Identifier.fromNamespaceAndPath(MOD_ID, path)
}

