# Everything PvP Tweaks does

By turt1s. Made for Minecraft 1.21.11 on Fabric.

This list compares PvP Tweaks with vanilla Minecraft and with the mods it builds on. It covers PvP Tweaks 1.2.1.

## See the difference

The original is on the left and PvP Tweaks is on the right. These photos use our Photon Addons shader on both sides, but PvP Tweaks also works without a shader.

### What we added

**Weapons come up faster**

![An island at sunset, with a mace already raised on the right](images/compare/weapon-switch.jpg)

The same moment, less than half a second after switching to a mace. Only the animation is faster, not the cooldown.

**Totem pops stay out of the way**

![A totem pop in a lush cave, in the middle on the left picture and at the side on the right](images/compare/totem-pop.jpg)

The totem flies through the left side, so you can still see the fight.

**You can see a shield break**

![A player on a cherry blossom hill with a red burst around them on the right](images/compare/shield-break.jpg)

A red burst shows when a shield is disabled or breaks.

**Chat stays where you scrolled**

![Scrolled up chat that jumped to the newest message on the left and stayed in place on the right](images/compare/chat-scroll.jpg)

Someone sends the same message twice while you read older chat. Both sides also have the Compact Chat mod, which makes the chat jump on its own.

### What we changed in other mods

**Hitbox colors by type**

![Hitboxes on a zombie, a player, a pearl, an apple and a sheep, all white on the left and colored on the right](images/compare/hitbox-colors.jpg)

Combat Hitboxes uses one main color for every kind of entity. Here we turned on colors for hostile mobs, players, animals and items. Only the purple ender pearl is on from the start.

**Health bars work with shaders**

![Health bars over a zombie and a sheep, see-through on the left and solid red on the right](images/compare/health-bars.jpg)

With shaders on, the bars from MobHealthBar are see-through and other numbers show up on them.

**Smash waves end on time**

![A ring from a mace smash still on the ground on the left and gone on the right](images/compare/smash-wave.jpg)

The same moment after a mace smash with MasEffects. The ring stays on the ground without PvP Tweaks.

## What is different from the originals?

| Part | Original | With PvP Tweaks |
| --- | --- | --- |
| Weapon pull-out | Vanilla raises weapons slowly after you switch | Maces, spears, axes and tridents come up quickly |
| Totem pop | Vanilla covers the middle of the screen | The totem flies through the left side |
| Shield break | Vanilla has no burst effect | A red burst shows when a shield is disabled or breaks |
| Chat | Chat can jump back down when messages are removed or stacked, for example by Compact Chat | Chat stays where you scrolled |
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
