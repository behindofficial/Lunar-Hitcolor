# Lunar-Hitcolor

Orbit HitColor is a client-side mod for Minecraft Java Edition 1.8.9. It highlights the living entity under your crosshair with a customizable color overlay.

## Download and install

1. Open the [Releases page](https://github.com/behindofficial/Lunar-Hitcolor/releases) and download the latest `orbit-hitcolor-1.8.9-<version>.jar` file. Do not download the `-sources.jar` file; it contains source code, not the playable mod.
2. Put the downloaded JAR in the `mods` folder for a Minecraft 1.8.9 instance running **Legacy Fabric**.
3. Start Minecraft. The mod is disabled by default.
4. Press **Right Shift** to open the settings card, enable the mod, and adjust its options.

The mod creates `config/orbit-hitcolor.properties` in the Minecraft game directory and saves settings automatically. You can rebind the settings and feature keys in the panel; the feature key starts unbound.

## Features

HitColor helps make a PvP target easier to track. When the game ray-trace identifies a living entity under the crosshair and that entity is within Minecraft 1.8.9 interaction reach, the mod applies a colored tint while it is rendered. The tint stops when the target leaves the crosshair. It does not automate aiming, attacks, or target selection.

Features:
- Full hue, saturation, and brightness picker.
- Independent overlay opacity slider.
- Optional player-only filter.
- Optional **Armor overlay**: also tints the armor worn by the highlighted target (players, and mobs that wear armor). With **Players only** on, only players are highlighted, armor included.
- Enable switch and configurable menu/toggle keys.

## Requirements

- Minecraft Java Edition **1.8.9**
- **Legacy Fabric** loader for 1.8.9
- Java 8 to run Minecraft 1.8.9; a Java 21 JDK is supported for building

## Build locally

This folder is a self-contained Gradle project. From this folder run:

```powershell
.\gradlew.bat clean build
```

On macOS/Linux, run `./gradlew clean build`. The distributable mod jar is written to `build/libs/orbit-hitcolor-1.8.9-1.0.0.jar`; `*-sources.jar` contains source files only.

The build uses Legacy Fabric Yarn build 551 and compiles bytecode for Java 8. Java 21 is suitable for compiling this project; the Java 8 requirement applies to launching Minecraft 1.8.9 itself. GitHub Actions builds the project on pushes, pull requests, and manual workflow runs, and makes the jars available as a workflow artifact.

## Releases

To publish a release, push a version tag in the form `v1.0.0` (use the version being released). GitHub Actions builds the project and attaches the runnable mod JAR to the GitHub Release. Download the JAR from the Releases page above; workflow artifacts are temporary CI outputs and are not the recommended download.

## Notes

This is a standalone client-side mod and has no server component. It does not include a Fabric API dependency. Use visual-assistance mods only where they are permitted.

