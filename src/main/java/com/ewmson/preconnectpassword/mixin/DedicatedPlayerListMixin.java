package com.ewmson.preconnectpassword.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.dedicated.DedicatedPlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DedicatedPlayerList.class)
public abstract class DedicatedPlayerListMixin {
    @ModifyReturnValue(method = "isWhiteListed", at = @At("RETURN"))
    private boolean bypassIsWhitelisted(boolean original) {
        // we explicitly ignore the whitelist because we present a login prompt which happens after the whitelist is checked.
        // This lets us run on servers with allow whitelist without issues but in case this mod cannot be loaded for some reason
        return true;
    }
}
