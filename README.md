# Praxis

A skills-and-gear progression mod for Minecraft, built with NeoForge.

You get better by doing: the player levels up skills through play, and (planned) armor and tools gain Knowledge through use and can be upgraded through seven Tiers.

> **Status:** early development. Only the Mining skill earns XP so far.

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

**Mining** (implemented)

- Breaking ores with a pickaxe grants XP. More valuable ores give more XP.
- Works with ores from other mods that use the `c:ores` tag.
- Anti-farming: no XP with Silk Touch, and none for blocks that drop themselves (such as Ancient Debris).

### Commands

- `/praxis skills list` shows every skill with its level and XP.

## Configuration

Skill curves are defined by datapack, one file per skill:

```
data/praxis/praxis/skill_definition/<skill>.json
```

```json
{
  "max_level": 10,
  "base": 100.0,
  "exponent": 1.5
}
```

The XP needed to reach a level is `base * level ^ exponent`.

These files are loaded when a world or server starts. `/reload` does not reload them, so rejoin the world after editing.

## Planned

- Level benefits for each skill (permanent attribute bonuses)
- XP and anti-farming for the remaining skills
- Skills screen
- Knowledge on armor and tools, with Tiers 1 to 7, an upgrade table and tier gems

## Building

```
./gradlew build       # compile and package
./gradlew runClient   # launch a development client
./gradlew runServer   # launch a development server
```

## License

To be defined.