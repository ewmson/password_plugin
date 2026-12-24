package com.ewmson.preconnectpassword

import net.minecraft.ChatFormatting
import net.minecraft.core.Holder
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.common.ClientboundClearDialogPacket
import net.minecraft.network.protocol.common.ClientboundShowDialogPacket
import net.minecraft.resources.Identifier
import net.minecraft.server.MinecraftServer
import net.minecraft.server.dialog.*
import net.minecraft.server.dialog.action.CustomAll
import net.minecraft.server.dialog.body.DialogBody
import net.minecraft.server.dialog.body.PlainMessage
import net.minecraft.server.dialog.input.TextInput
import net.minecraft.server.network.ConfigurationTask
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl
import java.util.*
import java.util.function.Consumer


class InputPasswordTask :
    ConfigurationTask {
    companion object {
        val TYPE = ConfigurationTask.Type("ewmson_preconnectpassword:password_verification")
        val SUBMIT_PASSWORD_ACTION_ID =
            Identifier.fromNamespaceAndPath("ewmson_preconnectpassword", "submit_password")
        val DISCONNECT_ACTION_ID =
            Identifier.fromNamespaceAndPath("ewmson_preconnectpassword", "disconnect")
        const val SERVER_PASSWORD = "insecure_password"

        @JvmStatic
        fun handleDialogSubmit(
            handler: ServerConfigurationPacketListenerImpl,
            server: MinecraftServer,
            actionID: Identifier,
            payload: Tag?

        ): Boolean {
            return when (actionID) {
                DISCONNECT_ACTION_ID -> {
                    handler.send(ClientboundClearDialogPacket.INSTANCE)
                    disconnectFromDialog(handler, server, "Disconnected from server. :(")
                    true
                }

                SUBMIT_PASSWORD_ACTION_ID -> {
                    val compound = payload as? CompoundTag
                    val submittedPassword = compound?.getStringOr("password", "") ?: ""

                    if (submittedPassword == SERVER_PASSWORD) {
                        val allowList = AllowList(server.playerList)
                        allowList.addUserToAllowlist(handler.owner)
                        handler.completeTask(TYPE)

                    } else {
                        handler.send(
                            ClientboundShowDialogPacket(
                                Holder.direct(
                                    buildDialog(
                                        Component.literal("Wrong password, try again. :(")
                                            .withStyle(ChatFormatting.RED)
                                    )
                                )
                            )
                        )
                    }
                    true
                }

                else -> false
            }
        }

        fun buildDialog(error: Component? = null): Dialog {
            return ConfirmationDialog(
                CommonDialogData(
                    Component.literal("Login to Server :3"),
                    Optional.empty(),
                    false,
                    false,
                    DialogAction.CLOSE,
                    buildList<DialogBody> {
                        add(
                            PlainMessage(
                                Component.literal("You are not yet allowlisted, please enter the password."),
                                200
                            )
                        )
                        if (error != null) add(PlainMessage(error, 200))
                    },
                    listOf(
                        Input(
                            "password", TextInput(
                                200, Component.literal(("Password")), true, "", 64, Optional.empty()
                            )
                        )
                    )
                ),
                ActionButton(
                    CommonButtonData(
                        Component.literal("Submit"),
                        200
                    ),
                    Optional.of(CustomAll(SUBMIT_PASSWORD_ACTION_ID, Optional.empty()))
                ),
                ActionButton(
                    CommonButtonData(CommonComponents.GUI_DISCONNECT, 200),
                    Optional.of(CustomAll(DISCONNECT_ACTION_ID, Optional.empty()))
                )
            )
        }

        private fun disconnectFromDialog(
            handler: ServerConfigurationPacketListenerImpl,
            server: MinecraftServer,
            reason: String
        ) {
            // unfortunately I was seeing issues with the dialog box where we would sometimes hang on the vanilla client.
            // running the disconnect in the server execute gives the right ordering.
            handler.send(ClientboundClearDialogPacket.INSTANCE)
            server.execute {
                handler.disconnect(Component.literal(reason))
            }
        }
    }

    override fun type(): ConfigurationTask.Type = TYPE

    override fun start(connection: Consumer<Packet<*>>) {
        connection.accept(ClientboundShowDialogPacket(Holder.direct(buildDialog())))

    }


}