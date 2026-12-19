package dev.deftu.textile.minecraft.platform.adventure

import dev.deftu.textile.Text
import dev.deftu.textile.TextDepthException
import dev.deftu.textile.TextLimits
import net.kyori.adventure.text.Component

//? if >=1.20.5 {
import net.minecraft.core.HolderLookup
import net.minecraft.core.RegistryAccess
import net.minecraft.core.registries.BuiltInRegistries
//?}

/**
 * Converts between Textile and Adventure. Needs Adventure 4.17 or newer with its Gson serializer,
 * which Textile does not ship.
 *
 * What this Minecraft version has no type for is kept on the Textile side, so it comes back
 * unchanged. Minecraft itself cannot show it.
 */
public object AdventureText {
    //? if >=1.20.5 {
    private val BUILT_IN = ComponentJson(RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY))
    //?} else {
    /*private val BUILT_IN = ComponentJson()
    *///?}

    /** @throws TextDepthException if [component] nests deeper than [TextLimits.MAX_DEPTH]. */
    @JvmStatic
    public fun wrap(component: Component): Text {
        return ComponentReader(BUILT_IN).read(component, 0)
    }

    /** @throws TextDepthException if [text] nests deeper than [TextLimits.MAX_DEPTH]. */
    @JvmStatic
    public fun convert(text: Text): Component {
        return ComponentWriter(BUILT_IN).write(text, 0)
    }

    //? if >=1.20.5 {

    /**
     * [registries] resolves what a world or data pack adds, such as enchantments on a shown item and
     * dialogs. Get it from the level or the server.
     */
    @JvmStatic
    public fun wrap(component: Component, registries: HolderLookup.Provider): Text {
        return ComponentReader(ComponentJson(registries)).read(component, 0)
    }

    /**
     * See [wrap] for [registries].
     *
     * @throws IllegalArgumentException if an event needs an entry that [registries] does not have.
     */
    @JvmStatic
    public fun convert(text: Text, registries: HolderLookup.Provider): Component {
        return ComponentWriter(ComponentJson(registries)).write(text, 0)
    }
    //?}
}
