package gr1mly4memes.lootbags;

import gr1mly4memes.lootbags.client.BagOpenerScreen;
import gr1mly4memes.lootbags.client.BagStorageScreen;
import gr1mly4memes.lootbags.client.LootRecyclerScreen;
import gr1mly4memes.lootbags.jei.LootBagsJei;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.gui.screens.MenuScreens;

public class LootBagsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.register(LootBags.BAG_STORAGE_MENU, BagStorageScreen::new);
        MenuScreens.register(LootBags.BAG_OPENER_MENU, BagOpenerScreen::new);
        MenuScreens.register(LootBags.LOOT_RECYCLER_MENU, LootRecyclerScreen::new);
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> LootBagsJei.onWorldJoin());
    }
}
