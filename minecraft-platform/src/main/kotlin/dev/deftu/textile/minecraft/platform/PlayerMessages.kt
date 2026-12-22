package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.Text
import dev.deftu.textile.minecraft.MCTitle
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.Packet
import net.minecraft.server.level.ServerPlayer

//? if >=1.20 {
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket
//?} else {
/*import dev.deftu.textile.minecraft.toLegacyString
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket
import net.minecraft.network.packet.s2c.play.TitlesS2CPacket
import net.minecraft.text.LiteralText
*///?}

/** Sends text that is already converted, so that a whole server needs only one conversion. */
internal object PlayerMessages {
    fun sendChat(player: ServerPlayer, message: Component) {
        //? if >=1.20 {
        player.sendSystemMessage(message)
        //?} else {
        /*player.sendMessage(message)
        *///?}
    }

    fun actionBar(text: Text): Component {
        //? if >=1.20 {
        return text.asVanilla()
        //?} else {
        /*// The client ignores the styles of an action bar message, but not codes in its text.
        return LiteralText(text.toLegacyString())
        *///?}
    }

    fun sendActionBar(player: ServerPlayer, message: Component) {
        //? if >=1.20 {
        player.sendSystemMessage(message, true)
        //?} else {
        /*player.connection.sendPacket(ChatMessageS2CPacket(message, 2))
        *///?}
    }

    /** The title comes last, because it is what makes the client show the rest. */
    fun titlePackets(title: MCTitle): List<Packet<*>> {
        val main = title.title.asVanilla()
        val subtitle = title.subtitle.asVanilla()
        //? if >=1.20 {
        return listOf(
            ClientboundSetTitlesAnimationPacket(title.fadeIn, title.stay, title.fadeOut),
            ClientboundSetSubtitleTextPacket(subtitle),
            ClientboundSetTitleTextPacket(main)
        )
        //?} else {
        /*return listOf(
            TitlesS2CPacket(title.fadeIn, title.stay, title.fadeOut),
            TitlesS2CPacket(TitlesS2CPacket.Type.SUBTITLE, subtitle),
            TitlesS2CPacket(TitlesS2CPacket.Type.TITLE, main)
        )
        *///?}
    }

    fun send(player: ServerPlayer, packets: List<Packet<*>>) {
        for (packet in packets) {
            //? if >=1.20 {
            player.connection.send(packet)
            //?} else {
            /*player.connection.sendPacket(packet)
            *///?}
        }
    }
}
