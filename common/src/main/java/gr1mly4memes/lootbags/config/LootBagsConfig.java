package gr1mly4memes.lootbags.config;

public final class LootBagsConfig {
    public static boolean dropsEnabled = true;
    public static double dropChanceMultiplier = 1.0;

    private LootBagsConfig() {
    }

    public static double effectiveDropChance(double baseChance) {
        return dropsEnabled ? baseChance * dropChanceMultiplier : 0.0;
    }
}
