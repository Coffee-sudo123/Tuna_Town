# Tuna Town

**Tuna Town** is a Java/FXGL incremental fishing game. Your boat fishes from a small coastal dock while you improve its gear, discover deeper catches, collect Scrap, automate income, trigger Tuna Frenzy, and expand the town through prestige.

The game has a static dock and ocean scene on the left and a three-tab upgrade shop on the right. It uses no external sprites, audio, or runtime art files: the scene is made from JavaFX shapes, gradients, labels, and controls.

## Requirements

| Requirement | Details |
| --- | --- |
| Java | JDK 17 |
| Build tool | Maven Wrapper included; a separate Maven install is not required |
| Game library | FXGL 17.3, downloaded by Maven on first build if not already cached |
| Operating system | Developed and launched with the supplied Windows `mvnw.cmd` wrapper |

## Launch the game

Open PowerShell in the repository root and run:

```powershell
.\mvnw.cmd compile exec:java
```

This opens the Tuna Town window at `1040 x 680` pixels. The generated JAR is not configured as a standalone `java -jar` application, so use the Maven command above to play.

## Controls

| Input | Result |
| --- | --- |
| Hold left mouse button over the ocean | Activates the orange-line **Turbo Winch**, moving the hook at `2.5x` speed. |
| Release left mouse button inside the green `RELEASE!` ring | Performs a **Power Yank**: `1.5x` reeling for that trip, stronger catch value, and more Frenzy charge. |
| Click shop buttons on the right | Buys upgrades when you have enough Tuna Coins or Scrap. |
| Click a shop tab | Switches between Rod & Boat, Tuna Market, and Town & Prestige. |

## The fishing loop

1. The hook automatically descends from the boat to your current maximum depth.
2. At the bottom, a green ring shrinks around the hook for `0.70` seconds.
3. Release within that ring for a Power Yank, or do nothing and the game catches fish automatically.
4. The hook reels back to the boat and sells the haul for **Tuna Coins** and sometimes **Scrap**.
5. Spend the rewards to reach deeper water, get faster, catch more per trip, and automate the town.

### Active bonuses

**Turbo Winch** works while you hold the primary mouse button over the ocean. It applies to both dropping and reeling. **Power Yank** is only available during the green ring; it starts at a `2.00x` catch-value multiplier and can be upgraded by `+0.35x` per level.

### Tuna Frenzy

Each catch fills the Frenzy bar. Automatic catches grant 10% base charge; Power Yanks grant 18% base charge. The Frenzy Bell upgrade increases this charge rate by 15% per level.

At 100%, Tuna Frenzy begins for 15 seconds:

- Coin payout is multiplied by `3x`.
- Hook speed is multiplied by `1.8x`.
- The water surface and Frenzy bar turn gold.

## Catches, depth, and Golden mutations

At the bottom of each trip, the game rolls once per hook capacity. Every catch whose minimum depth is at or below your current depth can enter the weighted pool.

| Catch | Category | Min depth | Base coins | Base Scrap | Weight |
| --- | --- | ---: | ---: | ---: | ---: |
| Rusty Tin Can | Junk | 0m | $4 | 2 | 15 |
| Harbor Minnow | Fish | 0m | $12 | 0 | 45 |
| Skipjack Tuna | Tuna | 25m | $35 | 0 | 30 |
| Sunken Driftwood | Junk | 50m | $25 | 4 | 12 |
| Yellowfin Tuna | Tuna | 80m | $110 | 0 | 35 |
| Electric Eel | Fish | 130m | $280 | 1 | 25 |
| Bluefin Tuna | Tuna | 200m | $750 | 0 | 30 |
| Old Ship Anchor | Relic | 260m | $400 | 10 | 10 |
| Giant Swordfish | Fish | 340m | $2,100 | 0 | 25 |
| Abyssal King Tuna | Boss Tuna | 450m | $6,500 | 5 | 18 |

Every catch also has a random size multiplier from `0.85x` to `1.20x`.

### Golden catches

Golden chance starts at 3.0% and increases by 2.5 percentage points for every Golden Lure level. A Golden catch:

- Adds `Golden` before its name.
- Multiplies its coin value by `4x`.
- Adds 2 bonus Scrap.

## Upgrades

Every repeated upgrade uses this cost formula:

```text
cost(level) = floor(base cost × growth rate ^ level)
```

### Rod & Boat — bought with Tuna Coins

| Upgrade | Base cost | Growth | Starting stat | Per-level effect |
| --- | ---: | ---: | --- | --- |
| Reinforced Spool | $45 | 1.22 | 35m max depth | +20m max depth |
| Lead Sinker | $30 | 1.16 | 28m/s drop speed | +9m/s drop speed |
| Turbo Reel | $35 | 1.16 | 24m/s reel speed | +8m/s reel speed |
| Multi-Hook Rig | $450 | 2.40 | 1 catch per drop | +1 catch per drop |

### Tuna Market — bought with Tuna Coins

| Upgrade | Base cost | Growth | Starting stat | Per-level effect |
| --- | ---: | ---: | --- | --- |
| Tuna Market | $90 | 1.18 | 1.00x sale multiplier | +18% fish sale price |
| Golden Lure | $200 | 1.24 | 3.0% Golden chance | +2.5% Golden chance |
| Power Yank Tuner | $250 | 1.28 | 2.00x Power Yank | +0.35x Power Yank value |
| Frenzy Bell | $320 | 1.25 | 10% / 18% Frenzy charge | +15% charge speed |

### Town & Prestige — bought with Scrap or progression

| Upgrade | Base cost / trigger | Growth | Effect |
| --- | --- | ---: | --- |
| Town Crab Pots | 5 Scrap | 1.25 | Pays passive coins every 3 seconds. |
| Auto-Winch | 20 Scrap | 2.50 | Adds 40% idle hook speed per level while not holding the mouse. |
| Expand Tuna Town | Pending Golden Token | — | Resets the current run for permanent Golden Tuna Tokens. |

## Automation and prestige

### Town Crab Pots

Crab Pots activate every three seconds. Their payout is:

```text
round((15 + maximum depth × 0.8) × Crab Pot level × global multiplier)
```

This makes deeper runs and value upgrades useful even while you are not interacting.

### Golden Tuna Tokens

You can expand Tuna Town when the following formula gives at least one pending token:

```text
pending tokens = max(0, floor(sqrt(lifetime Tuna Coins / 100,000)) - Golden Tokens)
```

Prestige resets your current Tuna Coins, run lifetime coins, Scrap, upgrades, hook depth, Frenzy charge, and active haul. Golden Tuna Tokens stay forever and each one gives `+25%` global payout.

The full payout multiplier is:

```text
(1 + 0.18 × Tuna Market level)
× (1 + 0.25 × Golden Tuna Tokens)
× (Tuna Frenzy active ? 3.0 : 1.0)
```

## Visual layout

- **Ocean and dock:** left `590px` of the window.
- **Shop and prestige panel:** right `450px`.
- **Surface:** `y = 135px`; depth is displayed at `4.2px` per metre.
- **Camera:** tracks deep hooks while keeping the surface scene visible near the top.
- **Dock scene:** wooden pier, coral fishmonger shack, yellow market stall, fishing boat, gradient ocean, hook line, Frenzy bar, and floating catch messages.

## Build and verification

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

`package` writes `target/my-game-1.0-SNAPSHOT.jar`. The project currently has no test source files, so these commands verify compilation and packaging rather than gameplay behavior.

## Project structure

| File | Responsibility |
| --- | --- |
| `src/main/java/game/Main.java` | Maven launch entry point. |
| `src/main/java/game/TunaTownApp.java` | FXGL application, scene, mouse input, shop UI, and animations. |
| `src/main/java/game/GameState.java` | Fishing loop, state machine, currencies, upgrades, Frenzy, automation, and prestige. |
| `src/main/java/game/FishFactory.java` | Weighted fish roster, size variance, and Golden mutations. |
| `tuna_town_game_plan.md` | Full game-design and art/UI specification. |
| `AGENTS.md` | Detailed technical notes for contributors and coding agents. |

## Development notes

Keep gameplay changes in `GameState`, catch-table changes in `FishFactory`, and JavaFX/FXGL presentation changes in `TunaTownApp`. Avoid `Thread.sleep()` because it freezes the UI; use the FXGL update loop, game timer, or JavaFX animations instead. Do not manually edit `target/` or `bin/`, as they are generated build outputs.
