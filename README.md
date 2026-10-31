# Praxis

A skills-and-gear progression mod for Minecraft, built with NeoForge.

You get better by doing: the player levels up skills through play, and (planned) armor and tools gain Knowledge through use and can be upgraded through seven Tiers.

> **Status:** early development. All eight skills earn XP. Level benefits, the skills screen and gear Knowledge are not implemented yet.

## Target version

- Minecraft 1.21.1
- NeoForge (see `gradle.properties` for the exact version)
- Java 21

## Features

### Skills

Eight skills are registered: Mining, Woodcutting, Farming, Combat, Fishing, Exploration, Protection and Archery.

- XP is stored per player, persists through death and is synced to the client.
- Levels are computed from total XP, so changing a curve never leaves saved worlds inconsistent.
- Each skill has a max level. When reached, XP stops accumulating.
- Nothing earns XP in creative or spectator mode.
- A colored action bar message shows the XP, the XP needed for the next level and the level each time XP is earned.

**Mining**

- Breaking ores with a pickaxe grants XP. More valuable ores give more XP.
- Works with ores from other mods that use the `c:ores` tag.
- Anti-farming: no XP with Silk Touch, and none for blocks that drop themselves (such as Ancient Debris).

**Woodcutting**

- Breaking logs with an axe grants XP. Nether stems (crimson and warped) give more.
- Stripping a log does not count.

**Farming**

- Harvesting a fully grown crop grants XP. Crops that have no growth stages do not count.
- Breeding animals grants XP.

**Combat**

- Killing a hostile mob grants XP equal to half of its max health. Killing with a bow or crossbow counts for Archery instead; everything else counts for Combat, including fists and thrown tridents.
- Anti-farming: from level 4, mobs that came from a spawner give no XP.
- Anti-farming: after many kills of the same mob type in a short time, that type gives only 1 XP for a few minutes. The state is saved with the player, and an on-screen countdown (bottom left, with the mob's spawn egg as icon) shows while it is active.

**Archery**

- Killing a hostile mob with an arrow fired by the player (bow or crossbow) grants the same XP as Combat.

**Fishing**

- Every catch grants XP. A catch that includes an enchanted book grants much more.

**Protection**

- Every point of health lost to damage from a hostile mob (including its arrows and explosions) grants 1 XP, after armor reduction. Better armor means slower progress.
- Fractions of XP are kept and added up, so no damage is lost to rounding.
- Uses its own, gentler curve (see Configuration).

**Exploration**

- Discovering a biome for the first time grants XP: 50% more in the Nether and double in the End. Biomes from other mods count too.
- Every 100 m traveled grants XP, counting walking, sneaking, sprinting, horse and boat. Walking in water, swimming, minecarts and elytra do not count.
- Counted speed is capped, so fast vehicles do not out-earn sprinting.
- Distance traveled before the mod was installed is not counted.

### Commands

- `/praxis skills list` shows every skill with its level, XP and the XP needed for the next level.

## Configuration

Skill curves are defined by datapack, one file per skill:

```
data/praxis/praxis/skill_definition/<skill>.json
```

```json
{
  "max_level": 10,
  "base": 100.0,
  "exponent": 2.2
}
```

The XP needed to reach a level is `base * level ^ exponent`.

All skills ship with base 100 and exponent 2.2 (about 15,850 XP for the max level), except Protection, which uses exponent 1.9 (about 7,950 XP) because its XP is measured in health points.

These files are loaded when a world or server starts. `/reload` does not reload them, so rejoin the world after editing.

The amounts of XP given by each action are currently set in code and are not configurable.

## Planned

- Level benefits for each skill (permanent attribute bonuses)
- Skills screen
- Knowledge on armor and tools, with Tiers 1 to 7, an upgrade table and tier gems
- Translations

## Building

```
./gradlew build       # compile and package
./gradlew runClient   # launch a development client
./gradlew runServer   # launch a development server
```

## License

To be defined.