package com.ewmson.preconnectpassword

import net.fabricmc.fabric.api.networking.v1.ServerLoginConnectionEvents
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.networking.v1.LoginPacketSender
import net.fabricmc.fabric.api.networking.v1.ServerLoginNetworking
import net.minecraft.resources.Identifier
import net.minecraft.server.MinecraftServer
import net.minecraft.text.Text
import net.minecraft.server.network.ServerLoginPacketListenerImpl
import org.slf4j.LoggerFactory

object PreConnectPassword : ModInitializer {
    const val MOD_ID: String = "preconnectpassword"

    private val LOGGER = LoggerFactory.getLogger(MOD_ID)

    override fun onInitialize() {
        ServerLoginConnectionEvents.QUERY_START.register { handler,
                                                           server,
                                                           sender,
                                                           synchronizer ->
            handler.disconnect(Text.literal("AHHHHHHH"))
        }
    }

    fun id(path: String): Identifier = Identifier.fromNamespaceAndPath(MOD_ID, path)
}
