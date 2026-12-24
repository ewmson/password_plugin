package com.ewmson.preconnectpassword.mixin;

import com.ewmson.preconnectpassword.InputPasswordTask;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class ServerCommonPacketListenerImplMixin {
    @WrapOperation(
            method = "handleCustomClickAction",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/MinecraftServer;handleCustomClickAction(Lnet/minecraft/resources/Identifier;Ljava/util/Optional;)V"
            )
    )
    private void interceptDialogAction(
            MinecraftServer server,
            Identifier id,
            @SuppressWarnings("OptionalUsedAsFieldOrParameterType") Optional<Tag> payload,
            Operation<Void> original
    ) {
        if ((Object) this instanceof ServerConfigurationPacketListenerImpl configHandler) {
            if (InputPasswordTask.handleDialogSubmit(configHandler, server, id, payload.orElse(null))) {
                return;
            }
        }
        original.call(server, id, payload);
    }
}