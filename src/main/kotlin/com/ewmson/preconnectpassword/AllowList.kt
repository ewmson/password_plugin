package com.ewmson.preconnectpassword

import com.mojang.authlib.GameProfile
import net.minecraft.server.players.NameAndId
import net.minecraft.server.players.PlayerList
import net.minecraft.server.players.UserWhiteListEntry

class AllowList(val playerList: PlayerList) {
    fun addUserToAllowlist(profile: GameProfile): Boolean {
        return playerList.whiteList.add(UserWhiteListEntry(NameAndId(profile)))
    }

    fun removeUserFromAllowlist(profile: GameProfile): Boolean {
        return playerList.whiteList.remove(UserWhiteListEntry(NameAndId(profile)))
    }

    fun isUserAllowListed(profile: GameProfile): Boolean {
        return playerList.whiteList.isWhiteListed(NameAndId(profile))
    }
}