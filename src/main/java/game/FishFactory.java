package game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Rolls the catch made at the bottom of each fishing trip. */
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

        for (FishType fish : FISH_POOL) {
            if (depthMeters >= fish.minDepth) {
                available.add(fish);
                totalWeight += fish.weight;
            }
        }

        int roll = rng.nextInt(totalWeight);
        FishType chosen = available.get(0);
        int accumulatedWeight = 0;
        for (FishType fish : available) {
            accumulatedWeight += fish.weight;
            if (roll < accumulatedWeight) {
                chosen = fish;
                break;
            }
        }

        boolean golden = rng.nextDouble() * 100.0 < goldenChancePct;
        double sizeVariance = 0.85 + rng.nextDouble() * 0.35;
        double goldenMultiplier = golden ? 4.0 : 1.0;
        double finalCoins = Math.round(chosen.baseValue * sizeVariance * goldenMultiplier * multiplier);
        int finalScrap = chosen.scrapYield + (golden ? 2 : 0);
        String displayName = (golden ? "Golden " : "") + chosen.name;

        return new CatchResult(displayName, finalCoins, finalScrap, golden);
    }
}
