# The Man From The Fog (Fabric 1.21.11)

Fabric 1.21.11 rebuild of **The Man From The Fog** by **M Productions** (MIT). Models, textures and sounds are the
original mod's; the code is a fresh rewrite of its mechanics. Rebuild by **Azio**.

## What it does
- While you are on the surface in the Overworld a timer runs. When it ends, the Man appears 35-99 blocks away and stares at you.
- Get within 30 blocks of him and he vanishes. Look at him: 50% he vanishes, 50% he starts chasing you.
- Don't look: after 600 ticks he appears closer, after 900 ticks he starts chasing (you get the Darkness effect).
- The chasing Man ignores line of sight, climbs walls, breaks doors, glass and weak blocks, and vanishes after 400-1000 ticks.
- If he kills you, the jumpscare sound plays.

## Commands (permission level 3 / cheats on)
- `/man stalker` - spawn the standing Man ~40 blocks away
- `/man chase` - spawn a chasing Man that hunts you now
- `/man clear` - remove every Man near you

## Config
`config/man_from_the_fog.json` is created on first start (spawn rate, stages, chase length, block breaking, darkness, ...).

## Build
Needs Java 21. `gradle build`, the jar is in `build/libs/` (use the one without `-sources`).
Or push to GitHub: the included workflow builds it, then download the jar from the Actions run's Artifacts.

## Not included (compared to the original)
Cassette recorder and cassettes, enchantments, cultist villager, structures/dimension, the hanging Man,
post-processing shaders, jumpscare overlay image, animated GeckoLib model (this version uses a simple walk animation).
