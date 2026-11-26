# TUNA TOWN — Complete Master Game Design, Art/UI Bible & FXGL Engineering Plan

This document is the complete, all-in-one blueprint for **Tuna Town**: genre and scope decisions, core incremental mechanics, exact math formulas, every single fish/scrap item and mutation, every single shop upgrade across all tabs, complete color palette and visual layout specs, warnings/pitfalls, team division of labor, build milestones, and runnable Java (`FXGL`) code.

---

## 1. Genre & Scope Decisions

* **Title:** *Tuna Town*
* **Genre:** Pure Incremental Fishing Game with a static dock/town scene and a tabbed shop/prestige hub.
* **Engine / Stack:** Java + **FXGL** (`com.almasb.fxgl`).
* **Why This Exact Scope:**
  * Building a roaming tilemap town with collision math, camera scrolling, and NPC dialogue from scratch with zero prior game-dev experience will eat 90% of your time on bugs instead of fun.
  * Drawing **Tuna Town** (pier, red shack, yellow market stall, boat, ocean depth gradient, swimming silhouettes) on the left `590px` and putting a clean 3-tab shop on the right `450px` gives the charm of a town with minimal coding overhead.
  * Everything renders using crisp FXGL/JavaFX shapes, linear gradients, and styled UI nodes—zero external image or audio dependencies required to run.

---

## 2. Core Gameplay Loop & Mechanics

### Passive Engine (Always Running)
1. **Drop Phase (`DROPPING`):** Your hook descends straight down from the boat at `dropSpeed` meters/sec until it hits `maxDepth`.
2. **Bite Window (`BITE_WINDOW`):** At `maxDepth`, a green shrinking timing ring closes around the hook for `0.70s` (`BITE_WINDOW`). If the player does not release the mouse in time, the hook automatically catches fish and starts reeling up.
3. **Reel & Deliver Phase (`REELING`):** The hook rises back to the surface at `reelSpeed` meters/sec and sells the haul to Tuna Town for **Tuna Coins** (`$`) and **Scrap**.

### Active Play Mechanics
* **Hold Left-Click — Turbo Winch:** Holding primary click over the ocean (`x <= 590`) turns the fishing line orange (`#FFA500`) and boosts drop/reel speed by **$2.5\times$**.
* **Release Left-Click in Ring — Power Yank:** Releasing primary click while the shrinking ring is visible at `maxDepth` triggers a **Power Yank**:
  * Increases reel speed for that trip by **$1.5\times$**.
  * Multiplies catch value by `powerYankMult` (starts at **$2.0\times$**, upgrades by $+0.35\times$ per level).
  * Grants $+18\%$ base **Tuna Frenzy** charge (instead of $+10\%$).
* **Tuna Frenzy Gauge (`0%` to `100%`):**
  * Fills on every catch.
  * At `100%`, triggers **15 seconds of Tuna Frenzy**: **$3.0\times$ coin payout**, **$1.8\times$ hook speed**, and the ocean surface & frenzy bar glow bright gold (`#FFAF2D` / `#FFBE28`).

### Passive Automation & Prestige
* **Town Crab Pots:** Tick every `3.0 seconds` via `FXGL.getGameTimer()`, awarding passive coins scaled by `maxDepth`, `crabPotLvl`, and `globalMultiplier`.
* **Auto-Winch:** Increases passive hook speed by $+40\%$ per level whenever the player is not holding the mouse button.
* **Expand Tuna Town (Prestige):** Resets `coins`, `lifetimeCoins`, `scrap`, all 10 upgrade levels, `currentDepth`, and `frenzyCharge` in exchange for **Golden Tuna Tokens**. Each token grants a permanent **$+25\%$ global payout multiplier**.

---

## 3. Complete Color Palette & Visual Design Bible

### Window & Layout Dimensions
* **Total Window Size:** `1040 x 680` pixels
* **Left Panel (Ocean & Town Scene):** `0` to `590px` (`590 x 680`)
* **Right Panel (Shop & Prestige UI):** `590` to `1040px` (`450 x 680`)
* **Water Surface Y-Coordinate:** `135.0px` (`SURFACE_Y`)
* **Depth Scale:** `4.2px` per meter (`PIXELS_PER_METER`)
* **Camera Tracking:** `cameraY = Math.max(0, hookWorldY - (680 * 0.55))` — keeps the hook centered once below ~55% screen height while keeping the sky, town, and boat visible near the surface.

### Complete Hex Color Specification

| Element | Hex / Color Code | Visual Details |
| :--- | :--- | :--- |
| **Sky Backdrop** | `#9BDCEB` | Light coastal sky (`590 x 135` at surface) |
| **Shallow Water Top** | `#00AFD7` | Bright turquoise at `0m` depth |
| **Shallow Water Bottom** | `#0C508C` | Deep coastal blue at `0m` depth |
| **Abyss Water Top** | `#08122D` | Midnight navy blended in as depth approaches `500m` |
| **Abyss Water Bottom** | `#030612` | Pitch-dark abyssal blue-black |
| **Frenzy Water Top** | `#FFAF2D` | Warm golden-orange glow during 15s Tuna Frenzy |
| **Wooden Pier** | `#734B28` | `145 x 16` dock extending from left edge (`x = 0`) |
| **Town Shack (Left)** | `#D75546` | Coral-red fishmonger shack (`46 x 40` at `x = 18`) |
| **Market Stall (Right)** | `#F0C850` | Golden-yellow market stall (`42 x 30` at `x = 72`) |
| **Player Fishing Boat** | `#965F2D` | Rounded hull (`90 x 26`, corner radius `12`) centered at `x = 315` |
| **Fishing Line (Normal)** | `#FFFFFF` | `2.5px` stroke width |
| **Fishing Line (Turbo)** | `#FFA500` (Orange) | `2.5px` stroke width while holding mouse |
| **Hook** | `#D3D3D3` (`LIGHTGRAY`) | Circle radius `6px` |
| **Power Yank Ring & Text** | `#5AFF91` | `3px` neon mint-green shrinking ring + `"RELEASE!"` label |
| **Frenzy Bar Track** | `rgba(0, 0, 0, 0.45)` | `220 x 20` rounded bar at `(15, 14)` |
| **Frenzy Bar Fill (Charging)** | `#3CD2FF` | Electric cyan fill (`0%` to `100%`) |
| **Frenzy Bar Fill (Active)** | `#FFBE28` | Bright gold countdown fill (`15.0s` to `0.0s`) |
| **Shop Panel Background** | `#161A22` | Dark slate panel (`450 x 680` at `x = 590`) |
| **Upgrade Button Fill** | `#2A3242` | Slate-blue button (`height = 68px`, bold white `12px` text) |
| **Coins Header Text** | `#FFD746` | Gold `24px` bold (`Tuna Coins: $...`) |
| **Sub-Stats Header Text** | `#B4D7F0` | Ice-blue `12px` (`Scrap | Golden Tokens | Hooks`) |
| **Popup — Standard / Coins** | `#FFE86E` | Warm yellow `15px` bold floating text |
| **Popup — Yank / Frenzy** | `#6EFFA0` | Bright mint-green `15px` bold floating text |

---

## 4. Complete Fish, Junk & Mutation Roster (`FishFactory`)

Every time the hook reaches `maxDepth`, it rolls `hookCapacity` (`1 + hookLvl`) times against all species whose `minDepth <= currentDepth`:

| # | Item / Species Name | Category | Min Depth | Base Value (`$`) | Base Scrap | Spawn Weight | Design / Role |
| :- | :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| 1 | **Rusty Tin Can** | Junk | $0\text{m}$ | `$4` | `2` | `15` | Early Scrap generator for Crab Pots |
| 2 | **Harbor Minnow** | Fish | $0\text{m}$ | `$12` | `0` | `45` | Most common starter catch |
| 3 | **Skipjack Tuna** | Tuna | $25\text{m}$ | `$35` | `0` | `30` | First tuna species (`Depth Lv.1` unlocks at $55\text{m}$) |
| 4 | **Sunken Driftwood** | Junk | $50\text{m}$ | `$25` | `4` | `12` | Mid-shallow Scrap source |
| 5 | **Yellowfin Tuna** | Tuna | $80\text{m}$ | `$110` | `0` | `35` | Bread-and-butter mid-game tuna |
| 6 | **Electric Eel** | Fish | $130\text{m}$ | `$280` | `1` | `25` | High-value mid-depth catch + `1` Scrap |
| 7 | **Bluefin Tuna** | Tuna | $200\text{m}$ | `$750` | `0` | `30` | Prized deep-water tuna |
| 8 | **Old Ship Anchor** | Relic | $260\text{m}$ | `$400` | `10` | `10` | Heavy Scrap jackpot (`10` Scrap) |
| 9 | **Giant Swordfish** | Fish | $340\text{m}$ | `$2,100` | `0` | `25` | Deep-sea predator payout |
| 10 | **Abyssal King Tuna** | Boss Tuna | $450\text{m}$ | `$6,500` | `5` | `18` | End-game trophy tuna (`$6,500` base + `5` Scrap) |

### Catch Modifiers (Rolled Per Fish)
* **Size Variance:** Random multiplier between **$0.85\times$ and $1.20\times$** (`0.85 + rng.nextDouble() * 0.35`).
* **Golden Mutation:**
  * **Trigger Chance:** `3.0% + (lureLvl * 2.5%)`
  * **Effect:** **$4.0\times$ coin payout**, **$+2$ bonus Scrap**, and adds the `"Golden "` prefix (e.g., *Golden Abyssal King Tuna*).

---

## 5. Complete Shop Catalog (All 3 Tabs & All 11 Items)

### Cost & Multiplier Formulas
* **Upgrade Cost Formula:**
  $$\text{Cost}(L) = \left\lfloor \text{BaseCost} \times (\text{Growth})^L \right\rfloor$$
* **Global Payout Multiplier:**
  $$\text{GlobalMult} = (1 + 0.18 \times L_{\text{market}}) \times (1 + 0.25 \times \text{GoldenTokens}) \times (\text{isFrenzyActive} ? 3.0 : 1.0)$$
* **Prestige Token Formula:**
  $$\text{PendingTokens} = \max\left(0,\ \left\lfloor \sqrt{\frac{\text{LifetimeCoins}}{100,000}} \right\rfloor - \text{GoldenTokens}\right)$$

### Tab 1: Rod & Boat (Paid in Tuna Coins `$`)

| Item Name | State Variable | Base Cost | Growth Rate | Starting Stat (`Lv.0`) | Effect Per Level |
| :--- | :--- | :---: | :---: | :---: | :--- |
| **Reinforced Spool** | `depthLvl` | `$45` | `1.22` | `35m` max depth | **+20m** Max Depth |
| **Lead Sinker** | `sinkerLvl` | `$30` | `1.16` | `28m/s` drop speed | **+9m/s** Drop Speed |
| **Turbo Reel** | `reelLvl` | `$35` | `1.16` | `24m/s` reel speed | **+8m/s** Reel Speed |
| **Multi-Hook Rig** | `hookLvl` | `$450` | `2.40` | `1` fish per drop | **+1 Fish** caught per drop |

### Tab 2: Tuna Market (Paid in Tuna Coins `$`)

| Item Name | State Variable | Base Cost | Growth Rate | Starting Stat (`Lv.0`) | Effect Per Level |
| :--- | :--- | :---: | :---: | :---: | :--- |
| **Tuna Market** | `marketLvl` | `$90` | `1.18` | `1.00x` price mult | **+18%** Fish Sale Price |
| **Golden Lure** | `lureLvl` | `$200` | `1.24` | `3.0%` Golden odds | **+2.5%** Golden Fish Chance |
| **Power Yank Tuner** | `yankLvl` | `$250` | `1.28` | `2.00x` Yank mult | **+0.35x** Power Yank Multiplier |
| **Frenzy Bell** | `frenzyBoostLvl` | `$320` | `1.25` | `10%` / `18%` charge | **+15%** Tuna Frenzy Charge Speed |

### Tab 3: Town & Prestige (Paid in Scrap & Prestige Reset)

| Item Name | State Variable | Cost / Trigger | Growth Rate | Starting Stat (`Lv.0`) | Effect |
| :--- | :--- | :---: | :---: | :---: | :--- |
| **Town Crab Pots** | `crabPotLvl` | `5 Scrap` | `1.25` | `$0 / 3s` | Earns `round((15 + maxDepth * 0.8) * lvl * globalMult)` every `3s` |
| **Auto-Winch** | `autoWinchLvl` | `20 Scrap` | `2.50` | `1.0x` idle speed | **+40%** passive hook speed when not holding mouse |
| **Expand Tuna Town** | `prestigeReset()` | $\ge \$100,000$ lifetime | $\sqrt{\text{Coins}/100\text{k}}$ | `0` Tokens | Resets run for **Golden Tuna Tokens** (**+25%** global value each) |

---

## 6. Warnings, Common Pitfalls & Best Practices

1. **Do NOT build a roaming tilemap town first:** Collision boxes, map transitions, and NPC pathfinding will stall a beginner team. Keep the town visual on the dock and use the right-hand `TabPane` for all shops.
2. **Do NOT use `Thread.sleep()` anywhere:** Calling `Thread.sleep()` freezes the JavaFX/FXGL UI thread. Drive all movement through `onUpdate(double tpf)` and `FXGL.getGameTimer()`.
3. **Always use `double` for currency and totals:** `int` overflows around $2.14\text{B}$. Using `double` with `GameState.format()` (`K`, `M`, `B`, `T`) keeps scaling clean.
4. **Watch out for JavaFX / FXGL module-path errors on newer JDKs:** Ensure `javafx.controls` and `javafx.graphics` are configured on your module/classpath in Maven/Gradle or IDE VM options, or launch via a separate `Launcher` class calling `TunaTownApp.main(args)` if launching a `GameApplication` subclass directly throws a JavaFX runtime error.
5. **Keep scope locked until the loop is playable:** Get the 3 files below running first before adding extra fish, sound effects, or extra town buildings.

---

## 7. Team Division & Build Roadmap

### How to Divide the Work
* **Person 1 — Core Logic, Math & Fish (`GameState.java`, `FishFactory.java`):** Owns currency math, upgrade cost curves, hook phase state machine, Frenzy charge/timer, Crab Pot payouts, and Prestige reset logic.
* **Person 2 — FXGL Scene, Art & Shop UI (`TunaTownApp.java`):** Owns the ocean depth gradient, town pier/shacks/boat visuals, line/hook/ring animations, floating popups, mouse input bindings, and the 3-tab shop UI.

### 4-Step Milestone Checklist
* **Milestone 1 (Core Window):** Create `FishFactory.java`, `GameState.java`, and `TunaTownApp.java`, and confirm the window launches at `1040 x 680`.
* **Milestone 2 (Fishing & Active Inputs):** Test holding click (`Turbo Winch`), releasing inside the green ring (`Power Yank`), and buying upgrades in **Rod & Boat** and **Tuna Market**.
* **Milestone 3 (Scrap, Automation & Prestige):** Collect Scrap from cans/driftwood/anchors/golden fish, buy **Town Crab Pots** and **Auto-Winch**, trigger **Tuna Frenzy**, and test **Expand Tuna Town**.
* **Milestone 4 (Custom Polish):** Add custom/inside-joke fish to `FISH_POOL`, draw extra shacks or a lighthouse on the pier as `goldenTokens` increases, and add a `save.txt` file writer if desired.

---

## 8. Complete Runnable FXGL Codebase

### File 1: `FishFactory.java`
```java
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FishFactory {
    public static class FishType {
        public final String name;
        public final int minDepth;
        public final double baseValue;
        public final int scrapYield;
        public final int weight;

        public FishType(String name, int minDepth, double baseValue, int scrapYield, int weight) {
            this.name = name;
            this.minDepth = minDepth;
            this.baseValue = baseValue;
            this.scrapYield = scrapYield;
            this.weight = weight;
        }
    }

    public static class CatchResult {
        public final String displayName;
        public final double coins;
        public final int scrap;
        public final boolean isGolden;

        public CatchResult(String displayName, double coins, int scrap, boolean isGolden) {
            this.displayName = displayName;
            this.coins = coins;
            this.scrap = scrap;
            this.isGolden = isGolden;
        }
    }

    private static final List<FishType> FISH_POOL = List.of(
        new FishType("Rusty Tin Can", 0, 4, 2, 15),
        new FishType("Harbor Minnow", 0, 12, 0, 45),
        new FishType("Skipjack Tuna", 25, 35, 0, 30),
        new FishType("Sunken Driftwood", 50, 25, 4, 12),
        new FishType("Yellowfin Tuna", 80, 110, 0, 35),
        new FishType("Electric Eel", 130, 280, 1, 25),
        new FishType("Bluefin Tuna", 200, 750, 0, 30),
        new FishType("Old Ship Anchor", 260, 400, 10, 10),
        new FishType("Giant Swordfish", 340, 2100, 0, 25),
        new FishType("Abyssal King Tuna", 450, 6500, 5, 18)
    );

    private final Random rng = new Random();

    public CatchResult rollCatch(double depthMeters, double goldenChancePct, double multiplier) {
        List<FishType> available = new ArrayList<>();
        int totalWeight = 0;

        for (FishType f : FISH_POOL) {
            if (depthMeters >= f.minDepth) {
                available.add(f);
                totalWeight += f.weight;
            }
        }

        int roll = rng.nextInt(Math.max(1, totalWeight));
        FishType chosen = available.get(0);
        int sum = 0;
        for (FishType f : available) {
            sum += f.weight;
            if (roll < sum) {
                chosen = f;
                break;
            }
        }

        boolean golden = (rng.nextDouble() * 100.0) < goldenChancePct;
        double sizeVariance = 0.85 + (rng.nextDouble() * 0.35);
        double goldenMult = golden ? 4.0 : 1.0;

        double finalCoins = Math.round(chosen.baseValue * sizeVariance * goldenMult * multiplier);
        int finalScrap = chosen.scrapYield + (golden ? 2 : 0);
        String name = (golden ? "Golden " : "") + chosen.name;

        return new CatchResult(name, finalCoins, finalScrap, golden);
    }
}
```

### File 2: `GameState.java`
```java
import java.util.ArrayList;
import java.util.List;

public class GameState {
    public enum Phase { DROPPING, BITE_WINDOW, REELING }

    // Currencies
    public double coins = 0;
    public double lifetimeCoins = 0;
    public int scrap = 0;
    public int goldenTokens = 0; // Prestige currency

    // Upgrade Levels (10 total)
    public int depthLvl = 0;
    public int sinkerLvl = 0;
    public int reelLvl = 0;
    public int hookLvl = 0;

    public int marketLvl = 0;
    public int lureLvl = 0;
    public int yankLvl = 0;
    public int frenzyBoostLvl = 0;

    public int crabPotLvl = 0;
    public int autoWinchLvl = 0;

    // Hook & Frenzy State
    public Phase phase = Phase.DROPPING;
    public double currentDepth = 0;
    public double biteTimer = 0;
    public final double BITE_WINDOW = 0.70;
    public boolean holdingMouse = false;
    public boolean powerYankSuccess = false;

    public double frenzyCharge = 0; // 0 to 100
    public double frenzyTimeLeft = 0;

    // Current Haul
    public double haulCoins = 0;
    public int haulScrap = 0;
    public int haulCount = 0;
    public String bestCatchName = "";

    // Floating Popups
    public static class Popup {
        public String text;
        public double x, y, life;
        public boolean highlight;
        public Popup(String text, double x, double y, boolean highlight) {
            this.text = text; this.x = x; this.y = y; this.life = 1.6; this.highlight = highlight;
        }
    }
    public List<Popup> popups = new ArrayList<>();
    private final FishFactory fishFactory = new FishFactory();

    // --- Computed Stats ---
    public double getMaxDepth() { return 35.0 + (depthLvl * 20.0); }
    public double getDropSpeed() { return 28.0 + (sinkerLvl * 9.0); }
    public double getReelSpeed() { return 24.0 + (reelLvl * 8.0); }
    public int getHookCapacity() { return 1 + hookLvl; }

    public double getGlobalMultiplier() {
        double marketMult = 1.0 + (marketLvl * 0.18);
        double tokenMult = 1.0 + (goldenTokens * 0.25);
        double frenzyMult = isFrenzyActive() ? 3.0 : 1.0;
        return marketMult * tokenMult * frenzyMult;
    }

    public double getGoldenChance() { return 3.0 + (lureLvl * 2.5); }
    public double getPowerYankMult() { return 2.0 + (yankLvl * 0.35); }
    public boolean isFrenzyActive() { return frenzyTimeLeft > 0; }

    // --- Upgrade Costs ---
    public double getDepthCost() { return Math.floor(45 * Math.pow(1.22, depthLvl)); }
    public double getSinkerCost() { return Math.floor(30 * Math.pow(1.16, sinkerLvl)); }
    public double getReelCost() { return Math.floor(35 * Math.pow(1.16, reelLvl)); }
    public double getHookCost() { return Math.floor(450 * Math.pow(2.4, hookLvl)); }

    public double getMarketCost() { return Math.floor(90 * Math.pow(1.18, marketLvl)); }
    public double getLureCost() { return Math.floor(200 * Math.pow(1.24, lureLvl)); }
    public double getYankCost() { return Math.floor(250 * Math.pow(1.28, yankLvl)); }
    public double getFrenzyCost() { return Math.floor(320 * Math.pow(1.25, frenzyBoostLvl)); }

    public int getCrabPotCost() { return (int) Math.floor(5 * Math.pow(1.25, crabPotLvl)); }
    public int getAutoWinchCost() { return (int) Math.floor(20 * Math.pow(2.5, autoWinchLvl)); }

    public int getPendingTokens() {
        int totalEarned = (int) Math.floor(Math.sqrt(lifetimeCoins / 100_000.0));
        return Math.max(0, totalEarned - goldenTokens);
    }

    public void update(double dt) {
        if (frenzyTimeLeft > 0) {
            frenzyTimeLeft = Math.max(0, frenzyTimeLeft - dt);
        }

        double speedMult = 1.0;
        if (holdingMouse) speedMult = 2.5;
        else if (autoWinchLvl > 0) speedMult = 1.0 + (autoWinchLvl * 0.4);
        if (isFrenzyActive()) speedMult *= 1.8;

        switch (phase) {
            case DROPPING:
                currentDepth += getDropSpeed() * speedMult * dt;
                if (currentDepth >= getMaxDepth()) {
                    currentDepth = getMaxDepth();
                    phase = Phase.BITE_WINDOW;
                    biteTimer = BITE_WINDOW;
                    powerYankSuccess = false;
                }
                break;

            case BITE_WINDOW:
                biteTimer -= dt;
                if (biteTimer <= 0) {
                    catchFish(false);
                    phase = Phase.REELING;
                }
                break;

            case REELING:
                double yankSpeed = powerYankSuccess ? 1.5 : 1.0;
                currentDepth -= getReelSpeed() * speedMult * yankSpeed * dt;
                if (currentDepth <= 0) {
                    currentDepth = 0;
                    deliverToTown();
                    phase = Phase.DROPPING;
                }
                break;
        }

        popups.removeIf(p -> {
            p.y -= 28 * dt;
            p.life -= dt;
            return p.life <= 0;
        });
    }

    public void attemptPowerYank() {
        if (phase == Phase.BITE_WINDOW) {
            powerYankSuccess = true;
            catchFish(true);
            phase = Phase.REELING;
            popups.add(new Popup("POWER YANK! " + String.format("%.1fx", getPowerYankMult()), 220, 320, true));
        }
    }

    private void catchFish(boolean yanked) {
        haulCoins = 0;
        haulScrap = 0;
        haulCount = getHookCapacity();
        bestCatchName = "";
        double bestVal = -1;

        double yankMult = yanked ? getPowerYankMult() : 1.0;
        for (int i = 0; i < haulCount; i++) {
            FishFactory.CatchResult c = fishFactory.rollCatch(currentDepth, getGoldenChance(), getGlobalMultiplier() * yankMult);
            haulCoins += c.coins;
            haulScrap += c.scrap;
            if (c.coins > bestVal) {
                bestVal = c.coins;
                bestCatchName = c.displayName;
            }
        }

        if (!isFrenzyActive()) {
            double gain = (yanked ? 18.0 : 10.0) * (1.0 + frenzyBoostLvl * 0.15);
            frenzyCharge += gain;
            if (frenzyCharge >= 100.0) {
                frenzyCharge = 0;
                frenzyTimeLeft = 15.0;
                popups.add(new Popup("TUNA FRENZY! 3x VALUE!", 190, 220, true));
            }
        }
    }

    private void deliverToTown() {
        coins += haulCoins;
        lifetimeCoins += haulCoins;
        scrap += haulScrap;

        String msg = "+$" + format(haulCoins) + " (" + bestCatchName + ")";
        if (haulScrap > 0) msg += " +" + haulScrap + " Scrap";
        popups.add(new Popup(msg, 210, 115, haulScrap > 0));

        haulCoins = 0;
        haulScrap = 0;
        haulCount = 0;
    }

    public void prestigeReset() {
        int earned = getPendingTokens();
        if (earned <= 0) return;
        goldenTokens += earned;
        coins = 0;
        lifetimeCoins = 0;
        scrap = 0;
        depthLvl = sinkerLvl = reelLvl = hookLvl = 0;
        marketLvl = lureLvl = yankLvl = frenzyBoostLvl = 0;
        crabPotLvl = autoWinchLvl = 0;
        currentDepth = 0;
        frenzyCharge = 0;
        frenzyTimeLeft = 0;
        phase = Phase.DROPPING;
    }

    public static String format(double n) {
        if (n < 1000) return String.format("%.0f", n);
        if (n < 1_000_000) return String.format("%.2fK", n / 1_000.0);
        if (n < 1_000_000_000) return String.format("%.2fM", n / 1_000_000.0);
        if (n < 1_000_000_000_000.0) return String.format("%.2fB", n / 1_000_000_000.0);
        return String.format("%.2fT", n / 1_000_000_000_000.0);
    }
}
```

### File 3: `TunaTownApp.java`
```java
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.input.UserAction;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class TunaTownApp extends GameApplication {

    private static final int OCEAN_WIDTH = 590;
    private static final int WINDOW_HEIGHT = 680;
    private static final double SURFACE_Y = 135.0;
    private static final double PIXELS_PER_METER = 4.2;

    private GameState state;

    // Ocean Visual Nodes
    private Rectangle waterRect;
    private Rectangle skyRect;
    private Rectangle pierRect;
    private Rectangle shackRed;
    private Rectangle shackYellow;
    private Rectangle boatHull;
    private Line fishingLine;
    private Circle hookCircle;
    private Circle yankRing;
    private Label yankLabel;
    private Label depthLabel;
    private Label hintLabel;

    // Frenzy Bar Nodes
    private Rectangle frenzyFill;
    private Label frenzyLabel;

    // Right-Side Shop UI Nodes
    private Label coinsLabel;
    private Label subStatsLabel;

    private Button depthBtn, sinkerBtn, reelBtn, hookBtn;
    private Button marketBtn, lureBtn, yankBtn, frenzyBtn;
    private Button crabPotBtn, autoWinchBtn, prestigeBtn;

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setTitle("Tuna Town");
        settings.setVersion("0.1");
        settings.setWidth(1040);
        settings.setHeight(WINDOW_HEIGHT);
    }

    @Override
    protected void initGame() {
        state = new GameState();

        waterRect = new Rectangle(OCEAN_WIDTH, WINDOW_HEIGHT);
        skyRect = new Rectangle(OCEAN_WIDTH, SURFACE_Y);
        skyRect.setFill(Color.web("#9BDCEB"));

        pierRect = new Rectangle(145, 16);
        pierRect.setFill(Color.web("#734B28"));

        shackRed = new Rectangle(46, 40);
        shackRed.setFill(Color.web("#D75546"));

        shackYellow = new Rectangle(42, 30);
        shackYellow.setFill(Color.web("#F0C850"));

        boatHull = new Rectangle(90, 26);
        boatHull.setArcWidth(12);
        boatHull.setArcHeight(12);
        boatHull.setFill(Color.web("#965F2D"));

        fishingLine = new Line();
        fishingLine.setStrokeWidth(2.5);
        fishingLine.setStroke(Color.WHITE);

        hookCircle = new Circle(6, Color.LIGHTGRAY);

        yankRing = new Circle(35, Color.TRANSPARENT);
        yankRing.setStroke(Color.web("#5AFF91"));
        yankRing.setStrokeWidth(3);
        yankRing.setVisible(false);

        yankLabel = new Label("RELEASE!");
        yankLabel.setTextFill(Color.web("#5AFF91"));
        yankLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        yankLabel.setVisible(false);

        Rectangle frenzyBg = new Rectangle(220, 20, Color.rgb(0, 0, 0, 0.45));
        frenzyBg.setArcWidth(10);
        frenzyBg.setArcHeight(10);
        frenzyBg.setTranslateX(15);
        frenzyBg.setTranslateY(14);

        frenzyFill = new Rectangle(0, 20, Color.web("#3CD2FF"));
        frenzyFill.setArcWidth(10);
        frenzyFill.setArcHeight(10);
        frenzyFill.setTranslateX(15);
        frenzyFill.setTranslateY(14);

        frenzyLabel = new Label("Tuna Frenzy: 0%");
        frenzyLabel.setTextFill(Color.WHITE);
        frenzyLabel.setFont(Font.font("System", FontWeight.BOLD, 11));
        frenzyLabel.setTranslateX(24);
        frenzyLabel.setTranslateY(17);

        depthLabel = new Label();
        depthLabel.setTextFill(Color.WHITE);
        depthLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        depthLabel.setTranslateX(15);
        depthLabel.setTranslateY(WINDOW_HEIGHT - 44);

        hintLabel = new Label("HOLD Click: Turbo Winch (2.5x) | RELEASE in ring: Power Yank!");
        hintLabel.setTextFill(Color.web("#D2EBFF"));
        hintLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        hintLabel.setTranslateX(15);
        hintLabel.setTranslateY(WINDOW_HEIGHT - 24);

        FXGL.getGameScene().addUINodes(
            waterRect, skyRect, pierRect, shackRed, shackYellow, boatHull,
            fishingLine, hookCircle, yankRing, yankLabel,
            frenzyBg, frenzyFill, frenzyLabel, depthLabel, hintLabel
        );

        FXGL.getGameTimer().runAtInterval(() -> {
            if (state.crabPotLvl > 0) {
                double passive = Math.round((15.0 + state.getMaxDepth() * 0.8)
                    * state.crabPotLvl * state.getGlobalMultiplier());
                state.coins += passive;
                state.lifetimeCoins += passive;
                showPopup("Crab Pots: +$" + GameState.format(passive), 60, 125, Color.web("#FFE86E"));
            }
        }, Duration.seconds(3));
    }

    @Override
    protected void initInput() {
        var input = FXGL.getInput();
        input.addAction(new UserAction("Cast / Yank") {
            @Override
            protected void onActionBegin() {
                if (input.getMouseXUI() <= OCEAN_WIDTH) {
                    state.holdingMouse = true;
                }
            }

            @Override
            protected void onActionEnd() {
                if (state.holdingMouse) {
                    state.holdingMouse = false;
                    boolean wasBite = (state.phase == GameState.Phase.BITE_WINDOW);
                    state.attemptPowerYank();
                    if (wasBite) {
                        showPopup("POWER YANK! " + String.format("%.1fx", state.getPowerYankMult()),
                            210, 320, Color.web("#6EFFA0"));
                    }
                }
            }
        }, MouseButton.PRIMARY);
    }

    @Override
    protected void initUI() {
        Pane shopPane = new Pane();
        shopPane.setPrefSize(450, WINDOW_HEIGHT);
        shopPane.setTranslateX(OCEAN_WIDTH);
        shopPane.setBackground(new Background(new BackgroundFill(
            Color.web("#161A22"), CornerRadii.EMPTY, Insets.EMPTY
        )));

        coinsLabel = new Label();
        coinsLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        coinsLabel.setTextFill(Color.web("#FFD746"));
        coinsLabel.setTranslateX(16);
        coinsLabel.setTranslateY(14);

        subStatsLabel = new Label();
        subStatsLabel.setFont(Font.font("System", 12));
        subStatsLabel.setTextFill(Color.web("#B4D7F0"));
        subStatsLabel.setTranslateX(16);
        subStatsLabel.setTranslateY(46);

        depthBtn = createUpgradeButton();
        sinkerBtn = createUpgradeButton();
        reelBtn = createUpgradeButton();
        hookBtn = createUpgradeButton();

        marketBtn = createUpgradeButton();
        lureBtn = createUpgradeButton();
        yankBtn = createUpgradeButton();
        frenzyBtn = createUpgradeButton();

        crabPotBtn = createUpgradeButton();
        autoWinchBtn = createUpgradeButton();
        prestigeBtn = createUpgradeButton();

        wireUpgradeActions();

        VBox rodBox = new VBox(8, depthBtn, sinkerBtn, reelBtn, hookBtn);
        rodBox.setPadding(new Insets(12));
        Tab rodTab = new Tab("Rod & Boat", rodBox);
        rodTab.setClosable(false);

        VBox marketBox = new VBox(8, marketBtn, lureBtn, yankBtn, frenzyBtn);
        marketBox.setPadding(new Insets(12));
        Tab marketTab = new Tab("Tuna Market", marketBox);
        marketTab.setClosable(false);

        VBox townBox = new VBox(8, crabPotBtn, autoWinchBtn, prestigeBtn);
        townBox.setPadding(new Insets(12));
        Tab townTab = new Tab("Town & Prestige", townBox);
        townTab.setClosable(false);

        TabPane tabPane = new TabPane(rodTab, marketTab, townTab);
        tabPane.setPrefSize(420, 575);
        tabPane.setTranslateX(15);
        tabPane.setTranslateY(78);

        shopPane.getChildren().addAll(coinsLabel, subStatsLabel, tabPane);
        FXGL.getGameScene().addUINode(shopPane);
        refreshShopUI();
    }

    @Override
    protected void onUpdate(double tpf) {
        double prevCoins = state.coins;
        boolean wasFrenzy = state.isFrenzyActive();

        state.update(tpf);

        if (state.coins > prevCoins && state.phase == GameState.Phase.DROPPING && state.currentDepth < 2.0) {
            double gained = state.coins - prevCoins;
            showPopup("+$" + GameState.format(gained), 210, 115, Color.web("#FFE86E"));
        }
        if (!wasFrenzy && state.isFrenzyActive()) {
            showPopup("TUNA FRENZY! 3x VALUE!", 185, 220, Color.web("#6EFFA0"));
        }

        updateOceanVisuals();
        refreshShopUI();
    }

    private void updateOceanVisuals() {
        double hookWorldY = SURFACE_Y + (state.currentDepth * PIXELS_PER_METER);
        double cameraY = Math.max(0, hookWorldY - (WINDOW_HEIGHT * 0.55));

        double depthRatio = Math.min(1.0, state.currentDepth / 500.0);
        Color topColor = state.isFrenzyActive()
            ? Color.web("#FFAF2D")
            : blend(Color.web("#00AFD7"), Color.web("#08122D"), depthRatio);
        Color botColor = blend(Color.web("#0C508C"), Color.web("#030612"), depthRatio);

        waterRect.setFill(new LinearGradient(
            0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, topColor), new Stop(1, botColor)
        ));

        double screenSurfaceY = SURFACE_Y - cameraY;
        boolean showSurface = screenSurfaceY > -60;
        skyRect.setVisible(showSurface);
        pierRect.setVisible(showSurface);
        shackRed.setVisible(showSurface);
        shackYellow.setVisible(showSurface);
        boatHull.setVisible(showSurface);

        if (showSurface) {
            skyRect.setHeight(Math.max(0, screenSurfaceY));
            pierRect.setTranslateX(0);
            pierRect.setTranslateY(screenSurfaceY - 12);

            shackRed.setTranslateX(18);
            shackRed.setTranslateY(screenSurfaceY - 52);

            shackYellow.setTranslateX(72);
            shackYellow.setTranslateY(screenSurfaceY - 42);

            double boatX = (OCEAN_WIDTH / 2.0) + 20;
            boatHull.setTranslateX(boatX - 45);
            boatHull.setTranslateY(screenSurfaceY - 22);
        }

        double hookX = (OCEAN_WIDTH / 2.0) + 20;
        double hookScreenY = hookWorldY - cameraY;
        double lineStartY = Math.max(0, screenSurfaceY - 10);

        fishingLine.setStartX(hookX);
        fishingLine.setStartY(lineStartY);
        fishingLine.setEndX(hookX);
        fishingLine.setEndY(hookScreenY);
        fishingLine.setStroke(state.holdingMouse ? Color.ORANGE : Color.WHITE);

        hookCircle.setCenterX(hookX);
        hookCircle.setCenterY(hookScreenY);

        if (state.phase == GameState.Phase.BITE_WINDOW) {
            double ratio = state.biteTimer / state.BITE_WINDOW;
            double radius = 14 + ratio * 56;
            yankRing.setRadius(radius);
            yankRing.setCenterX(hookX);
            yankRing.setCenterY(hookScreenY);
            yankRing.setVisible(true);

            yankLabel.setTranslateX(hookX - 28);
            yankLabel.setTranslateY(hookScreenY - radius - 18);
            yankLabel.setVisible(true);
        } else {
            yankRing.setVisible(false);
            yankLabel.setVisible(false);
        }

        double frenzyRatio = state.isFrenzyActive()
            ? (state.frenzyTimeLeft / 15.0)
            : (state.frenzyCharge / 100.0);
        frenzyFill.setWidth(Math.max(0, Math.min(220, 220 * frenzyRatio)));
        frenzyFill.setFill(state.isFrenzyActive() ? Color.web("#FFBE28") : Color.web("#3CD2FF"));
        frenzyLabel.setText(state.isFrenzyActive()
            ? String.format("TUNA FRENZY! %.1fs", state.frenzyTimeLeft)
            : String.format("Tuna Frenzy: %.0f%%", state.frenzyCharge));

        depthLabel.setText(String.format("Depth: %.1fm / %.0fm", state.currentDepth, state.getMaxDepth()));
    }

    private void showPopup(String text, double x, double y, Color color) {
        Label popup = new Label(text);
        popup.setTextFill(color);
        popup.setFont(Font.font("System", FontWeight.BOLD, 15));
        popup.setTranslateX(x);
        popup.setTranslateY(y);
        FXGL.getGameScene().addUINode(popup);

        FXGL.getGameTimer().runAtInterval(() -> {
            popup.setTranslateY(popup.getTranslateY() - 1.2);
            popup.setOpacity(Math.max(0, popup.getOpacity() - 0.03));
        }, Duration.millis(25));

        FXGL.getGameTimer().runOnceAfter(() -> FXGL.getGameScene().removeUINode(popup), Duration.seconds(0.85));
    }

    private Button createUpgradeButton() {
        Button btn = new Button();
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(68);
        btn.setFont(Font.font("System", FontWeight.BOLD, 12));
        btn.setStyle("-fx-background-color: #2A3242; -fx-text-fill: white; -fx-alignment: CENTER_LEFT;");
        return btn;
    }

    private void wireUpgradeActions() {
        depthBtn.setOnAction(e -> { if (state.coins >= state.getDepthCost()) { state.coins -= state.getDepthCost(); state.depthLvl++; } });
        sinkerBtn.setOnAction(e -> { if (state.coins >= state.getSinkerCost()) { state.coins -= state.getSinkerCost(); state.sinkerLvl++; } });
        reelBtn.setOnAction(e -> { if (state.coins >= state.getReelCost()) { state.coins -= state.getReelCost(); state.reelLvl++; } });
        hookBtn.setOnAction(e -> { if (state.coins >= state.getHookCost()) { state.coins -= state.getHookCost(); state.hookLvl++; } });

        marketBtn.setOnAction(e -> { if (state.coins >= state.getMarketCost()) { state.coins -= state.getMarketCost(); state.marketLvl++; } });
        lureBtn.setOnAction(e -> { if (state.coins >= state.getLureCost()) { state.coins -= state.getLureCost(); state.lureLvl++; } });
        yankBtn.setOnAction(e -> { if (state.coins >= state.getYankCost()) { state.coins -= state.getYankCost(); state.yankLvl++; } });
        frenzyBtn.setOnAction(e -> { if (state.coins >= state.getFrenzyCost()) { state.coins -= state.getFrenzyCost(); state.frenzyBoostLvl++; } });

        crabPotBtn.setOnAction(e -> { if (state.scrap >= state.getCrabPotCost()) { state.scrap -= state.getCrabPotCost(); state.crabPotLvl++; } });
        autoWinchBtn.setOnAction(e -> { if (state.scrap >= state.getAutoWinchCost()) { state.scrap -= state.getAutoWinchCost(); state.autoWinchLvl++; } });
        prestigeBtn.setOnAction(e -> state.prestigeReset());
    }

    private void refreshShopUI() {
        coinsLabel.setText("Tuna Coins: $" + GameState.format(state.coins));
        subStatsLabel.setText(String.format("Scrap: %d  |  Golden Tokens: %d (+%d%%)  |  Hooks: %d",
            state.scrap, state.goldenTokens, state.goldenTokens * 25, state.getHookCapacity()));

        updateCoinBtn(depthBtn, "Reinforced Spool (+20m Depth)", state.depthLvl, state.getDepthCost());
        updateCoinBtn(sinkerBtn, "Lead Sinker (+9m/s Drop)", state.sinkerLvl, state.getSinkerCost());
        updateCoinBtn(reelBtn, "Turbo Reel (+8m/s Reel)", state.reelLvl, state.getReelCost());
        updateCoinBtn(hookBtn, "Multi-Hook Rig (+1 Fish/Drop)", state.hookLvl, state.getHookCost());

        updateCoinBtn(marketBtn, "Tuna Market (+18% Fish Price)", state.marketLvl, state.getMarketCost());
        updateCoinBtn(lureBtn, "Golden Lure (+2.5% Golden Chance)", state.lureLvl, state.getLureCost());
        updateCoinBtn(yankBtn, "Power Yank Tuner (+0.35x Yank)", state.yankLvl, state.getYankCost());
        updateCoinBtn(frenzyBtn, "Frenzy Bell (+15% Frenzy Charge)", state.frenzyBoostLvl, state.getFrenzyCost());

        updateScrapBtn(crabPotBtn, "Town Crab Pots (Passive $/3s)", state.crabPotLvl, state.getCrabPotCost());
        updateScrapBtn(autoWinchBtn, "Auto-Winch (+40% Idle Speed)", state.autoWinchLvl, state.getAutoWinchCost());

        int pending = state.getPendingTokens();
        prestigeBtn.setText(String.format("Expand Tuna Town (Prestige)\nReset for +%d Golden Tokens", pending));
        prestigeBtn.setDisable(pending <= 0);
    }

    private void updateCoinBtn(Button btn, String title, int lvl, double cost) {
        btn.setText(String.format("%s [Lv.%d]\nCost: $%s", title, lvl, GameState.format(cost)));
        btn.setDisable(state.coins < cost);
    }

    private void updateScrapBtn(Button btn, String title, int lvl, int cost) {
        btn.setText(String.format("%s [Lv.%d]\nCost: %d Scrap", title, lvl, cost));
        btn.setDisable(state.scrap < cost);
    }

    private Color blend(Color a, Color b, double t) {
        return Color.color(
            a.getRed() + (b.getRed() - a.getRed()) * t,
            a.getGreen() + (b.getGreen() - a.getGreen()) * t,
            a.getBlue() + (b.getBlue() - a.getBlue()) * t
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}
```