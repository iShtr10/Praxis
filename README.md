# Praxis

A skills-and-gear progression mod for Minecraft, built with NeoForge.

You get better by doing: the player levels up skills through play, and each skill grants permanent benefits. Armor and tools gaining Knowledge through use, and seven Tiers of upgrades, are planned.

> **Status:** early development. All eight skills earn XP and grant level benefits. The skills screen and gear Knowledge are not implemented yet.

## Target version

- Minecraft 1.21.1
- NeoForge 21.1.264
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

- Harvesting a fully grown crop grants XP. This covers farmland crops (including crops from mods that extend the vanilla crop block), cocoa pods, nether wart, sweet berries and glow berries (picked by right-click or broken), and melon blocks. Pumpkins do not count, and neither do crops that are not fully grown.
- Anti-farming: a melon block only gives XP without Silk Touch.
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
- Every 100 m traveled grants XP, counting walking, sneaking & sprinting. Walking in water, swimming, horses, boats, minecarts & elytra do not count.
- Counted speed is capped, so fast vehicles do not out-earn sprinting.
- Distance traveled before the mod was installed is not counted.
### Level benefits

Every level of a skill grants a permanent benefit. Benefits are applied when the player joins, respawns and levels up, and they are not saved with the player, so they always match the current level.

| Skill | Benefit | At level 10 | Past level 10 |
|---|---|---|---|
| Mining | Mining speed with a pickaxe, on blocks a pickaxe can mine | +25% | +3% per level, capped at +75% |
| Woodcutting | Mining speed with an axe, on blocks an axe can mine | +20% | +2% per level, capped at +75% |
| Combat | Melee weapon damage and attack speed | +4 damage, +25% attack speed | +1% attack speed per level, capped at +30% |
| Archery | Arrow damage and armor penetration | +7 damage, 5% penetration | +0.5% penetration per level, capped at 15% |
| Protection | Armor points and a small knockback resistance | +5 armor points | +0.2 armor points per level, capped at +8 |
| Farming | Chance of one extra item when harvesting | 25% | +2% per level, capped at 50% |
| Exploration | Movement speed | +15% | +1% per level, capped at +40% |
| Fishing | Luck, as in Luck of the Sea but applied to the player | +4.5 Luck | +0.3 Luck per level, capped at +9 |

The exact value for each level is set in the skill's data file (see Configuration). The "past level 10" column only applies if a datapack raises `max_level` above the number of values listed.

**Combat**

- Damage and attack speed only apply while the player holds a weapon from the `praxis:melee_weapons` tag.
- Attack speed is a percentage of the weapon's own speed, not of the player's base speed.
- Damage does not grow past the last listed level.
  **Archery**

- The bonus only applies to arrows fired from a weapon in the `praxis:ranged_weapons` tag. The weapon that fired the arrow decides, so thrown tridents and arrows from mobs or dispensers do not count.
- Extra damage is added before armor, so armor and enchantments of the target reduce it. It scales with how far the bow was drawn: a fully drawn shot gets the full bonus.
- Armor penetration makes the target's armor absorb that percentage less damage.
- Applies to any living target: players, hostile and passive mobs.
  **Protection**

- Armor points are flat and tied to the player: they work even without wearing armor.
- Vanilla armor math still caps the benefit at 20 effective defense points, so the bonus helps lighter armor sets more than a full netherite set.
- Knockback resistance does not cover explosions, which use a separate vanilla attribute.
  **Farming**

- When the player breaks or picks a fully grown plant, there is a chance to receive one extra item of the harvest (never seeds). It is independent from Fortune: both stack.
- Covers farmland crops, cocoa pods, nether wart, sweet berries and glow berries (broken or picked by right-click) and melon blocks. A melon block does not give the extra with Silk Touch, because it then drops the block itself.
- It does not apply in creative mode, nor when plants are broken by water, pistons or dispensers.
### Weapon tags

Which weapons receive the Combat and Archery benefits is defined by item tags, so other mods and modpacks can extend them with a datapack.

| Tag | Used by | Default contents |
|---|---|---|
| `praxis:melee_weapons` | Combat | `#minecraft:swords`, `#minecraft:axes`, trident, mace |
| `praxis:ranged_weapons` | Archery | bow, crossbow (plus the `c:tools/bow` and `c:tools/crossbow` tags if present) |

Weapons from other mods that use the vanilla or common tags are picked up automatically. To add one that does not, create the same file in your datapack with `"replace": false`, so it adds to the defaults instead of replacing them:

```json
// data/praxis/tags/item/melee_weapons.json
{
  "replace": false,
  "values": [ "yourmod:your_sword" ]
}
```

### Commands

All commands start with `/praxis skills`. Listing is open to everyone; the rest require operator permissions (level 2).

| Command | Effect |
|---|---|
| `/praxis skills list` | Shows every skill with its level, XP and the XP needed for the next level |
| `/praxis skills <skill\|all> max [targets]` | Sets the skill to its max level |
| `/praxis skills <skill\|all> min [targets]` | Sets the skill to level 0, keeping accumulated fractions of XP |
| `/praxis skills <skill\|all> reset [targets]` | Clears the skill completely |
| `/praxis skills <skill\|all> set <level> [targets]` | Sets the skill to a level |
| `/praxis skills <skill\|all> addxp <amount> [targets]` | Adds XP (a negative amount removes it) |

`<skill>` is the skill name (for example `mining`) or `all`. `[targets]` is an optional player selector; without it, the command applies to the player running it.

## Configuration

Skills are defined by datapack, one file per skill:

```
data/praxis/praxis/skill_definition/<skill>.json
```

```json
{
  "max_level": 10,
  "base": 100.0,
  "exponent": 2.2,
  "buffs": [
    {
      "buff": "praxis:mining_speed",
      "values": [0.01, 0.02, 0.04, 0.06, 0.08, 0.10, 0.12, 0.15, 0.20, 0.25],
      "extra_per_level": 0.03,
      "cap": 0.75
    }
  ]
}
```

The XP needed to reach a level is `base * level ^ exponent`.

All skills ship with base 100 and exponent 2.2 (about 15,850 XP for the max level), except Protection, which uses exponent 1.9 (about 7,950 XP) because its XP is measured in health points.

Each entry in `buffs` is one level benefit:

- `buff`: the id of the benefit.
- `values`: the value at each level, starting at level 1. Percentages are fractions (`0.25` is 25%).
- `extra_per_level` (optional): added for every level past the end of `values`. Without it, the last value is kept.
- `cap` (optional): the maximum value the benefit can reach.
  These files are loaded when a world or server starts. `/reload` does not reload them, so rejoin the world after editing.

The amounts of XP given by each action are currently set in code and are not configurable.

## Planned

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