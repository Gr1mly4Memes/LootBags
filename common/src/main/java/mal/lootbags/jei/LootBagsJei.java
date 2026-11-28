package mal.lootbags.jei;

import mal.lootbags.platform.Services;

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
