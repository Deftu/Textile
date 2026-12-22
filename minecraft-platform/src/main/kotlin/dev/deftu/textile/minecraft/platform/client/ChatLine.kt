package dev.deftu.textile.minecraft.platform.client

import dev.deftu.textile.Text
import dev.deftu.textile.minecraft.platform.asVanilla
import net.minecraft.client.gui.components.ChatComponent
import net.minecraft.network.chat.Component

//? if >=26.1 {
import net.minecraft.client.multiplayer.chat.GuiMessage
//?} else {
/*import net.minecraft.client.GuiMessage
*///?}

/**
 * A line from [ClientChat.show]. Safe to use from any thread.
 *
 * Once the line is gone, because the chat was cleared or 100 newer lines came in, nothing here has an effect.
 */
public class ChatLine internal constructor(content: Component) {
    // A line shown from another thread can be changed on the game's thread before it is added.
    private var pending: Component? = content
    private var message: GuiMessage? = null

    /**
     * Changes the text and keeps the line where it is. It shows up again if it had faded out.
     *
     * The game lays out the whole chat again for this, so don't call it every frame.
     */
    public fun replace(text: Text) {
        val component = text.asVanilla()
        ClientHud.run { hud ->
            if (pending != null) {
                pending = component
                return@run
            }

            update(hud.chat) { messages, index ->
                val replacement = withContent(messages[index], component, hud.guiTicks)
                messages[index] = replacement
                message = replacement
            }
        }
    }

    public fun remove() {
        ClientHud.run { hud ->
            pending = null
            update(hud.chat) { messages, index ->
                messages.removeAt(index)
                message = null
            }
        }
    }

    internal fun show(chat: ChatComponent) {
        val component = pending ?: return
        pending = null
        val previous = chat.allMessages.firstOrNull()
        //? if >=26.1 {
        chat.addClientSystemMessage(component)
        //?} else {
        /*chat.addMessage(component)
        *///?}
        // Another mod can stop the line from being added.
        message = chat.allMessages.firstOrNull()?.takeIf { newest -> newest !== previous }
    }

    private fun update(chat: ChatComponent, change: (MutableList<GuiMessage>, Int) -> Unit) {
        val current = message ?: return
        val messages = chat.allMessages
        // Two lines can be equal, so only the same instance is this one.
        val index = messages.indexOfFirst { candidate -> candidate === current }
        if (index < 0) {
            message = null
            return
        }

        change(messages, index)
        val scroll = chat.chatScrollbarPos
        chat.rescaleChat()
        chat.chatScrollbarPos = scroll
        // Moves back into range if the chat got shorter.
        chat.scrollChat(0)
    }

    private fun withContent(message: GuiMessage, content: Component, time: Int): GuiMessage {
        //? if >=26.1 {
        return GuiMessage(time, content, message.signature(), message.source(), message.tag())
        //?} else if >=1.20 {
        /*return GuiMessage(time, content, message.signature(), message.tag())
        *///?} else {
        /*return GuiMessage(time, content, message.id)
        *///?}
    }
}
