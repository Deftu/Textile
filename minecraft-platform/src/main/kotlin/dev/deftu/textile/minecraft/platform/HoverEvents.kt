package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.minecraft.HoverEvent
import net.minecraft.network.chat.HoverEvent as VanillaHoverEvent

//? if <1.20 {
/*import net.minecraft.nbt.NbtException
import net.minecraft.nbt.SnbtParser
import net.minecraft.world.item.ItemStack
*///?}

public object HoverEvents {
    @JvmStatic
    public fun wrap(event: VanillaHoverEvent): HoverEvent {
        return wrapAt(event, 0)
    }

    /** `null` for an event that is not from Textile. */
    @JvmStatic
    public fun convert(event: HoverEvent): VanillaHoverEvent? {
        return when (event) {
            is PlatformHoverEvent -> event.toVanilla()

            //? if >=1.21.5 {
            is HoverEvent.ShowText -> VanillaHoverEvent.ShowText(VanillaText.convert(event.value))

            //?} else {
            /*is HoverEvent.ShowText -> VanillaHoverEvent(VanillaHoverEvent.Action.SHOW_TEXT, VanillaText.convert(event.value))
            *///?}
            else -> null
        }
    }

    internal fun wrapAt(event: VanillaHoverEvent, depth: Int): HoverEvent {
        //? if >=1.21.5 {
        return when (event) {
            is VanillaHoverEvent.ShowText -> HoverEvent.ShowText(VanillaText.wrapAt(event.value, depth))

            //? if >=26.1 {
            // A stack cannot be made before a world has loaded the item's components.
            is VanillaHoverEvent.ShowItem if !event.item.item().areComponentsBound() -> PlatformHoverEvent.Vanilla(event)

            is VanillaHoverEvent.ShowItem -> PlatformHoverEvent.ShowItem(event.item.create())

            //?} else {
            /*is VanillaHoverEvent.ShowItem -> PlatformHoverEvent.ShowItem(event.item)
            *///?}
            is VanillaHoverEvent.ShowEntity -> PlatformHoverEvent.ShowEntity(EntityTooltipInfo.wrap(event.entity, depth))

            else -> PlatformHoverEvent.Vanilla(event)
        }
        //?} else if >=1.20 {
        /*event.getValue(VanillaHoverEvent.Action.SHOW_TEXT)?.let { text ->
            return HoverEvent.ShowText(VanillaText.wrapAt(text, depth))
        }

        event.getValue(VanillaHoverEvent.Action.SHOW_ITEM)?.let { item ->
            return PlatformHoverEvent.ShowItem(item.itemStack)
        }

        event.getValue(VanillaHoverEvent.Action.SHOW_ENTITY)?.let { entity ->
            return PlatformHoverEvent.ShowEntity(EntityTooltipInfo.wrap(entity, depth))
        }

        return PlatformHoverEvent.Vanilla(event)
        *///?} else {
        /*return when (event.action) {
            VanillaHoverEvent.Action.SHOW_TEXT -> HoverEvent.ShowText(VanillaText.wrapAt(event.value, depth))
            VanillaHoverEvent.Action.SHOW_ITEM -> parseItem(event.value.string)?.let { item -> PlatformHoverEvent.ShowItem(item) }
            VanillaHoverEvent.Action.SHOW_ENTITY -> EntityTooltipInfo.parse(event.value.string)
                ?.let { entity -> PlatformHoverEvent.ShowEntity(entity) }
            else -> null
        } ?: PlatformHoverEvent.Vanilla(event)
        *///?}
    }

    //? if <1.20 {
    /*private fun parseItem(value: String): ItemStack? {
        return try {
            ItemStack.fromNbt(SnbtParser.parse(value))
        } catch (_: NbtException) {
            null
        }
    }
    *///?}
}
