package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.Text
import net.minecraft.world.entity.Entity
import java.util.UUID

//? if >=1.20 {
import net.minecraft.network.chat.HoverEvent
import net.minecraft.world.entity.EntityType
//?} else {
/*import dev.deftu.textile.minecraft.MCText
import dev.deftu.textile.minecraft.toLegacyString
import net.minecraft.entity.Entities
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtException
import net.minecraft.nbt.SnbtParser
import net.minecraft.network.chat.Component as VanillaComponent
*///?}

//? if >=1.20.4
import java.util.Optional

public data class EntityTooltipInfo(
    //? if >=1.20 {
    public val type: EntityType<*>,
    //?} else {
    /*public val type: String?,
    *///?}
    public val uuid: UUID,
    public val name: Text?,
) {
    public companion object {
        @JvmStatic
        public fun of(entity: Entity): EntityTooltipInfo {
            return EntityTooltipInfo(
                //? if >=1.20 {
                entity.type,
                entity.uuid,
                VanillaText.wrap(entity.name),
                //?} else {
                /*Entities.getKey(entity),
                entity.uuid,
                Text.literal(entity.name),
                *///?}
            )
        }

        //? if >=1.20 {
        internal fun wrap(content: HoverEvent.EntityTooltipInfo, depth: Int): EntityTooltipInfo {
            //? if >=1.21.5 {
            val uuid = content.uuid
            //?} else {
            /*val uuid = content.id
            *///?}
            //? if >=1.20.4 {
            val name = content.name.orElse(null)
            //?} else {
            /*val name = content.name
            *///?}
            return EntityTooltipInfo(content.type, uuid, name?.let { text -> VanillaText.wrapAt(text, depth) })
        }
        //?} else {
        /*internal fun parse(content: String): EntityTooltipInfo? {
            return try {
                val nbt = SnbtParser.parse(content)
                EntityTooltipInfo(
                    nbt.stringOrNull("type"),
                    UUID.fromString(nbt.getString("id")),
                    nbt.stringOrNull("name")?.let(MCText::parse),
                )
            } catch (_: NbtException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }
        }

        private fun CompoundTag.stringOrNull(key: String): String? {
            return getString(key).takeIf { value -> value.isNotEmpty() }
        }
        *///?}
    }

    //? if >=1.20 {
    internal fun convert(): HoverEvent.EntityTooltipInfo {
        val vanillaName = name?.let(VanillaText::convert)
        //? if >=1.20.4 {
        return HoverEvent.EntityTooltipInfo(type, uuid, Optional.ofNullable(vanillaName))
        //?} else {
        /*return HoverEvent.EntityTooltipInfo(type, uuid, vanillaName)
        *///?}
    }
    //?} else {
    /*internal fun convert(): VanillaComponent {
        val nbt = CompoundTag()
        nbt.putString("id", uuid.toString())
        type?.let { type -> nbt.putString("type", type) }
        name?.let { name -> nbt.putString("name", name.toLegacyString()) }
        return VanillaContents.literal(nbt.toString())
    }
    *///?}
}
