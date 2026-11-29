package gr1mly4memes.lootbags;

import gr1mly4memes.lootbags.block.BagOpenerBlock;
import gr1mly4memes.lootbags.block.BagStorageBlock;
import gr1mly4memes.lootbags.block.LootRecyclerBlock;
import gr1mly4memes.lootbags.block.entity.BagOpenerBlockEntity;
import gr1mly4memes.lootbags.block.entity.BagStorageBlockEntity;
import gr1mly4memes.lootbags.block.entity.LootRecyclerBlockEntity;
import gr1mly4memes.lootbags.item.LootBagItem;
import gr1mly4memes.lootbags.menu.BagOpenerMenu;
import gr1mly4memes.lootbags.menu.BagStorageMenu;
import gr1mly4memes.lootbags.menu.LootRecyclerMenu;
import gr1mly4memes.lootbags.platform.Services;
import gr1mly4memes.lootbags.util.LootBagType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.Set;

public class LootBags {
    // NOTE: these stay null until a loader registers them. Constructing
    // registry objects touches the vanilla registries, which are already
    // frozen by the time NeoForge constructs mods. Each loader entrypoint
    // builds them at registration time.
    public static LootBagItem COMMON_LOOT_BAG;
    public static LootBagItem UNCOMMON_LOOT_BAG;
    public static LootBagItem RARE_LOOT_BAG;
    public static LootBagItem EPIC_LOOT_BAG;
    public static LootBagItem LEGENDARY_LOOT_BAG;
    public static LootBagItem PATIENT_LOOT_BAG;
    public static LootBagItem ARTIFICIAL_LOOT_BAG;
    public static LootBagItem BACON_LOOT_BAG;
    public static LootBagItem WORN_OUT_LOOT_BAG;
    public static LootBagItem SOARYN_LOOT_BAG;
    public static LootBagItem WYLD_LOOT_BAG;
    public static LootBagItem BAT_LOOT_BAG;
    public static LootBagItem DARKOSTO_LOOT_BAG;
    public static LootBagItem WAFFLE_LOOT_BAG;

    public static Block BAG_STORAGE_BLOCK;
    public static Block BAG_OPENER_BLOCK;
    public static Block LOOT_RECYCLER_BLOCK;

    public static BlockEntityType<BagStorageBlockEntity> BAG_STORAGE_BLOCK_ENTITY;
    public static BlockEntityType<BagOpenerBlockEntity> BAG_OPENER_BLOCK_ENTITY;
    public static BlockEntityType<LootRecyclerBlockEntity> LOOT_RECYCLER_BLOCK_ENTITY;

    public static MenuType<BagStorageMenu> BAG_STORAGE_MENU;
    public static MenuType<BagOpenerMenu> BAG_OPENER_MENU;
    public static MenuType<LootRecyclerMenu> LOOT_RECYCLER_MENU;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID, path);
    }

    public static void init() {
        Constants.LOG.info("Hello from Common init on {}!", Services.PLATFORM.getPlatformName());
    }

    public static LootBagItem createLootBagItem(LootBagType type) {
        Rarity rarity = switch (type.rarity) {
            case 0 -> Rarity.COMMON;
            case 1 -> Rarity.UNCOMMON;
            case 2 -> Rarity.RARE;
            default -> Rarity.EPIC;
        };
        return new LootBagItem(type, new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, id(type.itemId)))
                .rarity(rarity).stacksTo(16));
    }

    public static Block createBagStorageBlock() {
        return new BagStorageBlock(BlockBehaviour.Properties.of()
                .setId(ResourceKey.create(Registries.BLOCK, id("bag_storage")))
                .strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    }

    public static Block createBagOpenerBlock() {
        return new BagOpenerBlock(BlockBehaviour.Properties.of()
                .setId(ResourceKey.create(Registries.BLOCK, id("bag_opener")))
                .strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    }

    public static Block createLootRecyclerBlock() {
        return new LootRecyclerBlock(BlockBehaviour.Properties.of()
                .setId(ResourceKey.create(Registries.BLOCK, id("loot_recycler")))
                .strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    }

    public static BlockEntityType<BagStorageBlockEntity> createBagStorageBlockEntityType() {
        return new BlockEntityType<>(BagStorageBlockEntity::new, Set.of(BAG_STORAGE_BLOCK));
    }

    public static BlockEntityType<BagOpenerBlockEntity> createBagOpenerBlockEntityType() {
        return new BlockEntityType<>(BagOpenerBlockEntity::new, Set.of(BAG_OPENER_BLOCK));
    }

    public static BlockEntityType<LootRecyclerBlockEntity> createLootRecyclerBlockEntityType() {
        return new BlockEntityType<>(LootRecyclerBlockEntity::new, Set.of(LOOT_RECYCLER_BLOCK));
    }

    /** Fabric path: registries are still open during ModInitializer. */
    public static void registerItems() {
        COMMON_LOOT_BAG = Registry.register(BuiltInRegistries.ITEM, id(LootBagType.COMMON.itemId), createLootBagItem(LootBagType.COMMON));
        UNCOMMON_LOOT_BAG = Registry.register(BuiltInRegistries.ITEM, id(LootBagType.UNCOMMON.itemId), createLootBagItem(LootBagType.UNCOMMON));
        RARE_LOOT_BAG = Registry.register(BuiltInRegistries.ITEM, id(LootBagType.RARE.itemId), createLootBagItem(LootBagType.RARE));
        EPIC_LOOT_BAG = Registry.register(BuiltInRegistries.ITEM, id(LootBagType.EPIC.itemId), createLootBagItem(LootBagType.EPIC));
        LEGENDARY_LOOT_BAG = Registry.register(BuiltInRegistries.ITEM, id(LootBagType.LEGENDARY.itemId), createLootBagItem(LootBagType.LEGENDARY));
        PATIENT_LOOT_BAG = Registry.register(BuiltInRegistries.ITEM, id(LootBagType.PATIENT.itemId), createLootBagItem(LootBagType.PATIENT));
        ARTIFICIAL_LOOT_BAG = Registry.register(BuiltInRegistries.ITEM, id(LootBagType.ARTIFICIAL.itemId), createLootBagItem(LootBagType.ARTIFICIAL));
        BACON_LOOT_BAG = Registry.register(BuiltInRegistries.ITEM, id(LootBagType.BACON.itemId), createLootBagItem(LootBagType.BACON));
        WORN_OUT_LOOT_BAG = Registry.register(BuiltInRegistries.ITEM, id(LootBagType.WORN_OUT.itemId), createLootBagItem(LootBagType.WORN_OUT));
        SOARYN_LOOT_BAG = Registry.register(BuiltInRegistries.ITEM, id(LootBagType.SOARYN.itemId), createLootBagItem(LootBagType.SOARYN));
        WYLD_LOOT_BAG = Registry.register(BuiltInRegistries.ITEM, id(LootBagType.WYLD.itemId), createLootBagItem(LootBagType.WYLD));
        BAT_LOOT_BAG = Registry.register(BuiltInRegistries.ITEM, id(LootBagType.BAT.itemId), createLootBagItem(LootBagType.BAT));
        DARKOSTO_LOOT_BAG = Registry.register(BuiltInRegistries.ITEM, id(LootBagType.DARKOSTO.itemId), createLootBagItem(LootBagType.DARKOSTO));
        WAFFLE_LOOT_BAG = Registry.register(BuiltInRegistries.ITEM, id(LootBagType.WAFFLE.itemId), createLootBagItem(LootBagType.WAFFLE));
    }

    /** Fabric path: registries are still open during ModInitializer. */
    public static void registerBlocks() {
        BAG_STORAGE_BLOCK = Registry.register(BuiltInRegistries.BLOCK, id("bag_storage"), createBagStorageBlock());
        BAG_OPENER_BLOCK = Registry.register(BuiltInRegistries.BLOCK, id("bag_opener"), createBagOpenerBlock());
        LOOT_RECYCLER_BLOCK = Registry.register(BuiltInRegistries.BLOCK, id("loot_recycler"), createLootRecyclerBlock());
    }

    public static BlockItem createBlockItem(Block block, String id) {
        return new BlockItem(block, new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, id(id))));
    }

    /** Fabric path: registries are still open during ModInitializer. */
    public static void registerBlockItems() {
        Registry.register(BuiltInRegistries.ITEM, id("bag_storage"), createBlockItem(BAG_STORAGE_BLOCK, "bag_storage"));
        Registry.register(BuiltInRegistries.ITEM, id("bag_opener"), createBlockItem(BAG_OPENER_BLOCK, "bag_opener"));
        Registry.register(BuiltInRegistries.ITEM, id("loot_recycler"), createBlockItem(LOOT_RECYCLER_BLOCK, "loot_recycler"));
    }

    /** Fabric path: registries are still open during ModInitializer. */
    public static void registerBlockEntities() {
        BAG_STORAGE_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("bag_storage"), createBagStorageBlockEntityType());
        BAG_OPENER_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("bag_opener"), createBagOpenerBlockEntityType());
        LOOT_RECYCLER_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("loot_recycler"), createLootRecyclerBlockEntityType());
    }

}
