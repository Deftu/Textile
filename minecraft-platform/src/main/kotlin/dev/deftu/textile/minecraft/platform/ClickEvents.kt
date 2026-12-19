package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.minecraft.ClickEvent
import net.minecraft.network.chat.ClickEvent as VanillaClickEvent

//? if >=1.21.5 {
import java.net.URI
import java.net.URISyntaxException
//?}

public object ClickEvents {
    @JvmStatic
    public fun wrap(event: VanillaClickEvent): ClickEvent {
        //? if >=1.21.5 {
        return when (event) {
            is VanillaClickEvent.OpenUrl -> ClickEvent.OpenUrl(event.uri.toString())

            is VanillaClickEvent.OpenFile -> ClickEvent.OpenFile(event.path)

            is VanillaClickEvent.RunCommand -> ClickEvent.RunCommand(event.command)

            is VanillaClickEvent.SuggestCommand -> ClickEvent.SuggestCommand(event.command)

            is VanillaClickEvent.ChangePage -> ClickEvent.ChangePage(event.page)

            is VanillaClickEvent.CopyToClipboard -> ClickEvent.CopyToClipboard(event.value)

            //? if >=1.21.6 {
            is VanillaClickEvent.ShowDialog -> PlatformClickEvent.ShowDialog(event.dialog)

            is VanillaClickEvent.Custom -> PlatformClickEvent.Custom(event.id, event.payload.orElse(null))

            //?}
            else -> PlatformClickEvent.Vanilla(event)
        }
        //?} else {
        /*return when (event.action) {
            VanillaClickEvent.Action.OPEN_URL -> ClickEvent.OpenUrl(event.value)
            VanillaClickEvent.Action.OPEN_FILE -> ClickEvent.OpenFile(event.value)
            VanillaClickEvent.Action.RUN_COMMAND -> ClickEvent.RunCommand(event.value)
            VanillaClickEvent.Action.SUGGEST_COMMAND -> ClickEvent.SuggestCommand(event.value)
            VanillaClickEvent.Action.CHANGE_PAGE -> event.value.toIntOrNull()?.let { page -> ClickEvent.ChangePage(page) }
            //? if >=1.20
            VanillaClickEvent.Action.COPY_TO_CLIPBOARD -> ClickEvent.CopyToClipboard(event.value)
            else -> null
        } ?: PlatformClickEvent.Vanilla(event)
        *///?}
    }

    /** `null` if this Minecraft version cannot hold [event], such as a link that is not a valid address. */
    @JvmStatic
    public fun convert(event: ClickEvent): VanillaClickEvent? {
        //? if >=1.21.5 {
        return when (event) {
            is PlatformClickEvent -> event.toVanilla()
            is ClickEvent.OpenUrl -> parseUri(event.url)?.let { uri -> VanillaClickEvent.OpenUrl(uri) }
            is ClickEvent.OpenFile -> VanillaClickEvent.OpenFile(event.path)
            is ClickEvent.RunCommand -> VanillaClickEvent.RunCommand(event.command)
            is ClickEvent.SuggestCommand -> VanillaClickEvent.SuggestCommand(event.command)
            is ClickEvent.ChangePage -> VanillaClickEvent.ChangePage(event.page)
            is ClickEvent.CopyToClipboard -> VanillaClickEvent.CopyToClipboard(event.value)
            else -> null
        }
        //?} else {
        /*return when (event) {
            is PlatformClickEvent -> event.toVanilla()

            is ClickEvent.OpenUrl -> VanillaClickEvent(VanillaClickEvent.Action.OPEN_URL, event.url)

            is ClickEvent.OpenFile -> VanillaClickEvent(VanillaClickEvent.Action.OPEN_FILE, event.path)

            is ClickEvent.RunCommand -> VanillaClickEvent(VanillaClickEvent.Action.RUN_COMMAND, event.command)

            is ClickEvent.SuggestCommand -> VanillaClickEvent(VanillaClickEvent.Action.SUGGEST_COMMAND, event.command)

            is ClickEvent.ChangePage -> VanillaClickEvent(VanillaClickEvent.Action.CHANGE_PAGE, event.page.toString())

            //? if >=1.20
            is ClickEvent.CopyToClipboard -> VanillaClickEvent(VanillaClickEvent.Action.COPY_TO_CLIPBOARD, event.value)

            else -> null
        }
        *///?}
    }

    //? if >=1.21.5 {
    private fun parseUri(value: String): URI? {
        return try {
            URI(value)
        } catch (_: URISyntaxException) {
            null
        }
    }
    //?}
}
