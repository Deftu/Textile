package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.minecraft.MCTextBuilder
import dev.deftu.textile.minecraft.MCTextStyle
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack

//? if >=1.21.11 {
import net.minecraft.resources.Identifier
//?} else {
/*import net.minecraft.resources.ResourceLocation as Identifier
*///?}

public fun MCTextStyle.hover(item: ItemStack): MCTextStyle {
    return hoverEvent(PlatformHoverEvent.ShowItem(item))
}

public fun MCTextStyle.hover(entity: Entity): MCTextStyle {
    return hoverEvent(PlatformHoverEvent.ShowEntity(EntityTooltipInfo.of(entity)))
}

public fun MCTextStyle.font(font: Identifier): MCTextStyle {
    return font(font.toString())
}

public fun MCTextBuilder.hover(item: ItemStack): MCTextBuilder {
    return style(MCTextStyle().hover(item))
}

public fun MCTextBuilder.hover(entity: Entity): MCTextBuilder {
    return style(MCTextStyle().hover(entity))
}

public fun MCTextBuilder.font(font: Identifier): MCTextBuilder {
    return font(font.toString())
}
