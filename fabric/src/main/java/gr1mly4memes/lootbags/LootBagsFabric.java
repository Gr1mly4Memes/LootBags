package gr1mly4memes.lootbags;

import gr1mly4memes.lootbags.command.LootBagsCommand;
import gr1mly4memes.lootbags.loot.LootBagDrops;
import gr1mly4memes.lootbags.menu.BagOpenerMenu;
import gr1mly4memes.lootbags.menu.BagStorageMenu;
import gr1mly4memes.lootbags.menu.LootRecyclerMenu;
import gr1mly4memes.lootbags.util.LootBagType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;

public class LootBagsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        LootBags.init();
        LootBags.registerItems();
        LootBags.registerBlocks();
        LootBags.registerBlockItems();
        LootBags.registerBlockEntities();
        registerMenus();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                LootBagsCommand.register(dispatcher));
        LootTableEvents.MODIFY_DROPS.register(LootBagDrops::onModifyDrops);
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output -> {
            for (LootBagType type : LootBagType.values()) {
                if (!type.secret) {
                    output.accept(type.asItem());
                }
            }
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(output -> {
            output.accept(new ItemStack(LootBags.BAG_STORAGE_BLOCK));
            output.accept(new ItemStack(LootBags.BAG_OPENER_BLOCK));
            output.accept(new ItemStack(LootBags.LOOT_RECYCLER_BLOCK));
        });
    }

    private void registerMenus() {
        LootBags.BAG_STORAGE_MENU = Registry.register(BuiltInRegistries.MENU, LootBags.id("bag_storage"),
                new MenuType<>((id, inventory) -> new BagStorageMenu(id, inventory), FeatureFlags.VANILLA_SET));
        LootBags.BAG_OPENER_MENU = Registry.register(BuiltInRegistries.MENU, LootBags.id("bag_opener"),
                new MenuType<>((id, inventory) -> new BagOpenerMenu(id, inventory), FeatureFlags.VANILLA_SET));
        LootBags.LOOT_RECYCLER_MENU = Registry.register(BuiltInRegistries.MENU, LootBags.id("loot_recycler"),
                new MenuType<>((id, inventory) -> new LootRecyclerMenu(id, inventory), FeatureFlags.VANILLA_SET));
    }
}
