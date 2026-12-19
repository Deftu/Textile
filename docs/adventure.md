# Adventure

The [Textile mod](minecraft-mod.md) converts to and from [Adventure](https://docs.papermc.io/adventure/) components.

```kotlin
import dev.deftu.textile.minecraft.platform.adventure.asAdventure
import dev.deftu.textile.minecraft.platform.adventure.asTextile

val component = message.asAdventure()
val text = component.asTextile()
```

From Java, use `AdventureText.convert` and `AdventureText.wrap`.

## Adding Adventure

Textile does not include Adventure. Your mod, or another installed one, has to bring `adventure-api` and
`adventure-text-serializer-gson` in version 4.17 or newer. 5.x works too.

## Items and dialogs

Enchantments on an item and custom dialogs belong to the world the player is in. Pass its registries to convert them:

```kotlin
import dev.deftu.textile.minecraft.platform.adventure.asAdventure

val component = message.asAdventure(level.registryAccess())
```

`asTextile` accepts them too. This needs Minecraft 1.21 or newer.

## Features the game doesn't have

Adventure can hold things an older Minecraft version can't, such as copy to clipboard on 1.8.9. Textile keeps those and
returns them when you convert back to Adventure. The game itself won't show them.
