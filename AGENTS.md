# Tuna Town — Complete Contributor and Agent Reference

## Project identity and source of truth

Tuna Town is a **pure incremental fishing game** built with Java and FXGL. It intentionally uses a static dock/town scene and a right-side tabbed shop rather than a roaming tilemap. This keeps the game focused on its fishing, progression, and prestige loop.

`tuna_town_game_plan.md` is the complete design source of truth. It defines the game scope, math, catch roster, upgrades, palette, layout, and implementation direction. Do not invent new mechanics, art direction, persistence, audio, a roaming map, NPC dialogue, or distribution requirements without explicit direction.

## Current implementation status

- The project is playable and launches as a `1040 x 680` FXGL application.
- Fishing, Turbo Winch, Power Yank, catches, Golden mutations, Scrap, all three shop tabs, Crab Pots, Auto-Winch, Tuna Frenzy, and prestige are implemented.
- Rendering uses JavaFX shapes, gradients, labels, controls, and transitions. No external images, audio, fonts, or runtime assets are required.
- Maven package validation succeeded on 2026-11-26. There are no test source files yet.
- The intended game scope is a single static dock/ocean scene. Keep the scope locked unless asked otherwise.

## Repository map

| Path | Purpose |
| --- | --- |
| `src/main/java/game/Main.java` | Maven entry point. Delegates startup to `TunaTownApp`. |
| `src/main/java/game/TunaTownApp.java` | FXGL bootstrap, ocean/dock drawing, input, shop controls, popup animation, and UI refresh. |
| `src/main/java/game/GameState.java` | Non-UI state machine, currencies, upgrades, payout math, Frenzy, passive income, and prestige reset. |
| `src/main/java/game/FishFactory.java` | Weighted catch selection, size variance, Golden mutation, coin values, and Scrap yields. |
| `tuna_town_game_plan.md` | Full master design and implementation plan. |
| `README.md` | Player-facing installation, controls, systems, formulas, roster, and shop reference. |
| `pom.xml` | Maven project configuration and `exec-maven-plugin` launch entry (`game.Main`). |
| `mvnw`, `mvnw.cmd`, `.mvn/` | Maven Wrapper files. |
| `target/`, `bin/` | Generated compiler/build outputs; never edit by hand. |

All production source belongs under `src/main/java/game` and must declare `package game;`.

## Build and launch

The project uses Java release 17, UTF-8 source encoding, and direct dependency `com.github.almasb:fxgl:17.3`. Run commands from the repository root:

```powershell
.\mvnw.cmd compile exec:java
.\mvnw.cmd test
.\mvnw.cmd package
```

The first command opens the game. `package` creates `target/my-game-1.0-SNAPSHOT.jar`; it is not configured with a `Main-Class`, so do not assume `java -jar` will work. If JavaFX/FXGL module-path issues occur in an IDE, use the Maven launch command first; `Main` is deliberately a plain launcher that calls `TunaTownApp.main(args)`.

## Architecture and responsibilities

`Main` should remain thin. `TunaTownApp` owns only FXGL and JavaFX-facing concerns: window setup, nodes, colors, mouse binding, shop buttons, UI refresh, and animation. `GameState` owns rules and must remain testable without JavaFX. `FishFactory` owns random catch construction; do not duplicate roster math in the UI.

### Game-state lifecycle

`GameState.Phase` is the authoritative fishing state machine:

1. `DROPPING`: the hook moves down to `maxDepth`.
2. `BITE_WINDOW`: the hook waits at maximum depth for `0.70` seconds and displays the Power Yank ring.
3. `REELING`: the hook returns to the surface; delivery awards the stored haul and starts the next drop.

Use `onUpdate(double tpf)` / `GameState.update(double)` for frame-based movement. Use FXGL timers for recurring events such as Crab Pots. Never use `Thread.sleep()` on the UI thread.

## Exact game rules and formulas

### Base stats

| Stat | Formula / starting value |
| --- | --- |
| Maximum depth | `35 + depthLvl * 20` metres |
| Drop speed | `28 + sinkerLvl * 9` metres/second |
| Reel speed | `24 + reelLvl * 8` metres/second |
| Hook capacity | `1 + hookLvl` catches per trip |
| Golden chance | `3.0 + lureLvl * 2.5` percent |
| Power Yank multiplier | `2.0 + yankLvl * 0.35` |

### Active mechanics

- Holding primary click while the pointer began in the ocean (`x <= 590`) gives Turbo Winch: `2.5x` drop and reel speed. The line is orange.
- Releasing during `BITE_WINDOW` is a Power Yank: `1.5x` reel speed for that trip, the Power Yank value multiplier, and base `18%` Frenzy charge instead of `10%`.
- Auto-Winch applies when not holding the mouse: `1 + autoWinchLvl * 0.4` speed.
- Tuna Frenzy starts at 100% charge, lasts 15 seconds, gives `3x` payout and `1.8x` hook speed. A Frenzy-active catch does not add more charge.

### Currency and progression formulas

```text
upgradeCost(level) = floor(baseCost * growth^level)
globalMultiplier = (1 + 0.18 * marketLvl)
                 * (1 + 0.25 * goldenTokens)
                 * (frenzyActive ? 3.0 : 1.0)
pendingTokens = max(0, floor(sqrt(lifetimeCoins / 100000)) - goldenTokens)
crabPotPayout = round((15 + maxDepth * 0.8) * crabPotLvl * globalMultiplier)
```

Use `double` for coin totals and payouts. `GameState.format()` renders large values as `K`, `M`, `B`, or `T`.

### Prestige reset

When at least one pending Golden Tuna Token exists, prestige resets coins, run lifetime coins, Scrap, every upgrade level, hook/depth state, Frenzy state, and current haul. Golden Tokens remain and each gives a permanent `+25%` payout multiplier.

## Catch data — do not change values casually

At maximum depth, roll once per hook capacity from every eligible item. A catch is eligible when `minDepth <= currentDepth`; selection is weighted by `weight`.

| Catch | Type | Min depth | Base coins | Scrap | Weight |
| --- | --- | ---: | ---: | ---: | ---: |
| Rusty Tin Can | Junk | 0m | 4 | 2 | 15 |
| Harbor Minnow | Fish | 0m | 12 | 0 | 45 |
| Skipjack Tuna | Tuna | 25m | 35 | 0 | 30 |
| Sunken Driftwood | Junk | 50m | 25 | 4 | 12 |
| Yellowfin Tuna | Tuna | 80m | 110 | 0 | 35 |
| Electric Eel | Fish | 130m | 280 | 1 | 25 |
| Bluefin Tuna | Tuna | 200m | 750 | 0 | 30 |
| Old Ship Anchor | Relic | 260m | 400 | 10 | 10 |
| Giant Swordfish | Fish | 340m | 2,100 | 0 | 25 |
| Abyssal King Tuna | Boss Tuna | 450m | 6,500 | 5 | 18 |

For each roll, size variance is `0.85 + random(0..0.35)`. A Golden mutation has the Golden chance shown above, prefixes the name with `Golden`, multiplies coins by `4.0`, and adds 2 Scrap. Catch value is rounded after applying size, Golden, Global, and any Power Yank multiplier.

## Shop catalog — all 11 items

### Rod & Boat — Tuna Coins

| Upgrade | Variable | Base / growth | Effect |
| --- | --- | --- | --- |
| Reinforced Spool | `depthLvl` | 45 / 1.22 | +20m maximum depth per level |
| Lead Sinker | `sinkerLvl` | 30 / 1.16 | +9m/s drop speed per level |
| Turbo Reel | `reelLvl` | 35 / 1.16 | +8m/s reel speed per level |
| Multi-Hook Rig | `hookLvl` | 450 / 2.40 | +1 catch per trip per level |

### Tuna Market — Tuna Coins

| Upgrade | Variable | Base / growth | Effect |
| --- | --- | --- | --- |
| Tuna Market | `marketLvl` | 90 / 1.18 | +18% fish-sale multiplier per level |
| Golden Lure | `lureLvl` | 200 / 1.24 | +2.5% Golden chance per level |
| Power Yank Tuner | `yankLvl` | 250 / 1.28 | +0.35x Power Yank multiplier per level |
| Frenzy Bell | `frenzyBoostLvl` | 320 / 1.25 | +15% Frenzy-charge speed per level |

### Town & Prestige — Scrap / reset

| Upgrade | Variable | Base / growth | Effect |
| --- | --- | --- | --- |
| Town Crab Pots | `crabPotLvl` | 5 Scrap / 1.25 | Pays passive coins every 3 seconds |
| Auto-Winch | `autoWinchLvl` | 20 Scrap / 2.50 | +40% idle hook speed per level |
| Expand Tuna Town | `prestigeReset()` | lifetime-coin formula | Reset for pending Golden Tuna Tokens |

## Visual and layout constraints

The window is 1040x680. The ocean/town panel is 590px wide and the shop is 450px wide. Water surface is `y=135`; depth scale is `4.2px` per metre. Camera tracking is `max(0, hookWorldY - 680 * 0.55)`.

| Element | Required color |
| --- | --- |
| Sky / shallow water / shallow bottom | `#9BDCEB` / `#00AFD7` / `#0C508C` |
| Abyss top / bottom | `#08122D` / `#030612` |
| Frenzy surface / fill | `#FFAF2D` / `#FFBE28` |
| Pier / shack / stall / boat | `#734B28` / `#D75546` / `#F0C850` / `#965F2D` |
| Normal line / Turbo line / hook | `#FFFFFF` / `#FFA500` / light gray |
| Power Yank ring | `#5AFF91` |
| Shop panel / button | `#161A22` / `#2A3242` |
| Coin heading / substats | `#FFD746` / `#B4D7F0` |
| Standard / highlight popup | `#FFE86E` / `#6EFFA0` |

Preserve the existing dock, shack, market stall, boat, gradient water, Frenzy bar, depth label, popup, and shop-tab composition unless a visual redesign is requested.

## Testing and change checklist

For changes to game rules, test these cases manually and add automated unit tests under `src/test/java` once a test dependency is chosen:

1. Base automatic catch and delivery award coins and Scrap.
2. Hold/release behavior changes speed and performs Power Yank only in the ring.
3. Every upgrade charges the correct rounded cost and changes the listed stat.
4. Golden catch odds, bonus Scrap, and 4x payout work.
5. Frenzy activates at 100%, expires after 15 seconds, and multiplies payout/speed.
6. Crab Pots pay exactly every 3 seconds and scale with level, depth, and global multiplier.
7. Prestige cannot run without a pending token and fully resets the intended run state.

Run `./mvnw.cmd test` and `./mvnw.cmd package` before handoff. Do not call a successful build a behavioral test: it only confirms compilation because the project has no test classes yet.

## Working-tree and scope rules

- Do not modify `target/` or `bin/` by hand; builds regenerate them.
- `.gitignore` is empty. Ask before changing ignore behavior or deleting generated output.
- Preserve the existing FXGL 17.3 dependency version unless a dependency change is explicitly requested.
- Avoid background threads for UI changes unless JavaFX thread safety is handled deliberately.
- Keep UI code in `TunaTownApp`, rules in `GameState`, and random roster data in `FishFactory`.
- Future polish suggested by the plan: custom fish, additional dock buildings/lighthouse unlocked by tokens, and optional save data. These are not currently implemented requirements.
