package dev.deftu.textile.minecraft.platform.adventure

import com.google.gson.JsonObject
import com.google.gson.JsonParseException
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickEvent
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer
import net.kyori.adventure.text.serializer.json.JSONOptions
import net.minecraft.network.chat.Component as VanillaComponent

//? if >=1.20.5 {
import com.mojang.serialization.JsonOps
import net.minecraft.core.HolderLookup
import net.minecraft.network.chat.ComponentSerialization
//?}

//? if >=1.20
import net.minecraft.SharedConstants

/** Moves the parts that only Minecraft or Adventure understands across as chat JSON. */
//? if >=1.20.5 {
internal class ComponentJson(registries: HolderLookup.Provider) {
//?} else {
/*internal class ComponentJson {
*///?}
    private companion object {
        //? if >=1.20 {
        // Its replacement only works once the game has loaded its version file.
        @Suppress("DEPRECATION")
        private const val DATA_VERSION = SharedConstants.WORLD_VERSION
        //?} else {
        /*private const val DATA_VERSION = 0
        *///?}

        private val GSON = serializerFor(DATA_VERSION)
        private val LEGACY_GSON = serializerFor(0)

        private fun serializerFor(dataVersion: Int): GsonComponentSerializer {
            return GsonComponentSerializer.builder().options(JSONOptions.byDataVersion().at(dataVersion)).build()
        }
    }

    //? if >=1.20.5
    private val ops = registries.createSerializationContext(JsonOps.INSTANCE)

    /** What [event] opens, runs or copies, or `null` if that is not text. */
    fun valueOf(event: ClickEvent): String? {
        // Adventure writes the path of a file until 5.0, and has payloads since 4.22.
        val json = LEGACY_GSON.serializeToTree(Component.empty().clickEvent(event)) as? JsonObject
        val written = json?.getAsJsonObject("clickEvent")?.get("value")?.asString
        return written ?: (event.payload() as? ClickEvent.Payload.Text)?.value()
    }

    /** `null` if Minecraft cannot read [component]. */
    fun decode(component: Component): VanillaComponent? {
        //? if >=1.20.5 {
        val json = GSON.serializeToTree(component)
        return ComponentSerialization.CODEC.parse(ops, json).result().orElse(null)
        //?} else {
        /*return try {
            //? if >=1.20 {
            VanillaComponent.Serializer.fromJson(GSON.serializeToTree(component))
            //?} else {
            /^VanillaComponent.Serializer.fromJson(GSON.serialize(component))
            ^///?}
        } catch (_: JsonParseException) {
            null
        }
        *///?}
    }

    /** `null` if Adventure cannot read [text]. */
    fun encode(text: VanillaComponent): Component? {
        //? if >=1.20.5 {
        val json = ComponentSerialization.CODEC.encodeStart(ops, text).getOrThrow(::IllegalArgumentException)
        //?}
        return try {
            //? if >=1.20.5 {
            GSON.deserializeFromTree(json)
            //?} else if >=1.20 {
            /*GSON.deserializeFromTree(VanillaComponent.Serializer.toJsonTree(text))
            *///?} else {
            /*GSON.deserialize(VanillaComponent.Serializer.toJson(text))
            *///?}
        } catch (_: JsonParseException) {
            null
        }
    }
}
