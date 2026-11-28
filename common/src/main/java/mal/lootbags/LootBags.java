package mal.lootbags;

import com.mojang.serialization.Codec;
import mal.lootbags.block.BagOpenerBlock;
import mal.lootbags.block.BagStorageBlock;
import mal.lootbags.block.LootRecyclerBlock;
import mal.lootbags.block.entity.BagOpenerBlockEntity;
import mal.lootbags.block.entity.BagStorageBlockEntity;
import mal.lootbags.block.entity.LootRecyclerBlockEntity;
import mal.lootbags.item.LootBagItem;
import mal.lootbags.menu.BagOpenerMenu;
import mal.lootbags.menu.BagStorageMenu;
import mal.lootbags.menu.LootRecyclerMenu;
import mal.lootbags.platform.Services;
import mal.lootbags.util.LootBagType;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.MenuType;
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

    public static Block BAG_STORAGE_BLOCK;
    public static Block BAG_OPENER_BLOCK;
    public static Block LOOT_RECYCLER_BLOCK;

    public static BlockEntityType<BagStorageBlockEntity> BAG_STORAGE_BLOCK_ENTITY;
    public static BlockEntityType<BagOpenerBlockEntity> BAG_OPENER_BLOCK_ENTITY;
    public static BlockEntityType<LootRecyclerBlockEntity> LOOT_RECYCLER_BLOCK_ENTITY;

    public static MenuType<BagStorageMenu> BAG_STORAGE_MENU;
    public static MenuType<BagOpenerMenu> BAG_OPENER_MENU;
    public static MenuType<LootRecyclerMenu> LOOT_RECYCLER_MENU;

    public static DataComponentType<Integer> STORED_BAGS;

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
        return new LootBagItem(type, new Item.Properties().rarity(rarity).stacksTo(16));
    }

    public static Block createBagStorageBlock() {
        return new BagStorageBlock(BlockBehaviour.Properties.of().strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    }

    public static Block createBagOpenerBlock() {
        return new BagOpenerBlock(BlockBehaviour.Properties.of().strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    }

    public static Block createLootRecyclerBlock() {
        return new LootRecyclerBlock(BlockBehaviour.Properties.of().strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops());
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

    public static DataComponentType<Integer> createStoredBagsComponent() {
        return DataComponentType.<Integer>builder()
                .persistent(Codec.INT)
                .networkSynchronized(ByteBufCodecs.VAR_INT)
                .build();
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
    }

    /** Fabric path: registries are still open during ModInitializer. */
    public static void registerBlocks() {
        BAG_STORAGE_BLOCK = Registry.register(BuiltInRegistries.BLOCK, id("bag_storage"), createBagStorageBlock());
        BAG_OPENER_BLOCK = Registry.register(BuiltInRegistries.BLOCK, id("bag_opener"), createBagOpenerBlock());
        LOOT_RECYCLER_BLOCK = Registry.register(BuiltInRegistries.BLOCK, id("loot_recycler"), createLootRecyclerBlock());
    }

    /** Fabric path: registries are still open during ModInitializer. */
    public static void registerBlockEntities() {
        BAG_STORAGE_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("bag_storage"), createBagStorageBlockEntityType());
        BAG_OPENER_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("bag_opener"), createBagOpenerBlockEntityType());
        LOOT_RECYCLER_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("loot_recycler"), createLootRecyclerBlockEntityType());
    }

    /** Fabric path: registries are still open during ModInitializer. */
    public static void registerComponents() {
        STORED_BAGS = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("stored_bags"), createStoredBagsComponent());
    }

}
