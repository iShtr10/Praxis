# Praxis

A skills-and-gear progression mod for Minecraft, built with NeoForge.

You get better by doing: the player levels up skills through play, and each skill grants permanent benefits. Armor and tools also gain Knowledge through use and can be upgraded through seven Tiers.

## Target version

- Minecraft 26.3
- NeoForge 26.3.0.119 or newer
- Java 25

## Versions

Praxis has one branch per Minecraft version. Install the `.jar` from your favourite site or the releases page in GitHub. Put it in the `mods` folder. Praxis must be installed on both the client and the server, and it has no dependencies besides NeoForge.

Progress is kept between Praxis updates for the same Minecraft version and between 26.x versions. Worlds from Minecraft 1.21.1 cannot be carried over to 26.x with their Praxis progress.

### 26.4

Coming soon.

### 26.3

[![CurseForge](https://img.shields.io/badge/CurseForge-Download-F16436?logo=curseforge&logoColor=white&style=for-the-badge)](https://www.curseforge.com/minecraft/mc-mods/praxis-skills-gear/files/all?page=1&pageSize=20&showAlphaFiles=hide&version=26.3)
[![Modrinth](https://img.shields.io/badge/Modrinth-Download-1BD96A?logo=modrinth&logoColor=white&style=for-the-badge)](https://modrinth.com/mod/praxis-skills-gear/versions?g=26.3)
[![GitHub](https://img.shields.io/badge/GitHub-26.3%2Fmain-181717?logo=github&logoColor=white&style=for-the-badge)](https://github.com/iShtr10/Praxis/tree/26.3/main)

### 1.21.1

[![CurseForge](https://img.shields.io/badge/CurseForge-Download-F16436?logo=curseforge&logoColor=white&style=for-the-badge)](https://www.curseforge.com/minecraft/mc-mods/praxis-skills-gear/files/all?page=1&pageSize=20&showAlphaFiles=hide&version=1.21.1)
[![Modrinth](https://img.shields.io/badge/Modrinth-Download-1BD96A?logo=modrinth&logoColor=white&style=for-the-badge)](https://modrinth.com/mod/praxis-skills-gear/versions?g=1.21.1)
[![GitHub](https://img.shields.io/badge/GitHub-1.21.1%2Fmain-181717?logo=github&logoColor=white&style=for-the-badge)](https://github.com/iShtr10/Praxis/tree/1.21.1/main)

## Features

### Skills

Twelve skills are registered: Mining, Woodcutting, Farming, Combat, Fishing, Exploration, Protection, Archery, Vitality, Swimming, Alchemy and Enchanter.

- Knowledge is stored per player, persists through death and is synced to the client.
- Levels are computed from total Knowledge, so changing a curve never leaves saved worlds inconsistent.
- Each skill has a max level. When reached, Knowledge stops accumulating.
- Nothing earns Knowledge in creative or spectator mode.
- A colored action bar message shows the skill and its new level each time a skill levels up, followed by a gold `Max Level` when it reaches its last level. Earning Knowledge without leveling up shows nothing.

**Mining**

- Breaking ores with a pickaxe grants Knowledge. More valuable ores give more Knowledge.
- Works with ores from other mods that use the `c:ores` tag.
- Anti-farming: no Knowledge with Silk Touch, and none for blocks that drop themselves (such as Ancient Debris).

**Woodcutting**

- Breaking logs with an axe grants Knowledge. Nether stems (crimson and warped) give more.
- Stripping a log does not count.

**Farming**

- Harvesting a fully grown crop grants Knowledge. This covers farmland crops (including crops from mods that extend the vanilla crop block), cocoa pods, nether wart, sweet berries and glow berries (picked by right-click or broken), and melon blocks. Pumpkins do not count, and neither do crops that are not fully grown.
- Anti-farming: a melon block only gives Knowledge without Silk Touch.
- Breeding animals grants Knowledge.

**Combat**

- Killing a hostile mob grants Knowledge equal to half of its max health. Killing with a bow or crossbow counts for Archery instead; everything else counts for Combat, including fists and thrown tridents.
- Anti-farming: from level 4, mobs that came from a spawner give no Knowledge.
- Anti-farming: after many kills of the same mob type in a short time, that type gives only 1 Knowledge for a few minutes. The state is saved with the player, and an on-screen countdown (bottom left, with the mob's spawn egg as icon) shows while it is active.

**Archery**

- Killing a hostile mob with an arrow fired by the player (bow or crossbow) grants the same Knowledge as Combat.

**Fishing**

- Every catch grants Knowledge. A catch that includes an enchanted book grants much more.

**Protection**

- Every point of health lost to damage from a hostile mob (including its arrows and explosions) grants 1 Knowledge, after armor reduction. Better armor means slower progress.
- Fractions of Knowledge are kept and added up, so no damage is lost to rounding.
- Uses its own, gentler curve (see Configuration).

**Exploration**

- Discovering a biome for the first time grants Knowledge: 50% more in the Nether and double in the End. Biomes from other mods count too.
- Cave biomes (lush caves, dripstone caves and the deep dark) count like any other biome.
- Every 100 m traveled grants Knowledge, counting walking, sneaking & sprinting. Walking in water, swimming, horses, boats, minecarts & elytra do not count (water and boats count for Swimming).
- Counted speed is capped, so fast vehicles do not out-earn sprinting.
- Distance traveled before the mod was installed is not counted.

**Vitality**

- Health regenerated by saturation grants 2 Knowledge per point of health. Both the fast regeneration (full hunger bar with saturation) and the slow one (hunger bar at 18 or more) count.
- Regeneration from golden apples, enchanted golden apples and modded food that gives Regeneration also counts while the effect lasts. A regeneration potion active at the same time also counts for that period.
- Does not count: Regeneration potions on their own, the beacon, instant health potions, magic from other mods and the passive regeneration of Peaceful difficulty.
- Only health actually recovered counts, so there is no Knowledge at full health.
- A mixin on `FoodData` is used to tell saturation healing apart from other sources.

**Swimming**

- Every 50 m traveled in water grants 2 Knowledge.
- Counts swimming, walking in water, walking under water and traveling by boat, including boats on ice.
- The unfinished part of the 50 m is kept, also through death.
- The counted distance is capped at 80 m per second, only as a guard against sudden jumps.

**Alchemy**

- Drinking a potion grants Knowledge. Each effect of the potion is worth a base value by its level, multiplied by a bonus for its duration, and all effects are added up.

| Effect level   | I  | II | III | IV | V  | VI | VII or higher |
|----------------|----|----|-----|----|----|----|---------------|
| Base Knowledge | 10 | 12 | 15  | 20 | 30 | 45 | 70            |

| Duration, up to            | Multiplier |
|----------------------------|------------|
| 1:00 (and instant effects) | ×1         |
| 2:00                       | ×1.25      |
| 3:00                       | ×1.5       |
| 5:00                       | ×1.75      |
| 8:00                       | ×2         |
| 15:00                      | ×2.5       |
| 30:00                      | ×3         |
| 45:00                      | ×3.5       |
| 1:00:00                    | ×4         |
| Longer or infinite         | ×5         |

- For example, a Swiftness potion (3:00) gives 15, its extended version (8:00) 20 and Swiftness II (1:30) 15.
- Ominous bottles count too: Bad Omen lasts 1:40:00, so they give from 50 (level I) to 150 (level V).
- Potions without effects (water, awkward, mundane and thick), splash and lingering potions, milk and honey give nothing.

**Enchanter**

- Enchanting an item or a book in the enchanting table grants 2.5 Knowledge per level required by the chosen slot: a level 30 enchantment gives 75.
- The required level is the number shown on the slot, not the levels consumed.
- The anvil, commands and books bought from villagers do not count.

### Level benefits

Every level of a skill grants a permanent benefit. Benefits are applied when the player joins, respawns and levels up, and they are not saved with the player, so they always match the current level.

| Skill       | Benefit                                                                 | At level 10                               | Past level 10                                                                                |
|-------------|-------------------------------------------------------------------------|-------------------------------------------|----------------------------------------------------------------------------------------------|
| Mining      | Mining speed with a pickaxe, on blocks a pickaxe can mine               | +45%                                      | +2.5% per level, capped at +75%                                                              |
| Woodcutting | Mining speed with an axe, on blocks an axe can mine                     | +20%                                      | +2% per level, capped at +75%                                                                |
| Combat      | Melee weapon damage and attack speed                                    | +4 damage, +25% attack speed              | +1% attack speed per level, capped at +30%                                                   |
| Archery     | Arrow damage and armor penetration                                      | +7 damage, 5% penetration                 | +0.5% penetration per level, capped at 15%                                                   |
| Protection  | Armor points and knockback resistance                                   | +5 armor points, 50% knockback resistance | +0.2 armor points per level, capped at +8; +1% knockback resistance, capped at 70%           |
| Farming     | Chance of one extra item when harvesting                                | 45%                                       | +2% per level, capped at 75%                                                                 |
| Exploration | Movement speed                                                          | +30%                                      | +1% per level, capped at +45%                                                                |
| Fishing     | Luck, as in Luck of the Sea but applied to the player                   | +4.5 Luck                                 | +0.3 Luck per level, capped at +9                                                            |
| Vitality    | Extra max health and extra health from saturation and food regeneration | +5 hearts, +35%                           | regeneration +1% per level, capped at +50%; +1 heart on each odd level, capped at +10 hearts |
| Swimming    | Swim speed                                                              | +35%                                      | +2% per level, capped at +80%                                                                |
| Alchemy     | Brewing speed of nearby brewing stands                                  | +25%                                      | +2% per level, capped at +60%                                                                |
| Enchanter   | Enchanting power and extra enchantments                                 | +30% power, +2 enchantments               | +2% power per level, capped at +75%                                                          |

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

**Vitality**

- Extra hearts: +1 heart (2 health points) on every odd level, up to 10 extra hearts at level 19. The default max level of 10 reaches 5 extra hearts; the cap protects the balance if a modpack raises `max_level`.
- Regeneration bonus: a percentage on top of each heal that comes from saturation or from food that gives Regeneration. Potions, the beacon and other sources are not affected.
- The extra health from the bonus does not grant extra Knowledge.
- If the level goes down (for example with a command), the hearts are recalculated and current health is trimmed to the new maximum.
- The regeneration bonus does not apply in creative or spectator mode.

**Swimming**

- Raises the NeoForge `swim_speed` attribute. It works alongside Depth Strider and Dolphin's Grace.

**Alchemy**

- Applies to brewing stands within 7 blocks of the player. With several players nearby, only the highest bonus is used; they do not add up. Spectators are ignored.
- At +25% a brew takes 16 seconds instead of 20. Fuel use does not change.
- A brewing stand that is receiving the bonus gives off red particles while it brews.

**Enchanter**

- Enchanting power multiplies the level of the chosen slot before the enchantments are rolled. The cost shown by the table and the Knowledge earned do not change.
- With the bonus, an enchantment whose power range has been exceeded stays available at its highest level instead of disappearing.
- Extra enchantments: one at level 6 and a second one at level 10. They are compatible with the ones already rolled and follow the power of the roll. An item with no compatible enchantment left gets none.
- Books can receive any enchantment as an extra, except curses and treasure enchantments. Other items receive only enchantments the table can give them.
- Only the enchanting table is affected.

### Player Knowledge

Besides the Knowledge each skill earns, the player has its own Knowledge, a balance that is spent on skills from the skills screen and on gear from any screen that shows the inventory (see Transferring Knowledge to gear).

- Every time a skill earns Knowledge, 20% of that amount can also be added to the player's Knowledge. The skill still gets the full amount.
- Below the max level this has a 10% chance each time. At the max level it always happens: the skill earns nothing more, but the player receives 20%. If a single award crosses the max level, the part that no longer fits always counts.
- Fractions are kept and added up. The balance is shown as a whole number and has a maximum of 9,999,999.
- It is stored per player, persists through death and is synced to the client.
- Commands that set a skill directly (`set`, `max`, `addKnowledge`) do not grant player Knowledge, and nothing grants it in creative or spectator mode.
- It is shown in an extension below the bottom-left corner of the survival inventory and of the skills screen (`textures/gui/knowledge.background.png`). Other screens do not show it. Hovering the extension explains what the player's Knowledge is for. A client mixin on `InventoryScreen` draws it behind the inventory panel.

### Skills screen

Press `H` (configurable in Controls, under Praxis) to open the skills screen. It does not pause the game and also opens in creative and spectator mode. Pressing `H` again, `Esc` or the Close button closes it.

- Each skill is a vertical banner hung on a spruce plank wall, in a window styled after the advancements screen. Scroll horizontally with the mouse wheel, by holding the left button and dragging, or with the arrow keys. The wall moves with the banners.
- Each banner is drawn in three layers: the cloth, tinted with the color of the skill, the wood that holds it, and the trim, tinted with a secondary color of the skill. The trim is gold, silver or bronze, whichever contrasts best with the cloth.
- Discovered skills (those with any Knowledge) come first, in the order they are registered. The rest follow as black banners with a question mark, and hovering one shows `???`.
- A discovered banner shows the skill's logo, its name, the Knowledge it has and the Knowledge needed for the next level (or a gold `MAX` at the max level), the benefits it gives at its current level (the value in gold and bold) and its level.
- Hovering the info icon in the top right corner of a banner explains how to gain Knowledge with that skill.
- The player's Knowledge, the balance that the `+10` and `+100` buttons spend, is shown in an extension below the bottom-left corner of the window.
- The `+10` and `+100` buttons spend that much of the player's Knowledge on the skill. A button is disabled when the player has less Knowledge than its value or the skill is at max level. If the skill needs less than the button gives, only what is missing is spent. Locked skills cannot receive Knowledge this way.
- The server validates every transfer, and transferring does not grant player Knowledge back.

Textures live in `assets/praxis/textures/gui/`: `window.png`, `spruce_planks.png`, `info.button.png`, `knowledge.background.png`, `logo/<skill>.logo.png` (32x32), `banner/locked_skill.banner.png` (its question mark is drawn as text, with the size of a logo) and three banner layers of 60x97 that are drawn on top of each other: `banner/banner.fondo.png` (the cloth), `banner/banner.madera.png` (the wood) and `banner/banner.decoradores.png` (the trim). The colors of each skill are set in code, in `PraxisSkills`. The names of the benefits and the texts of the tooltips are the `buff.praxis.<buff>`, `skill.praxis.<skill>.info.N` and `gui.praxis.knowledge.info.N` entries of the language files.

### Weapon tags

Which weapons receive the Combat and Archery benefits is defined by item tags, so other mods and modpacks can extend them with a datapack.

| Tag                     | Used by | Default contents                                                              |
|-------------------------|---------|-------------------------------------------------------------------------------|
| `praxis:melee_weapons`  | Combat  | `#minecraft:swords`, `#minecraft:axes`, trident, mace                         |
| `praxis:ranged_weapons` | Archery | bow, crossbow (plus the `c:tools/bow` and `c:tools/crossbow` tags if present) |

Weapons from other mods that use the vanilla or common tags are picked up automatically. To add one that does not, create the same file in your datapack with `"replace": false`, so it adds to the defaults instead of replacing them:

```json
// data/praxis/tags/item/melee_weapons.json
{
  "replace": false,
  "values": [ "yourmod:your_sword" ]
}
```

---

### Tiers

Armor and tools can have a Tier, from I to VII. A piece without a Tier (Tier 0) is a normal Minecraft item and shows nothing extra.

| Tier | Color  |
|------|--------|
| I    | Gray   |
| II   | Green  |
| III  | Blue   |
| IV   | Violet |
| V    | Gold   |
| VI   | Red    |
| VII  | Aqua   |

- Which items can have a Tier is defined by the `praxis:tierable` item tag: swords, axes, pickaxes, shovels, hoes, armor, bow, crossbow, trident, mace, shield, fishing rod, elytra and turtle helmet. Items from other mods that use the vanilla or common tags are picked up automatically. Add more with a datapack file (`"replace": false`), as with the weapon tags.
- A piece with a Tier shows it right below its name in the tooltip, followed by its Knowledge line (`Knowledge (current / needed)`, with a green check when it is ready to go up) and the benefits the Tier gives it, in the Tier's color. Tier VII shows a gold `Max` instead of the Knowledge. With advanced tooltips (`F3+H`) the benefit scale of the Tier is shown too. When the piece is in your own inventory and can still receive Knowledge, up to three gray hint lines follow the benefits and list the transfer shortcuts you can use (see Transferring Knowledge to gear).
- A frame of the Tier's color is drawn around the item in inventories, chests and the hotbar (`textures/gui/tier.frame.png`).
- The Tier and the Knowledge are stored on the item itself, so they stay with it wherever it goes.

### Gear Knowledge

Pieces with Tier I to VI earn Knowledge by being used, the same way skills do. When an action also earns Knowledge for a skill (mining ores, felling logs, kills, fishing, damage taken), the piece earns the same amount and follows the same anti-farming rules (no Knowledge in creative, spawner mobs from level 4, the kill limit, and so on). The shovel, hoe, shield and elytra have their own fixed values, listed below. Swimming, Alchemy and Enchanter give no gear Knowledge. Tier 0 pieces earn nothing until they get a Tier. Pieces can also receive the player's Knowledge directly (see Transferring Knowledge to gear).

| Piece                | Earns Knowledge when                                                                                                                                     |
|----------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------|
| Pickaxe              | Breaking ores (same amount as Mining). With Silk Touch, instead: 0.5 per block that needs a pickaxe                                                      |
| Axe                  | Breaking logs (same amount as Woodcutting) and killing hostile mobs (same amount as Combat)                                                              |
| Shovel               | Breaking blocks that need a shovel: 0.5 per block (1 every 2 blocks)                                                                                     |
| Hoe                  | Tilling a block into farmland: 2                                                                                                                         |
| Sword, mace, trident | Killing a hostile mob (same amount as Combat). A thrown trident adds it to the trident itself, so it comes back with the Knowledge when picked up        |
| Bow, crossbow        | Killing a hostile mob with an arrow it fired (same amount as Archery). The weapon must still be in a hand                                                |
| Fishing rod          | Every catch (same amount as Fishing)                                                                                                                     |
| Armor, turtle helmet | Taking damage from a hostile mob, 1 per health point lost after armor reduction. Every worn piece that can still gain Knowledge receives the full amount |
| Shield               | Blocking an attack from a hostile mob: 1 per point of damage blocked                                                                                     |
| Elytra               | Gliding: 1 every 10 seconds                                                                                                                              |

- Mining tools and melee weapons always use the main hand. The hoe is the one used to till. Fishing rods, bows and crossbows are looked for in the main hand first and then in the off hand. The shield is the one used to block.
- Knowledge is kept in thousandths internally, so fractions are never lost, but it is always shown as a whole number.
- A piece stops earning Knowledge when it reaches the amount needed for its Tier. At that moment the green check appears.
- Knowledge needed to go up from each Tier:

| Tier             | I   | II    | III   | IV    | V     | VI    |
|------------------|-----|-------|-------|-------|-------|-------|
| To the next Tier | 756 | 1,392 | 2,082 | 2,915 | 3,780 | 4,775 |

Going from Tier I to VII adds up to 15,700 Knowledge, close to the Knowledge of a skill at max level.

### Transferring Knowledge to gear

The player's Knowledge can be moved into a piece with Tier I to VI, at a rate of 1 to 1. Hover the piece and press `K` (configurable in Controls, under Praxis):

| Keys          | Transfers                                                                              |
|---------------|----------------------------------------------------------------------------------------|
| `K`           | 100 Knowledge                                                                          |
| `Ctrl` + `K`  | 10 Knowledge                                                                           |
| `Shift` + `K` | Max: the Knowledge the piece still needs, or everything the player has if that is less |

- It works in any screen that shows the inventory, such as the inventory itself, chests, barrels, crafting tables and enchanting tables. It only acts on pieces in the player's own inventory, never on the contents of a chest. Worn armor and the off hand can only be reached from the inventory screen.
- The piece must have Tier I to VI and must not have reached the Knowledge its Tier needs.
- `K` and `Ctrl` + `K` need the player to have at least that much Knowledge; otherwise nothing is transferred. `Shift` + `K` transfers whatever the player has, down to 1.
- If the piece needs less than the amount, only what is missing is spent. The player is charged whole Knowledge, and when the piece reaches the amount its Tier needs, its saved fraction is discarded.
- Nothing is transferred in creative or spectator mode.
- An experience orb sound plays when Knowledge is transferred, and an error sound plays when the player does not have enough. Nothing plays for pieces that cannot receive Knowledge.
- The tooltip of the hovered piece shows one hint line for each shortcut that is available right now, and the `Shift` + `K` line shows the exact amount that will be transferred.
- The server validates every transfer.

### Tier benefits

Every Tier gives permanent benefits to the piece. Each benefit has a maximum, reached at Tier VII. The value at lower Tiers is that maximum multiplied by the scale of the Tier:

| Tier  | I   | II  | III | IV  | V   | VI  | VII  |
|-------|-----|-----|-----|-----|-----|-----|------|
| Scale | 10% | 20% | 30% | 40% | 60% | 80% | 100% |

For example, a sword at Tier IV (40%) gives +20% durability, +1.2 damage, +11.2% attack speed and +0.8 blocks of reach.

| Piece                   | Benefits at Tier VII                                                  |
|-------------------------|-----------------------------------------------------------------------|
| Pickaxe                 | Durability +50%, mining efficiency +55%                               |
| Axe                     | Durability +50%, mining efficiency +55%, attack speed +35%, damage +3 |
| Shovel                  | Durability +50%, mining efficiency +55%                               |
| Hoe                     | Durability +50%                                                       |
| Sword                   | Durability +50%, attack speed +28%, reach +2 blocks, damage +3        |
| Mace                    | Attack speed +30%, damage +3                                          |
| Trident                 | Durability +50%, damage +3, riptide boost +75%                        |
| Bow                     | Durability +50%, arrow speed +35%, draw time -75%                     |
| Crossbow                | Durability +50%, reload time -55%                                     |
| Fishing rod             | Durability +50%, time waiting for a bite -40%                         |
| Armor and turtle helmet | Durability +70%, +3 armor points per piece                            |
| Shield                  | Durability +50%, shield cooldown -70%                                 |
| Elytra                  | Durability +100%                                                      |

How each benefit works:

- **Durability:** a percentage of the item's base durability. It is calculated on the fly, so it follows the Tier of the piece at any time.
- **Mining efficiency:** multiplies the mining speed on the blocks the tool is effective on. It stacks by multiplication with the Mining and Woodcutting benefits and with the Efficiency enchantment.
- **Damage:** flat points, added to the Combat benefit. A thrown trident gets the damage too.
- **Attack speed:** a percentage of the weapon's own speed. It stacks by multiplication with the Combat benefit.
- **Reach:** extra blocks of interaction range with entities while the sword is in the main hand.
- **Riptide boost:** a percentage of extra launch speed. It only applies with Riptide.
- **Arrow speed:** a percentage of extra speed for arrows fired from the bow. Arrow damage depends on speed, so it also raises damage a little. The Archery benefit is still calculated from how far the bow was drawn, not from this boost.
- **Draw time and reload time:** the bow reaches full draw sooner and the crossbow loads sooner, with the animation following. Reload time stacks with Quick Charge.
- **Time waiting for a bite:** shortens the wait before a fish shows up, on top of Lure. The rod can be in either hand.
- **Armor points:** flat points added to each worn piece. Vanilla caps the armor attribute at 30.
- **Shield cooldown:** shortens the cooldown a shield gets when an axe disables it. The vanilla cooldown is 5 seconds.

The vanilla attribute lines of the tooltip show the combined value (for example `+11 Armor` on a Tier VII netherite chestplate, or `11 Attack Damage` on a Tier VII netherite sword), and the benefit lines show only what the Tier adds (`+3 Armor`, `+3 Damage`). The reach line of vanilla is hidden, because the benefit line already shows it.

Pieces are matched to a category by their tool abilities and by the common tags `c:tools/mace`, `c:tools/trident`, `c:tools/bow`, `c:tools/crossbow`, `c:tools/fishing_rod` and `c:tools/shield`, so items from other mods that use them are picked up automatically. Armor from other mods is recognized when it can be worn in an armor slot and gives armor points.

### Upgrading a Tier

Pieces are upgraded in the anvil, with the piece in the left slot.

**Tier gems** (`praxis:tier_gem_1` to `praxis:tier_gem_7`, stack of 16)

- A Tier N gem takes a Tier N-1 piece to Tier N. A piece without a Tier is taken to Tier I by a Tier I gem.
- From Tier I on, the piece must have all the Knowledge its Tier needs. The anvil shows no result until it does.
- The piece keeps its enchantments, durability and name, goes to the new Tier and starts again with 0 Knowledge. One gem is consumed.
- The cost is set per Tier (`upgrade_cost`): 2, 3, 5, 6, 8, 9 and 11 levels for Tiers I to VII.

**Tier scrolls** (`praxis:tier_scroll_1` to `praxis:tier_scroll_7`, one per stack)

- A scroll upgrades any piece of a lower Tier, including a piece without one, whatever its Knowledge. It can skip Tiers. A scroll of the same or a lower Tier than the piece is refused.
- The piece goes to the scroll's Tier with 0 Knowledge. One scroll is consumed.
- The cost is the sum of the costs of every Tier climbed, minus 15% (rounded), never more than 39 levels, so going from Tier 0 to VII is always possible. For example, Tier I to IV costs 3 + 5 + 6 = 14, so 12 levels.

Renaming in the same step adds 1 level, as in vanilla.

**Combining two pieces.** Two pieces of the same type can be combined in the anvil as usual (durability and enchantments follow vanilla). If at least one has a Tier, the result keeps the higher Tier and 70% of the highest Knowledge of the two. A Tier VII result keeps no Knowledge. When neither piece is damaged and both have the same enchantments, vanilla gives no result, so Praxis offers one for 2 levels as long as something changes.

### Gems and scrolls in the world

Gems and scrolls are found in the loot of structure chests, and they get rarer and live in harder structures at higher Tiers. The chance is per chest.

- **Gems stack up:** a chest of Tier N can give gems of Tier I up to Tier N.
- **Scrolls do not stack up:** a chest only gives the scroll of its own Tier. Scrolls are much rarer than gems.

| Tier | Gem   | Scroll | Chests                                                                                                     |
|------|-------|--------|------------------------------------------------------------------------------------------------------------|
| I    | 7%    | 4%     | Dungeons, mineshafts, villages, ruined portals, small shipwrecks and ocean ruins, trial chamber rooms      |
| II   | 5%    | 3%     | Desert and jungle temples, pillager outposts, igloos, shipwreck treasure, big ocean ruins, buried treasure |
| III  | 3%    | 2%     | Strongholds, Nether fortresses, bastions, trial chamber vaults                                             |
| IV   | 1%    | 1.5%   | Woodland mansions, bastion treasure rooms                                                                  |
| V    | 0.75% | 0.75%  | End cities, ominous vaults                                                                                 |
| VI   | 0.50% | 0.25%  | Ancient cities                                                                                             |
| VII  | 0.30% | 0.1%   | Ancient city ice boxes                                                                                     |

- Every chest from another mod (any loot table with a `chests/` path) can give Tier I gems and scrolls.
- The bonus chest and the jungle temple dispenser give nothing.
- Gems can also be crafted (see below). Scrolls are not craftable.

### Crafting gems

Each gem is crafted in the crafting table with the same shape: the gem of the previous Tier in the center, a ring of two materials around it. The Tier I gem has no previous gem, and takes an ender pearl in the center.

```
C T C
S X S      C = corners, T = top and bottom, S = sides, X = center
C T C
```

| Gem      | C (corners)      | T (top and bottom) | S (sides)        | X (center)   |
|----------|------------------|--------------------|------------------|--------------|
| Tier I   | Iron ingot       | Amethyst shard     | Amethyst shard   | Ender pearl  |
| Tier II  | Emerald          | Amethyst shard     | Amethyst shard   | Tier I gem   |
| Tier III | Prismarine shard | Nautilus shell     | Lapis lazuli     | Tier II gem  |
| Tier IV  | Redstone block   | Blaze rod          | Blaze rod        | Tier III gem |
| Tier V   | Echo shard       | Ghast tear         | Phantom membrane | Tier IV gem  |
| Tier VI  | Diamond          | Gold block         | Ender eye        | Tier V gem   |
| Tier VII | Netherite scrap  | Breeze rod         | Shulker shell    | Tier VI gem  |

Each recipe is unlocked in the recipe book the first time you hold any of the items it needs. Crafting a Tier VII gem from scratch takes one of each recipe: 4 iron ingots, 4 emeralds, 8 amethyst shards, 1 ender pearl, 2 nautilus shells, 2 lapis lazuli, 4 prismarine shards, 4 redstone blocks, 4 blaze rods, 4 echo shards, 2 ghast tears, 2 phantom membranes, 2 ender eyes, 2 gold blocks, 4 diamonds, 4 netherite scrap, 2 breeze rods and 2 shulker shells. Recipes are datapack files in `data/praxis/recipe/`.

### Initial Tier

A piece that is crafted or found can come with a Tier already. The chance is rolled for each piece, from Tier VII down to Tier I, and the first Tier that comes up is used.

| Tier   | I  | II | III  | IV    | V     | VI    | VII   |
|--------|----|----|------|-------|-------|-------|-------|
| Chance | 2% | 1% | 0.6% | 0.45% | 0.30% | 0.20% | 0.10% |

About 13 of every 100 pieces get a Tier. It applies to:

- Crafting, when the piece is taken from the result slot: crafting table, inventory grid and Crafter block. The result preview shows no Tier, so it cannot be rerolled by moving ingredients.
- Pieces in the normal loot of structure chests: no extra items are added to the chests.
- Pieces caught by fishing.
- Pieces dropped by mobs, including the equipment they were wearing when they died. The drops of players are never rolled.
- Pieces that piglins give in bartering.
- Pieces sold by villagers and by the wandering trader. The Tier is rolled when the trade is created and stays with it.

Pieces that already have a Tier are never rolled again, and upgrading in the smithing table keeps the Tier.

### Controls

Both keys are configurable in Controls, under Praxis.

| Key | Action                                                                                                                         |
|-----|--------------------------------------------------------------------------------------------------------------------------------|
| `H` | Opens the skills screen                                                                                                        |
| `K` | Transfers Knowledge to the piece under the cursor, in any screen that shows the inventory (see Transferring Knowledge to gear) |

### Commands

All commands start with `/praxis`. Listing is open to everyone; the rest require operator permissions (level 2).

| Command                                                       | Effect                                                                                  |
|---------------------------------------------------------------|-----------------------------------------------------------------------------------------|
| `/praxis skills list`                                         | Shows every skill with its level, Knowledge and the Knowledge needed for the next level |
| `/praxis skills <skill\|all> max [targets]`                   | Sets the skill to its max level                                                         |
| `/praxis skills <skill\|all> min [targets]`                   | Sets the skill to level 0, keeping accumulated fractions of knowledge                   |
| `/praxis skills <skill\|all> reset [targets]`                 | Clears the skill completely                                                             |
| `/praxis skills <skill\|all> set <level> [targets]`           | Sets the skill to a level                                                               |
| `/praxis skills <skill\|all> addKnowledge <amount> [targets]` | Adds Knowledge (a negative amount removes it)                                           |
| `/praxis knowledge set <value> [targets]`                     | Sets the player's Knowledge. Decimals are allowed (for example `0.5`)                   |
| `/praxis knowledge add <value> [targets]`                     | Adds Knowledge to the player (a negative value removes it)                              |
| `/praxis knowledge reset [targets]`                           | Sets the player's Knowledge to 0                                                        |
| `/praxis tier set <0-7>`                                      | Sets the Tier of the item in your main hand (0 removes it and its Knowledge)            |
| `/praxis tier knowledge set <amount>`                         | Sets the Knowledge of the item in your main hand, up to what its Tier needs             |
| `/praxis tier knowledge add <amount>`                         | Adds Knowledge to the item in your main hand, up to what its Tier needs                 |

`<skill>` is the skill name (for example `mining`) or `all`. `[targets]` is an optional player selector; without it, the command applies to the player running it.

The `/praxis tier` commands only affect the player running them and the item in their main hand, and only work on items in the `praxis:tierable` tag. Knowledge commands need a piece with Tier I to VI.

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
      "values": [0.02, 0.04, 0.07, 0.11, 0.14, 0.18, 0.22, 0.27, 0.36, 0.45],
      "extra_per_level": 0.025,
      "cap": 0.75
    }
  ]
}
```

The Knowledge needed to reach a level is `base * level ^ exponent`.

All skills ship with base 100 and exponent 2.2 (about 15,850 Knowledge for the max level), except Protection, which uses exponent 1.9 (about 7,950 Knowledge) because its Knowledge is measured in health points.

Each entry in `buffs` is one level benefit:

- `buff`: the id of the benefit.
- `values`: the value at each level, starting at level 1. Percentages are fractions (`0.25` is 25%); counts, such as `praxis:extra_enchantments`, are whole numbers.
- `extra_per_level` (optional): added for every level past the end of `values`. Without it, the last value is kept.
- `cap` (optional): the maximum value the benefit can reach.

These files are loaded when a world or server starts. `/reload` does not reload them, so rejoin the world after editing.

The amounts of Knowledge given by each action are currently set in code and are not configurable. Gear Knowledge uses the same amounts as the skills, plus the fixed values listed in Gear Knowledge. The transfer amounts (100, 10 and Max) and the 1 to 1 rate to gear are set in code too, and so are the colors of each skill.

### Tier definitions

Each Tier is defined by datapack, one file per Tier:

```
data/praxis/praxis/tier_definition/tier_<1-7>.json
```

```json
{
  "knowledge_required": 756,
  "upgrade_cost": 2,
  "initial_chance": 0.02
}
```

- `knowledge_required`: Knowledge needed to go up from this Tier to the next. Tier VII has none.
- `upgrade_cost`: levels an upgrade to this Tier costs in the anvil with a gem. Scrolls use the sum of the costs of the Tiers they climb.
- `initial_chance`: chance (0 to 1) that a crafted or found piece comes with this Tier.

These files are loaded when a world or server starts. `/reload` does not reload them, so rejoin the world after editing.

### Tier benefits

Unlike skills and Tiers, the benefits are not defined by datapack. The scale of every Tier and the maximum of each benefit per kind of piece are set in code, in a single table (`TierBenefits`). Changing a value means editing that table and rebuilding.

Two benefits need a mixin: durability (`ItemStack`) and the time waiting for a bite (`FishingHook`).

### Loot tables and modifiers

Gems and scrolls are added to chests with global loot modifiers, so everything is editable with a datapack:

```
data/praxis/loot_table/gems/tier_<1-7>.json                  chance of each gem
data/praxis/loot_table/scrolls/tier_<1-7>.json               chance of each scroll
data/praxis/loot_modifiers/tier_gem_<1-7>.json               chests that give each gem
data/praxis/loot_modifiers/tier_scroll_<1-7>.json            chests that give each scroll
data/praxis/loot_modifiers/roll_item_tiers.json              initial Tier of pieces in chests
data/praxis/loot_modifiers/roll_item_tiers_fishing.json      initial Tier of pieces caught by fishing
data/praxis/loot_modifiers/roll_item_tiers_bartering.json    initial Tier of pieces from piglin bartering
```

Every file in a `loot_modifiers` folder is loaded automatically: there is no list to edit, so a modifier cannot be turned off by leaving it out of a list.

Mob drops and villager trades are not loot tables, so their initial Tier is set in code (`MobDropTierHandler` and `VillagerTradeMixin`) and uses the same chances as the rest.

To make a chest of another mod give higher Tiers, add a file like this to your datapack. It is loaded automatically:

```json
// data/yourpack/loot_modifiers/praxis_tier_2_extra.json
{
  "type": "neoforge:add_table",
  "condition": {
    "type": "minecraft:any_of",
    "terms": [
      { "type": "neoforge:loot_table_id", "loot_table_id": "yourmod:chests/your_chest" }
    ]
  },
  "table": "praxis:gems/tier_2"
}
```

Two loot conditions are added: `praxis:chest_table` (any chest loot table) and `praxis:modded_chest` (chest loot tables of other mods).

## Extending Praxis

Praxis can be extended without writing code through datapacks (skill and Tier definitions, loot modifiers and recipes) and item tags (`praxis:tierable`, `praxis:melee_weapons`, `praxis:ranged_weapons` and `c:ores`). Addons written as separate mods are allowed by the license (see License). The code of Praxis is not a documented API yet and may change between versions.

Compatibility note: while a player has the Enchanter power benefit, the enchanting table uses Praxis's own copy of the vanilla enchantment selection, so changes another mod makes to that selection do not apply to that player.

## Languages

Praxis is available in English, Spanish, French, Portuguese and Russian. The texts of the translations are neutral and the same for every regional variant of a language: `es_es`, `es_ar` and `es_mx` all use the same Spanish. "Tier" is not translated in any language.

The French, Portuguese and Russian translations were made with AI assistance and have not been reviewed by native speakers. Corrections are welcome.

English lives in `src/main/resources/assets/praxis/lang/en_us.json`. Every other language has a single source file in `src/lang/` (`es.json`, `fr.json`, `pt.json` and `ru.json`). Minecraft does not fall back from one regional variant to another, so during the build (`processResources`) Gradle copies each source file into `assets/praxis/lang/` once for every variant of that language. The list of variants is `langVariants` in `build.gradle`, and the generated files do not exist in the source tree.

- **Add a variant of an existing language:** add its code to the list of that language in `langVariants`.
- **Add a new language:** create `src/lang/<name>.json` with every key of `en_us.json`, and add an entry for it in `langVariants` with the game's codes for that language.
- **Give one variant its own wording:** create `src/main/resources/assets/praxis/lang/<code>.json` by hand with every key, and remove that code from `langVariants`.

A key missing from a translation is shown in English. The `%1$s` style placeholders must be kept in every translation.

## Building

Building needs Java 25.

```
./gradlew build       # compile and package
./gradlew runClient   # launch a development client
./gradlew runServer   # launch a development server
```

The jar is written to `build/libs` as `praxis-neoforge-26.3-<version>.jar` and includes the `LICENSE` file. The build fails if `LICENSE` or one of the language sources in `src/lang/` is missing.

The language files of the regional variants are generated by `processResources`, so build and run through Gradle.

## Reporting issues

If you find a bug, open an issue in this repository with the Minecraft, NeoForge and Praxis versions, what you did before it happened and the `logs/latest.log` file. If it happened on a server, attach the server log too. If the game crashed, attach the crash report.

## License

Praxis is released under the Praxis License, a custom license. See the [LICENSE](LICENSE) file for the full text.

In short:

- You can play it, use it on servers and include it in modpacks without asking for permission.
- You can redistribute the unmodified mod elsewhere, as long as you credit Shatter as the author and keep the license with it.
- You can create addons and extensions as separate mods, under any license you want, as long as they do not copy code or assets from Praxis.
- Changing its behavior with datapacks, resource packs or configuration files is allowed.
- You cannot modify the mod, copy its code or assets into another project, or distribute a modified version without written permission.

This summary is not the license. If there is any difference, the text in `LICENSE` applies.