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
