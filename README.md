<div align="center">

<img src="assets/banner.png" alt="Simple Auto Sprint" width="100%">

<br>

<a href="https://modrinth.com/mod/simple-auto-sprint/versions?l=fabric"><img src="assets/badges/fabric.svg" alt="Fabric" height="42"></a>
<a href="https://modrinth.com/mod/simple-auto-sprint/versions?l=quilt"><img src="assets/badges/quilt.svg" alt="Quilt" height="42"></a>
<a href="https://modrinth.com/mod/simple-auto-sprint/versions?l=neoforge"><img src="assets/badges/neoforge.svg" alt="NeoForge" height="42"></a>
<a href="https://modrinth.com/mod/simple-auto-sprint/versions?l=forge"><img src="assets/badges/forge.svg" alt="Forge" height="42"></a>
<br>
<a href="https://modrinth.com/mod/simple-auto-sprint/versions?l=liteloader"><img src="assets/badges/liteloader.svg" alt="LiteLoader" height="42"></a>
<a href="https://modrinth.com/mod/simple-auto-sprint/versions?l=rift"><img src="assets/badges/rift.svg" alt="Rift" height="42"></a>
<a href="https://modrinth.com/mod/simple-auto-sprint/versions?l=modloader"><img src="assets/badges/modloader.svg" alt="ModLoader" height="42"></a>
<br>
<a href="https://modrinth.com/mod/simple-auto-sprint/versions"><img src="assets/badges/modrinth.svg" alt="Modrinth" height="42"></a>
<a href="https://github.com/creamblyy/SimpleAutoSprint"><img src="assets/badges/github.svg" alt="GitHub" height="42"></a>
<a href="https://discord.gg/mVmcVgmpV3"><img src="assets/badges/discord.svg" alt="Discord" height="42"></a>
<img src="assets/badges/zerodeps.svg" alt="0 Deps" height="42">
<img src="assets/badges/clientside.svg" alt="Client Only" height="42">

</div>

---

## Overview

**Simple Auto Sprint** is a lightweight client-side Minecraft mod by **creamblyy** that automatically maintains sprinting when moving forward and prevents sprint from resetting on attacks, ladders, shallow water, and wall collisions.

<img src="assets/demo.gif" alt="Simple Auto Sprint demo" width="100%">

- **100% Client-Side** - works in singleplayer and on any multiplayer server.
- **Zero dependencies** - no Fabric API and no Cloth Config needed, settings screen and draggable HUD editor are built right into the mod.
- **Live in-game settings & draggable HUD** - drag the sprint indicator anywhere on screen, customize text/background, or show it only while sprinting.

## Supported Versions

| Loader | Minecraft Versions | Project Folder |
| :--- | :--- | :--- |
| **Fabric / Quilt** | `26.1.x`, `26.2`, `26.3`, `26.4` *(Quilt up to `26.3`)* | [`project-26`](project-26) |
| **Fabric / Quilt** | `1.21.1` – `1.21.11` | [`project-1.21`](project-1.21) |
| **Fabric / Quilt** | `1.20` – `1.20.6` | [`project-1.20`](project-1.20) |
| **Fabric / Quilt** | `1.19` – `1.19.4` | [`project-1.19`](project-1.19) |
| **Fabric / Quilt** | `1.16.5` – `1.18.2` | [`project-1.16-1.18`](project-1.16-1.18) |
| **NeoForge** | `1.20.4`, `1.20.6`, `1.21.1` – `1.21.11`, `26.1.x` – `26.4` | [`project-neoforge`](project-neoforge) |
| **Forge** | `1.18.2`, `1.19.2`, `1.20.1` | [`project-forge`](project-forge) |
| **Forge** | `1.16.5` | [`project-forge-1.16.5`](project-forge-1.16.5) |
| **Forge (Standalone)** | `1.14.4`, `1.15.2` | [`project-forge-1.14-1.15`](project-forge-1.14-1.15) |
| **Forge (Standalone)** | `1.12.2` | [`project-forge-1.12.2`](project-forge-1.12.2) |
| **Forge (Standalone)** | `1.8.9` | [`project-forge-1.8.9`](project-forge-1.8.9) |

## Building from Source

Each project folder supports targeting any version defined in its `versions/*.properties` via `-Pmc=<version>`:

```bash
# Example: Fabric 26.4 (Java 25, Gradle 9.9+)
cd project-26
gradle clean build -Pmc=26.4

# Example: Fabric 1.21.11
cd project-1.21
gradle clean build -Pmc=1.21.11

# Example: NeoForge 26.4
cd project-neoforge
gradle clean build -Pmc=26.4
```

## License

Copyright © 2026 **creamblyy**.

This project is licensed under the **GNU Lesser General Public License v3.0 or later** (`LGPL-3.0-or-later`). See [LICENSE](LICENSE) for full details.
