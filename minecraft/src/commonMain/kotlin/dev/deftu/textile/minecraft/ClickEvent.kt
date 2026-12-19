package dev.deftu.textile.minecraft

/** What a click on text does. Textile's mod adds the events that need game objects. */
public interface ClickEvent {
    /** Minecraft drops the event if [url] is not a valid address. */
    public data class OpenUrl(public val url: String) : ClickEvent

    /** Minecraft ignores it in text that came from a server. */
    public data class OpenFile(public val path: String) : ClickEvent

    public data class RunCommand(public val command: String) : ClickEvent

    public data class SuggestCommand(public val command: String) : ClickEvent

    public data class ChangePage(public val page: Int) : ClickEvent

    /** 1.8.9 has no such event, and Minecraft drops it there. */
    public data class CopyToClipboard(public val value: String) : ClickEvent
}
