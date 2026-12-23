# PvP Tweaks

<img src="images/pvp-tweaks.png" width="160" align="right" alt="A glowing mace">

**Small changes that make fights easier to see.** Faster weapon pull-out, a totem pop that doesn't cover your screen, clear shield breaks and colored hitboxes, in one mod.

For Minecraft 1.21.11 (Fabric). Works with or without shaders. Free. Made by turt1s.

### [Download PvP Tweaks 1.2.1](https://github.com/turt1s/pvp-tweaks/raw/main/downloads/pvptweaks-1.2.1.jar)

## Why you might want it

| Problem | With PvP Tweaks |
|---|---|
| Maces and spears take ages to come up after you switch | They come up quickly. Only the animation changes, not the real cooldown |
| A totem pop covers the middle of your screen | The totem flies through the left side instead |
| It's hard to tell when a shield breaks | A red burst shows it, for you and for other players |
| All hitboxes look the same | Pick colors for players, mobs, projectiles or your own list. Ender pearls start out purple |
| Chat jumps back down while you're reading | Chat stays where you scrolled |

You can change or turn off each of these. It also fixes a stray health bar in MobHealthBar with shaders on, and makes MasEffects waves fade out in time.

## Before and after

Without PvP Tweaks on the left, with it on the right.

![A totem pop in a lush cave, in the middle on the left picture and at the side on the right](images/compare/totem-pop.jpg)

![A mace already raised on the right, the same moment after switching](images/compare/weapon-switch.jpg)

![Hitboxes, all white on the left and colored by type on the right](images/compare/hitbox-colors.jpg)

**[See more photos and the full list of features](FEATURES.md)**

## Needs
- [Fabric](https://fabricmc.net/use/installer/) for Minecraft 1.21.11
- [Fabric API](https://modrinth.com/mod/fabric-api)

## Supports
All of these are optional. Nothing breaks if you leave them out.

| Mod | What you get |
|---|---|
| [Mod Menu](https://modrinth.com/mod/modmenu) and [Cloth Config](https://modrinth.com/mod/cloth-config) | The settings page. You need both to open it |
| [MasEffects](https://modrinth.com/mod/mas-effects) by MasUN0 | Mace smash and wind charge waves fade out on time. MasEffects also needs Cloth Config, or the game crashes when it starts |
| [MobHealthBar](https://www.curseforge.com/minecraft/mc-mods/ydms-mobhealthbar-mod) by YourDailyModder | Health bars show correctly with shaders on |
| [Iris](https://modrinth.com/mod/iris) with any shader | Works with shaders on or off |
| [Photon Addons](https://github.com/turt1s/photon-addons) | The shield break burst can glow |

**Doesn't work with** the original Combat Hitboxes mod. Our changed copy is built in, and the game won't start with both.

## Install
1. Install [Fabric](https://fabricmc.net/use/installer/) for Minecraft 1.21.11.
2. Put **PvP Tweaks** and the 1.21.11 version of Fabric API in your `mods` folder.
3. To change the settings, also add Mod Menu and Cloth Config. The settings are in Mods > PvP Tweaks.

Can't find the `mods` folder? In the Minecraft Launcher, open Installations and click the folder icon next to your version. If there is no `mods` folder yet, make one.

## Good to know
- **Hitboxes** show when you press F3+B.
- **Server rules:** some servers don't allow hitbox mods, so check before you play there.

Want your trims, ores and particles to glow? Try [Photon Addons](https://github.com/turt1s/photon-addons), our shader. The two work together.

## Older versions
[Every version we made](HISTORY.md), with its date, what changed and why. The [early-mods](early-mods) folder has the five small mods that became this one.

## Credits
Hitboxes are based on [Combat Hitboxes](https://github.com/sootysplash/combat-hitboxes) by Sootysplash (Apache-2.0), with our changes.
Works with MasEffects by MasUN0 and MobHealthBar by YourDailyModder, which are not included.
Licensed under Apache 2.0, except `early-mods/mhb-shader-fix`, which is CC0-1.0.

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.
