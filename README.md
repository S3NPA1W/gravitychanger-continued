# GravityChanger Continued
`GravityChanger Continued` is a maintained fork of the original `GravityChanger` mod for Fabric `1.18.2`.

This fork keeps the original gravity-changing gameplay and API, while fixing several gameplay issues that affected real-world use in modpacks and survival play.

## Fork Status
This repository is a modified project based on the original work by `Gaider10`.

Main goals of this fork:
- preserve compatibility with existing worlds and configs
- keep the original `gravitychanger` mod id
- fix important gameplay bugs without redesigning the whole mod

## Included Fixes
This fork currently includes:
- fixed player camera orientation after death and respawn
- gravity can stay preserved after respawn instead of being forced back to `DOWN`
- improved liquid placement and liquid-use behavior while gravity is rotated
- updated project files for easier maintenance and GitHub publishing

## Features
- six gravity changer items for the six axis directions
- command support for reading, setting, rotating, and randomizing player gravity
- simple API for other mods through `me.andrew.gravitychanger.api.GravityChangerAPI`
- Cloth Config integration
- optional Mod Menu config screen

## Dependencies
Required:
- [Fabric API](https://github.com/FabricMC/fabric)
- [Cloth Config](https://github.com/shedaniel/cloth-config)

Optional:
- [Mod Menu](https://github.com/TerraformersMC/ModMenu)

## Configuration
The config file is located at:

```text
.minecraft/config/gravitychanger.json
```

Categories:
- `Client`: client-only behavior
- `Server`: server-side behavior

Notable default in this fork:
- `resetGravityOnRespawn = false`

That means gravity is preserved on respawn unless you explicitly enable resetting it.

## Commands
- `/gravity get <player>`: shows the player's current gravity
- `/gravity set <direction> <players>`: sets gravity for selected players
- `/gravity rotate <direction> <players>`: rotates gravity relative to look direction
- `/gravity randomise <players>`: randomizes gravity for selected players

## Building
Requirements:
- Java 17
- Gradle wrapper included in the project

Build command:

```bash
./gradlew build
```

On Windows:

```bat
gradlew.bat build
```

Built jar:

```text
build/libs/GravityChanger-Continued-v0.3.1-1-1.18.2.jar
```

## Compatibility Notes
- Minecraft: `1.18.2`
- Fabric Loader: modern Fabric Loader versions for `1.18.2`
- Mod ID remains `gravitychanger` for compatibility

## Credits
- Original mod: `Gaider10`
- Fork maintenance and fixes: this repository

## License
This project remains under the original `MIT` license unless changed explicitly in this repository.
