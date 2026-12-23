# Everything PvP Tweaks does

By turt1s. Made for Minecraft 1.21.11 on Fabric.

This list compares PvP Tweaks with vanilla Minecraft and with the mods it builds on. It covers PvP Tweaks 1.2.1.

## What is different from the originals?

| Part | Original | With PvP Tweaks |
| --- | --- | --- |
| Weapon pull-out | Vanilla raises weapons slowly after you switch | Maces, spears, axes and tridents come up quickly |
| Totem pop | Vanilla covers the middle of the screen | The totem flies through the left side |
| Shield break | Vanilla has no burst effect | A red burst shows when a shield is disabled or breaks |
| Chat | Vanilla chat can snap back down when new messages arrive | Chat stays where you scrolled |
| Hitboxes | Combat Hitboxes uses one main color for all entities | Colors by type, or for a list you write yourself |
| MobHealthBar | With shaders on, a second health bar floats around and the hearts are see-through | Shows correctly with shaders on |
| MasEffects | Some waves stay on screen after their animation | The waves fade out when the animation ends |

## The details

A client mod that works with or without shaders. It needs Fabric API. Mod Menu and Cloth Config are needed to change most settings.

### New features

- **Weapon Pull-out:** maces, spears, axes and tridents come up quickly when you switch to them. Only the animation changes, not the real cooldown, and swings stay vanilla.
- **Totem Pop:** the totem flies through the left side of the screen instead of covering the middle. There are three smaller styles, plus the vanilla one.
- **Shield Break Effect:** a red burst when a shield is disabled or breaks, for you and other players. Pick Shockwave, Ring, Lightning Spiral or Off.
- **Chat Scroll Lock:** new messages don't pull you back down while you are scrolled up.

### Changes and fixes to other mods

| Mod | What we changed |
| --- | --- |
| [Combat Hitboxes](https://modrinth.com/mod/combat-hitboxes) by Sootysplash (our changed copy is built in, so remove the original) | Hitbox colors for players, mobs, projectiles, dropped items, or a list you write yourself. Ender pearls are purple by default. You can show only the entities on your list. |
| Combat Hitboxes | New option to hide hitboxes attached to you. Some servers do this, and it showed up as a flickering blue line. |
| [MobHealthBar](https://www.curseforge.com/minecraft/mc-mods/ydms-mobhealthbar-mod) by YourDailyModder (not included) | With shaders on, a second health bar no longer floats around, and the hearts are no longer see-through. |
| [MasEffects](https://modrinth.com/mod/mas-effects) by MasUN0 (not included) | Mace smash and wind charge waves fade out when their animation ends, instead of staying on screen. |

Some servers have rules about hitbox mods, so check them before you play there.

## Credits and license

- **Combat Hitboxes** by Sootysplash, Apache-2.0 license.
- **MasEffects** by MasUN0, MIT license. It also inspired the Shockwave effect.
- **MobHealthBar** by YourDailyModder, CC0-1.0 license.
