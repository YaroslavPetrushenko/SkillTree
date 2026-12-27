# SkillTree — a skill tree for Paper 1.21.1

A plugin with real stat buffs and configurable leveling difficulty. No custom models: skill icons use vanilla `Material` items, and the GUI is a standard inventory.

## Installation

1. Place `build/libs/SkillTree-1.0.0.jar` in the `plugins/` folder of a Paper 1.21.1 server.
2. Start the server: it creates `plugins/SkillTree/config.yml`, `messages.yml`, `playerdata.yml`.
3. Players open the skill tree with `/skilltree` (aliases `/skills`, `/st`).

## Mechanics

- **20 skills** across 4 branches: Combat, Gathering, Crafting, Survival.
- **Skill points** accumulate from XP earned through actions. Each point requires `xp-per-point` XP in that skill.
- **A level** costs `cost-per-level` points, up to `max-level`.
- **Real buffs**: attribute modifiers (`GENERIC_MAX_HEALTH` +2 HP per Defense level,
  `GENERIC_ATTACK_DAMAGE` +1 damage) and infinite effects (speed, jump boost, regeneration, haste),
  plus event-based chances (double drops, potion preservation, fuel efficiency, reduced durability loss).

| Skill | Branch | Buff |
|---|---|---|
| fighting | Combat | +1 melee damage per level |
| swordsmanship | Combat | +5% sword damage per level |
| archery | Combat | +10% arrow damage per level |
| defense | Combat | +1 heart (2 HP) per level |
| mining | Gathering | +mining speed (Haste) |
| woodcutting | Gathering | +10% chance of double logs |
| fishing | Gathering | +10% chance of double catches |
| foraging | Gathering | +10% chance of double plant drops |
| animal_husbandry | Gathering | +10% chance of double wool |
| mining_speed | Gathering | +5% chance of bonus ore |
| farming | Crafting | +10% chance of double crops |
| crafting | Crafting | +8% chance of double crafting output |
| repair | Crafting | -10% tool wear |
| alchemy | Crafting | +10% chance to keep a potion |
| fuel_efficiency | Crafting | +10% fuel burn time |
| speed | Survival | +movement speed |
| healing | Survival | constant regeneration |
| jump | Survival | +jump height |
| exploration | Survival | -10% fall damage |
| taming | Survival | +10% chance of double mob drops |

## Commands

- `/skilltree` — open the skill tree (GUI)
- `/skilltree info` — list skills and points in chat
- `/skilltree reload` — reload the configuration (permission `skilltree.admin`)
- `/skilltree give <player> <skill> <points>` — grant points (permission `skilltree.admin`)
- `/skilltree reset <player>` — reset progress (permission `skilltree.admin`)

## Leveling difficulty

Everything is configured in `config.yml`:

```yaml
points:
  xp-per-point: 500     # XP required per point
  cost-per-level: 1     # points required per level
  max-level: 5
xp:
  kill-mob: 10
  break-block: 2
  global-multiplier: 1.0   # 0.5 makes leveling twice as slow
skill-multipliers:
  fighting: 1.0
```

## Building

```bash
./gradlew build
```

Requires JDK 21. Output jar: `build/libs/SkillTree-1.0.0.jar`.

For manual testing over RCON, set the environment variables `SKILLTREE_RCON_HOST` (default `127.0.0.1`), `SKILLTREE_RCON_PORT` (default `25575`) and `SKILLTREE_RCON_PASSWORD`, then run `python tools/live_test.py`. The local test server used port `25576`.

## Limitations

- A live client was not available for GUI testing in this environment: the GUI, clicks and attribute grants were verified
  through code review and on a server without a player (see `stage2_live_test_results.md`).
- `magic`, `trading` and `building` from the ideas list are not implemented: there are no vanilla mechanics for them,
  and we do not ship placeholder buffs.

## License

All rights reserved — source-available; see [LICENSE](LICENSE). The code is public for viewing only; reuse requires prior written permission. Releases published before this license change remain under MIT for those releases.
