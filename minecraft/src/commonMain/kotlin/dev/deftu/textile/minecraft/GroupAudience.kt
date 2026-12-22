package dev.deftu.textile.minecraft

import dev.deftu.textile.Text

internal class GroupAudience(private val audiences: List<MCAudience>) : MCAudience {
    override fun sendChat(text: Text) {
        audiences.forEach { audience -> audience.sendChat(text) }
    }

    override fun sendActionBar(text: Text) {
        audiences.forEach { audience -> audience.sendActionBar(text) }
    }

    override fun showTitle(title: MCTitle) {
        audiences.forEach { audience -> audience.showTitle(title) }
    }
}
