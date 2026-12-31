# Bonded | Fabric 1.20.1

Keep using a favorite tool, weapon or piece of armor to earn XP and unlock bonuses. The tool bench lets you upgrade supported gear while keeping its bond.

## Installation

Install on client and server with Java 17+, Fabric Loader 0.16.14+, Fabric API 0.92.2, Architectury API 9.2.14, Forge Config API Port 8.0.3 and **Amber 1.3.0-beta.2+1.20.1**. Newer Amber versions can be incompatible. Use the Fabric builds for Minecraft 1.20.1.

## Backport details

This build stores progression in item NBT and adapts attributes, shield events, tooltips, tags and recipes for 1.20.1. Edit the TOML configuration directly. Armadillo interactions are unavailable. Projectile XP can go to a different bow of the same type if you carry several.

## Building

Use Gradle 8.14.3 with JDK 21. Download the primary Fabric JAR from each version below into deps/ and verify against deps.sha256.

- [Amber](https://api.modrinth.com/v2/version/l0wLFToj)
- [Architectury](https://api.modrinth.com/v2/version/WbL7MStR)
- [Forge Config API Port](https://api.modrinth.com/v2/version/HvR3IdRE)

Run **gradle clean build**. The remapped mod is in build/libs.

## Checks

Use an isolated checkout for each probe. After accepting the Minecraft EULA for your test server, use gradle -b server.gradle clean runServer to check recipes, item persistence, bonuses and upgrades. Use gradle -b check.gradle clean runClient for a headless class-loading check. Neither probe tests rendered gameplay. Always clean before building the release.

## Credits

Unofficial backport by JustHari01 of [Bonded by Kaf](https://github.com/iamkaf/bonded/tree/4a231c8b77c0fd44980e5d647b3054512a5b4f75), distributed under MIT. See LICENSE and NOTICE.
