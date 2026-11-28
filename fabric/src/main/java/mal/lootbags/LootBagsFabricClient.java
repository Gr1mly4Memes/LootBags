package mal.lootbags;

import mal.lootbags.client.BagOpenerScreen;
import mal.lootbags.client.BagStorageScreen;
import mal.lootbags.client.LootRecyclerScreen;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

public class LootBagsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.register(LootBags.BAG_STORAGE_MENU, BagStorageScreen::new);
        MenuScreens.register(LootBags.BAG_OPENER_MENU, BagOpenerScreen::new);
        MenuScreens.register(LootBags.LOOT_RECYCLER_MENU, LootRecyclerScreen::new);
    }
}
