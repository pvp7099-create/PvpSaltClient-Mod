# PvpSaltClient

Fabric PvP client for Minecraft 1.21.11. Press **Right Shift** in game to open the click GUI.

Sidebar GUI with feature search, Configs (save / apply / share / import), Themes and Settings pages.

Modules: Keystrokes, CPS, Reach/Combo Display, Damage Indicator, Toggle Sprint/Sneak, Jump Reset, Auto Spear Swap, Auto Stun Slam,
FPS, Ping, Speed, Clock, Memory, Server Info, Coordinates, Item Counter, Pack Display, Armor Status, Potion Effects,
Block Indicator, Item Info, Autohide HUD, Zoom, Fullbright, Auto Perspective, Hitbox (custom color), Drop Prevention, Elytra Swap, Auto Text x3,
CPvP helpers (Crystal Swap, Auto Hit Crystal, Auto Totem, Quick Pearl), Music Player + Now Playing.

Music: put .mp3 / .wav files in `config/pvpsaltclient/music`, open the Music page and click a song.

## Install
1. Install Fabric Loader 0.18+ and put **Fabric API** in your `mods` folder.
2. Download `PvpSaltClient-1.0.0.jar` from Releases (or from the Actions tab) and put it in `mods`.

Config: `config/pvpsaltclient.json`

> Auto Spear Swap and Auto Stun Slam are combat automation. Many servers ban them - use at your own risk.

## New in this version
- **Auto Spear Swap** now has a *Lunge swap (hold key)* trigger like the Auto Lunge Swap mod: hold **V** to select the spear, jab and hand your item back every few ticks. Other triggers (range / wind charge in air / key only) are still there.
- **Texture Manager (B)**: categories (Crystal, Anchor, Obsidian, Totem, Pearl, Gapple, Sword, Axe, Mace, Spear), style grid, inspector. Put `.png` files in `config/pvpsaltclient/textures/<category>/` (for example `crystal/MyStyle.png`), open the manager and click *Set Active*.
- **Soundboard (U)**: search, favorites, double-click to play, pause/stop/next, loop, shuffle, volume. Songs go in `config/pvpsaltclient/music` (subfolders work).
- **Sky Title**: song title / lyrics shown big at the top of the screen. Put a `.lrc` file next to a song (same name) for timed lyrics.
- **Hitbox**: smoother anti-aliased lines, thickness setting.

## CpvpCrystal, Live and textures
- **CpvpCrystal** category (ClickCrystals-style, reacts only to your own clicks): Axe Swap, Gap Swap, Pearl Switch, Obsidian Switch, Crystal Switch, Crystal Anchor, Anchor Switch, Breach Swap, Elytra Switch, Totem Overlay, No View Bob, Module List, **Crystal Speed** (crystals placed/broken per second), plus Sword Swap, Click Crystal, Client Crystals, Auto Replenish, Auto Respawn, Auto GG, Auto Walk, Tool Switcher, Crystal Swap, Auto Hit Crystal, Auto Totem and Quick Pearl.
- **Live** category: Client Name, Nick Hider (your name on your own screen), Anti Vanish (flags invisible / spectator players), Fake FPS, Server Address (size, color, opacity, effects). FPS shows frame time in ms.
- In the GUI: click a text value to type it, right-click a number to type an exact value.
- **Texture Manager (B)** ships with starter styles for every category and has Hue / Saturation / Brightness tint sliders.

## Latest additions
- **Gold card GUI** (Right Shift): module cards in a 3-column grid; click a card to toggle, click the gear (or right-click) for its settings. Switch layout / theme in the Settings and Themes pages.
- **Auto Spear Swap**: press **V** to swap between your spear and your chosen item (it returns to your previous slot if that item is not on the hotbar). Other triggers are still in the settings.
- **Auto Stun Slam**: trigger "Shield click" (default) - right-click with a shield in either hand while you look at a player and it does axe hit then mace hit. Other triggers: shield select, key, auto.
- **Freelook** (hold Left Alt) and **Freecam** (G) - these use optional camera mixins (`pvpsaltclient.camera.mixins.json`); if the game version differs they simply do nothing.
- **Live**: Fake Chat (bind a key; local-only chat), Nick Hider (rewrites chat + system messages on your screen), Anti Vanish (now also checks /msg tab-complete), Server Address with text styles and a style gallery.
- **Soundboard (U)**: Downloads tab (direct .mp3/.wav links) and "Get lyrics" (synced lyrics from lrclib.net). YouTube downloading is not supported.
- Texture Manager: more categories (Pickaxe, Bow, Glowstone, Cobweb, Bottle).

## Fixes in update 6
- **Spear Swap** (renamed from "Auto Spear Swap" so it starts with fresh defaults): press **V** to swap between your spear and your item.
- GUI: the page list scrolls and the module cards adapt to the window size (1, 2 or 3 columns), so names are visible at any GUI scale.
- Sky Title keeps the song name on screen while a song has no lyrics file.

## Skin Changer (Live)
Turn on **Skin Changer** and open the skin picker. Put 64x64 skin `.png` files in `config/pvpsaltclient/skins/` (or paste a direct link to a skin PNG in the picker). Only you see the skin; other players still see your real one.
This feature uses Minecraft's skin classes, which changed between versions - if the build reports an error in `SkinStore.java`, send it and it will be adjusted (or delete `SkinStore`, `SkinChanger`, `SkinScreen`, `AbstractClientPlayerMixin` and their lines in `ModuleManager`/`TextureStore`/`PvpSaltClient`).
