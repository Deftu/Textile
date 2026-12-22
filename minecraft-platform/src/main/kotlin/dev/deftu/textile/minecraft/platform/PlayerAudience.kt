package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.Text
import dev.deftu.textile.minecraft.MCAudience
import dev.deftu.textile.minecraft.MCTitle
import net.minecraft.server.level.ServerPlayer

internal class PlayerAudience(private val player: ServerPlayer) : MCAudience {
    override fun sendChat(text: Text) {
        PlayerMessages.sendChat(player, text.asVanilla())
    }

    override fun sendActionBar(text: Text) {
        PlayerMessages.sendActionBar(player, PlayerMessages.actionBar(text))
    }

    override fun showTitle(title: MCTitle) {
        PlayerMessages.send(player, PlayerMessages.titlePackets(title))
    }
}
