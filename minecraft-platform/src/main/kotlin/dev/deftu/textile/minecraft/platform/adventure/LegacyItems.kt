//? if <1.20 {
/*package dev.deftu.textile.minecraft.platform.adventure

import net.kyori.adventure.key.Key
import net.kyori.adventure.nbt.api.BinaryTagHolder
import net.kyori.adventure.text.event.HoverEvent
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtException
import net.minecraft.nbt.SnbtParser
import net.minecraft.world.item.ItemStack

/^* Adventure has no damage value, so it is kept in the tag, where Minecraft has put it since 1.13. ^/
// Adventure replaced tags with data components, which 1.8.9 does not have.
@Suppress("DEPRECATION")
internal object LegacyItems {
    private const val DAMAGE = "Damage"

    fun write(item: ItemStack): HoverEvent.ShowItem {
        val nbt = item.writeNbt(CompoundTag())
        val tag = nbt.getCompound("tag").copy() as CompoundTag
        if (nbt.getShort(DAMAGE).toInt() != 0) {
            tag.putShort(DAMAGE, nbt.getShort(DAMAGE))
        }

        val holder = if (tag.isEmpty) null else BinaryTagHolder.binaryTagHolder(tag.toString())
        return HoverEvent.ShowItem.showItem(Key.key(nbt.getString("id")), nbt.getByte("Count").toInt(), holder)
    }

    /^* `null` if 1.8.9 has no such item or its tag is broken. ^/
    fun read(item: HoverEvent.ShowItem): ItemStack? {
        val tag = try {
            item.nbt()?.let { holder -> SnbtParser.parse(holder.string()) } ?: CompoundTag()
        } catch (_: NbtException) {
            return null
        }

        val nbt = CompoundTag()
        nbt.putString("id", item.item().asString())
        nbt.putByte("Count", item.count().toByte())
        nbt.putShort(DAMAGE, tag.getShort(DAMAGE))
        tag.remove(DAMAGE)
        if (!tag.isEmpty) {
            nbt.put("tag", tag)
        }

        return ItemStack.fromNbt(nbt)
    }
}
*///?}
