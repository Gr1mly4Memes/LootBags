package gr1mly4memes.lootbags.jei;

import gr1mly4memes.lootbags.platform.Services;

public final class LootBagsJei {
    private LootBagsJei() {
    }

    public static void onWorldJoin() {
        if (!Services.PLATFORM.isModLoaded("jei")) {
            return;
        }
        LootBagsJeiPlugin.onWorldJoin();
    }
}
