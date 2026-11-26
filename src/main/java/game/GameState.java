package game;

/** Owns Tuna Town's game loop, upgrade values, and currencies. */
public class GameState {

    public enum Phase {
        DROPPING,
        BITE_WINDOW,
        REELING
    }

    public static final double BITE_WINDOW_SECONDS = 0.70;
    public static final double FRENZY_DURATION_SECONDS = 15.0;

    // Currencies
    public double coins;
    public double lifetimeCoins;
    public int scrap;
    public int goldenTokens;

    // Upgrade levels
    public int depthLvl;
    public int sinkerLvl;
    public int reelLvl;
    public int hookLvl;
    public int marketLvl;
    public int lureLvl;
    public int yankLvl;
    public int frenzyBoostLvl;
    public int crabPotLvl;
    public int autoWinchLvl;

    // Hook and frenzy state
    public Phase phase = Phase.DROPPING;
    public double currentDepth;
    public double biteTimer;
    public boolean holdingMouse;
    public boolean powerYankSuccess;
    public double frenzyCharge;
    public double frenzyTimeLeft;

    // Current haul and last delivery (for the UI popup)
    public double haulCoins;
    public int haulScrap;
    public int haulCount;
    public String bestCatchName = "";
    public double lastDeliveryCoins;
    public int lastDeliveryScrap;
    public String lastDeliveryBestCatchName = "";
    public boolean deliveredThisUpdate;

    private final FishFactory fishFactory = new FishFactory();

    public double getMaxDepth() { return 35.0 + depthLvl * 20.0; }
    public double getDropSpeed() { return 28.0 + sinkerLvl * 9.0; }
    public double getReelSpeed() { return 24.0 + reelLvl * 8.0; }
    public int getHookCapacity() { return 1 + hookLvl; }

    public double getGlobalMultiplier() {
        double marketMultiplier = 1.0 + marketLvl * 0.18;
        double tokenMultiplier = 1.0 + goldenTokens * 0.25;
        double frenzyMultiplier = isFrenzyActive() ? 3.0 : 1.0;
        return marketMultiplier * tokenMultiplier * frenzyMultiplier;
    }

    public double getGoldenChance() { return 3.0 + lureLvl * 2.5; }
    public double getPowerYankMult() { return 2.0 + yankLvl * 0.35; }
    public boolean isFrenzyActive() { return frenzyTimeLeft > 0; }

    public double getDepthCost() { return cost(45, 1.22, depthLvl); }
    public double getSinkerCost() { return cost(30, 1.16, sinkerLvl); }
    public double getReelCost() { return cost(35, 1.16, reelLvl); }
    public double getHookCost() { return cost(450, 2.40, hookLvl); }
    public double getMarketCost() { return cost(90, 1.18, marketLvl); }
    public double getLureCost() { return cost(200, 1.24, lureLvl); }
    public double getYankCost() { return cost(250, 1.28, yankLvl); }
    public double getFrenzyCost() { return cost(320, 1.25, frenzyBoostLvl); }
    public int getCrabPotCost() { return (int) cost(5, 1.25, crabPotLvl); }
    public int getAutoWinchCost() { return (int) cost(20, 2.50, autoWinchLvl); }

    public int getPendingTokens() {
        int totalEarned = (int) Math.floor(Math.sqrt(lifetimeCoins / 100_000.0));
        return Math.max(0, totalEarned - goldenTokens);
    }

    public void update(double deltaSeconds) {
        deliveredThisUpdate = false;
        if (frenzyTimeLeft > 0) {
            frenzyTimeLeft = Math.max(0, frenzyTimeLeft - deltaSeconds);
        }

        double speedMultiplier = getSpeedMultiplier();
        switch (phase) {
            case DROPPING -> updateDropping(deltaSeconds, speedMultiplier);
            case BITE_WINDOW -> updateBiteWindow(deltaSeconds);
            case REELING -> updateReeling(deltaSeconds, speedMultiplier);
        }
    }

    public boolean attemptPowerYank() {
        if (phase != Phase.BITE_WINDOW) {
            return false;
        }
        powerYankSuccess = true;
        catchFish(true);
        phase = Phase.REELING;
        return true;
    }

    public double collectCrabPotPayout() {
        if (crabPotLvl <= 0) {
            return 0;
        }
        double payout = Math.round((15.0 + getMaxDepth() * 0.8) * crabPotLvl * getGlobalMultiplier());
        coins += payout;
        lifetimeCoins += payout;
        return payout;
    }

    public void prestigeReset() {
        int earned = getPendingTokens();
        if (earned <= 0) {
            return;
        }
        goldenTokens += earned;
        coins = 0;
        lifetimeCoins = 0;
        scrap = 0;
        depthLvl = sinkerLvl = reelLvl = hookLvl = 0;
        marketLvl = lureLvl = yankLvl = frenzyBoostLvl = 0;
        crabPotLvl = autoWinchLvl = 0;
        currentDepth = 0;
        biteTimer = 0;
        frenzyCharge = 0;
        frenzyTimeLeft = 0;
        holdingMouse = false;
        powerYankSuccess = false;
        haulCoins = 0;
        haulScrap = 0;
        haulCount = 0;
        bestCatchName = "";
        lastDeliveryCoins = 0;
        lastDeliveryScrap = 0;
        lastDeliveryBestCatchName = "";
        deliveredThisUpdate = false;
        phase = Phase.DROPPING;
    }

    public static String format(double value) {
        if (value < 1_000) return String.format("%.0f", value);
        if (value < 1_000_000) return String.format("%.2fK", value / 1_000.0);
        if (value < 1_000_000_000) return String.format("%.2fM", value / 1_000_000.0);
        if (value < 1_000_000_000_000.0) return String.format("%.2fB", value / 1_000_000_000.0);
        return String.format("%.2fT", value / 1_000_000_000_000.0);
    }

    private static double cost(double baseCost, double growth, int level) {
        return Math.floor(baseCost * Math.pow(growth, level));
    }

    private double getSpeedMultiplier() {
        double speedMultiplier = holdingMouse ? 2.5 : 1.0 + autoWinchLvl * 0.4;
        return isFrenzyActive() ? speedMultiplier * 1.8 : speedMultiplier;
    }

    private void updateDropping(double deltaSeconds, double speedMultiplier) {
        currentDepth += getDropSpeed() * speedMultiplier * deltaSeconds;
        if (currentDepth >= getMaxDepth()) {
            currentDepth = getMaxDepth();
            phase = Phase.BITE_WINDOW;
            biteTimer = BITE_WINDOW_SECONDS;
            powerYankSuccess = false;
        }
    }

    private void updateBiteWindow(double deltaSeconds) {
        biteTimer -= deltaSeconds;
        if (biteTimer <= 0) {
            catchFish(false);
            phase = Phase.REELING;
        }
    }

    private void updateReeling(double deltaSeconds, double speedMultiplier) {
        double yankSpeedMultiplier = powerYankSuccess ? 1.5 : 1.0;
        currentDepth -= getReelSpeed() * speedMultiplier * yankSpeedMultiplier * deltaSeconds;
        if (currentDepth <= 0) {
            currentDepth = 0;
            deliverToTown();
            phase = Phase.DROPPING;
        }
    }

    private void catchFish(boolean yanked) {
        haulCoins = 0;
        haulScrap = 0;
        haulCount = getHookCapacity();
        bestCatchName = "";
        double bestValue = -1;
        double yankMultiplier = yanked ? getPowerYankMult() : 1.0;

        for (int i = 0; i < haulCount; i++) {
            FishFactory.CatchResult catchResult = fishFactory.rollCatch(
                currentDepth, getGoldenChance(), getGlobalMultiplier() * yankMultiplier
            );
            haulCoins += catchResult.coins;
            haulScrap += catchResult.scrap;
            if (catchResult.coins > bestValue) {
                bestValue = catchResult.coins;
                bestCatchName = catchResult.displayName;
            }
        }

        if (!isFrenzyActive()) {
            double frenzyGain = (yanked ? 18.0 : 10.0) * (1.0 + frenzyBoostLvl * 0.15);
            frenzyCharge += frenzyGain;
            if (frenzyCharge >= 100.0) {
                frenzyCharge = 0;
                frenzyTimeLeft = FRENZY_DURATION_SECONDS;
            }
        }
    }

    private void deliverToTown() {
        lastDeliveryCoins = haulCoins;
        lastDeliveryScrap = haulScrap;
        lastDeliveryBestCatchName = bestCatchName;
        deliveredThisUpdate = true;
        coins += haulCoins;
        lifetimeCoins += haulCoins;
        scrap += haulScrap;
        haulCoins = 0;
        haulScrap = 0;
        haulCount = 0;
    }
}
