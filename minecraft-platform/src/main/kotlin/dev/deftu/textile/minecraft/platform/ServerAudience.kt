package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.Text
import dev.deftu.textile.minecraft.MCAudience
import dev.deftu.textile.minecraft.MCTitle
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer

internal class ServerAudience(private val server: MinecraftServer) : MCAudience {
    override fun sendChat(text: Text) {
        val message = text.asVanilla()
        onServerThread {
            //? if >=1.20 {
            server.sendSystemMessage(message)
            //?} else {
            /*server.sendMessage(message)
            *///?}
            forEachPlayer { player -> PlayerMessages.sendChat(player, message) }
        }
    }

    override fun sendActionBar(text: Text) {
        val message = PlayerMessages.actionBar(text)
        onServerThread {
            forEachPlayer { player -> PlayerMessages.sendActionBar(player, message) }
        }
    }

    override fun showTitle(title: MCTitle) {
        val packets = PlayerMessages.titlePackets(title)
        onServerThread {
            forEachPlayer { player -> PlayerMessages.send(player, packets) }
        }
    }

    // The player list is not safe to read from other threads.
    private fun onServerThread(action: () -> Unit) {
        if (server.isSameThread) {
            action()
            return
        }

        //? if >=1.20 {
        server.execute(action)
        //?} else {
        /*server.submit(action)
        *///?}
    }

    private inline fun forEachPlayer(action: (ServerPlayer) -> Unit) {
        //? if >=1.20 {
        server.playerList.players.forEach(action)
        //?} else {
        /*server.playerManager.all.forEach(action)
        *///?}
    }
}
