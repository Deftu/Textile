package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.minecraft.HoverEvent
import net.minecraft.world.item.ItemStack
import net.minecraft.network.chat.HoverEvent as VanillaHoverEvent

//? if >=26.1
import net.minecraft.world.item.ItemStackTemplate

//? if <1.20 {
/*import net.minecraft.nbt.CompoundTag
*///?}

/** A hover event that needs game objects. */
public interface PlatformHoverEvent : HoverEvent {
    public data class ShowItem(public val value: ItemStack) : PlatformHoverEvent {
        override fun toVanilla(): VanillaHoverEvent {
            //? if >=26.1 {
            return VanillaHoverEvent.ShowItem(ItemStackTemplate.fromNonEmptyStack(value))
            //?} else if >=1.21.5 {
            /*return VanillaHoverEvent.ShowItem(value)
            *///?} else if >=1.20 {
            /*return VanillaHoverEvent(VanillaHoverEvent.Action.SHOW_ITEM, VanillaHoverEvent.ItemStackInfo(value))
            *///?} else {
            /*val nbt = value.writeNbt(CompoundTag()).toString()
            return VanillaHoverEvent(VanillaHoverEvent.Action.SHOW_ITEM, VanillaContents.literal(nbt))
            *///?}
        }
    }

    public data class ShowEntity(public val value: EntityTooltipInfo) : PlatformHoverEvent {
        override fun toVanilla(): VanillaHoverEvent {
            //? if >=1.21.5 {
            return VanillaHoverEvent.ShowEntity(value.convert())
            //?} else {
            /*return VanillaHoverEvent(VanillaHoverEvent.Action.SHOW_ENTITY, value.convert())
            *///?}
        }
    }

    /** An event Textile has no type for, or one whose data is broken, kept as it came. */
    public data class Vanilla(public val event: VanillaHoverEvent) : PlatformHoverEvent {
        override fun toVanilla(): VanillaHoverEvent {
            return event
        }
    }

    public fun toVanilla(): VanillaHoverEvent
}
