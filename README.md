# BAO PLUS — Minecraft 1.21.1 Fabric

Client-side Auto Totem foundation based on the BAO PLUS project brief.

## Controls
- **Right Shift** — toggle Auto Totem.
- **F8** — open BAO PLUS settings.

## Included
- Fabric client mod for Minecraft Java 1.21.1.
- Auto Totem replenishes an empty offhand whenever a Totem is available.
- Configurable Trigger HP, equip/switch/retry delays, ping mode, inventory priority and retry count.
- Inventory Move option, offhand re-check, emergency mode and recent-damage heuristic.
- HUD inventory panel and Totem counter.
- JSON configuration at `config/baoplus.json` and Balanced/Safe/Fast presets.

## Build
Requires JDK 21 and Gradle 8.10.2 or compatible. Run `gradle build`; output is in `build/libs/`. GitHub Actions builds the project on push and uploads the JAR as an artifact.

## Limitations
This is a client-side mod and the server remains authoritative. It uses normal inventory slot-click operations; it does not bypass anti-cheat or guarantee zero Ghost Totem, zero delay, or success during packet loss/server lag. Ping Mode only adjusts local cooldown. Damage Prediction is a simple recent-health-loss heuristic. Auto Shop is not included.

## Target versions
- Minecraft 1.21.1
- Yarn 1.21.1+build.3
- Fabric Loader 0.16.14
- Fabric API 0.116.7+1.21.1
- Java 21
