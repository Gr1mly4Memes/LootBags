package gr1mly4memes.lootbags;

import gr1mly4memes.lootbags.client.BagOpenerScreen;
import gr1mly4memes.lootbags.client.BagStorageScreen;
import gr1mly4memes.lootbags.client.LootRecyclerScreen;
import gr1mly4memes.lootbags.command.LootBagsCommand;
import gr1mly4memes.lootbags.jei.LootBagsJei;
import gr1mly4memes.lootbags.config.LootBagsConfig;
import gr1mly4memes.lootbags.loot.LootBagModifier;
import gr1mly4memes.lootbags.menu.BagOpenerMenu;
import gr1mly4memes.lootbags.menu.BagStorageMenu;
import gr1mly4memes.lootbags.menu.LootRecyclerMenu;
import gr1mly4memes.lootbags.util.LootBagType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.common.ModConfigSpec;

@Mod(Constants.MOD_ID)
public class LootBagsNeoForge {
    private static final ModConfigSpec.Builder SERVER_BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.BooleanValue DROPS_ENABLED = SERVER_BUILDER.define("dropsEnabled", true);
    private static final ModConfigSpec.DoubleValue DROP_CHANCE_MULTIPLIER = SERVER_BUILDER.defineInRange("dropChanceMultiplier", 1.0, 0.0, 100.0);
    private static final ModConfigSpec SERVER_SPEC = SERVER_BUILDER.build();

    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, Constants.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, Constants.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Constants.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, Constants.MOD_ID);
    private static final DeferredRegister<com.mojang.serialization.MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Constants.MOD_ID);

    static {
        ITEMS.register(LootBagType.COMMON.itemId, () -> LootBags.COMMON_LOOT_BAG = LootBags.createLootBagItem(LootBagType.COMMON));
        ITEMS.register(LootBagType.UNCOMMON.itemId, () -> LootBags.UNCOMMON_LOOT_BAG = LootBags.createLootBagItem(LootBagType.UNCOMMON));
        ITEMS.register(LootBagType.RARE.itemId, () -> LootBags.RARE_LOOT_BAG = LootBags.createLootBagItem(LootBagType.RARE));
        ITEMS.register(LootBagType.EPIC.itemId, () -> LootBags.EPIC_LOOT_BAG = LootBags.createLootBagItem(LootBagType.EPIC));
        ITEMS.register(LootBagType.LEGENDARY.itemId, () -> LootBags.LEGENDARY_LOOT_BAG = LootBags.createLootBagItem(LootBagType.LEGENDARY));
        ITEMS.register(LootBagType.PATIENT.itemId, () -> LootBags.PATIENT_LOOT_BAG = LootBags.createLootBagItem(LootBagType.PATIENT));
        ITEMS.register(LootBagType.ARTIFICIAL.itemId, () -> LootBags.ARTIFICIAL_LOOT_BAG = LootBags.createLootBagItem(LootBagType.ARTIFICIAL));
        ITEMS.register(LootBagType.BACON.itemId, () -> LootBags.BACON_LOOT_BAG = LootBags.createLootBagItem(LootBagType.BACON));
        ITEMS.register(LootBagType.WORN_OUT.itemId, () -> LootBags.WORN_OUT_LOOT_BAG = LootBags.createLootBagItem(LootBagType.WORN_OUT));
        ITEMS.register(LootBagType.SOARYN.itemId, () -> LootBags.SOARYN_LOOT_BAG = LootBags.createLootBagItem(LootBagType.SOARYN));
        ITEMS.register(LootBagType.WYLD.itemId, () -> LootBags.WYLD_LOOT_BAG = LootBags.createLootBagItem(LootBagType.WYLD));
        ITEMS.register(LootBagType.BAT.itemId, () -> LootBags.BAT_LOOT_BAG = LootBags.createLootBagItem(LootBagType.BAT));
        ITEMS.register(LootBagType.DARKOSTO.itemId, () -> LootBags.DARKOSTO_LOOT_BAG = LootBags.createLootBagItem(LootBagType.DARKOSTO));
        ITEMS.register(LootBagType.WAFFLE.itemId, () -> LootBags.WAFFLE_LOOT_BAG = LootBags.createLootBagItem(LootBagType.WAFFLE));
        ITEMS.register("bag_storage", () -> LootBags.createBlockItem(LootBags.BAG_STORAGE_BLOCK, "bag_storage"));
        ITEMS.register("bag_opener", () -> LootBags.createBlockItem(LootBags.BAG_OPENER_BLOCK, "bag_opener"));
        ITEMS.register("loot_recycler", () -> LootBags.createBlockItem(LootBags.LOOT_RECYCLER_BLOCK, "loot_recycler"));

        BLOCKS.register("bag_storage", () -> LootBags.BAG_STORAGE_BLOCK = LootBags.createBagStorageBlock());
        BLOCKS.register("bag_opener", () -> LootBags.BAG_OPENER_BLOCK = LootBags.createBagOpenerBlock());
        BLOCKS.register("loot_recycler", () -> LootBags.LOOT_RECYCLER_BLOCK = LootBags.createLootRecyclerBlock());

        BLOCK_ENTITY_TYPES.register("bag_storage", () -> LootBags.BAG_STORAGE_BLOCK_ENTITY = LootBags.createBagStorageBlockEntityType());
        BLOCK_ENTITY_TYPES.register("bag_opener", () -> LootBags.BAG_OPENER_BLOCK_ENTITY = LootBags.createBagOpenerBlockEntityType());
        BLOCK_ENTITY_TYPES.register("loot_recycler", () -> LootBags.LOOT_RECYCLER_BLOCK_ENTITY = LootBags.createLootRecyclerBlockEntityType());

        MENUS.register("bag_storage", () -> LootBags.BAG_STORAGE_MENU = IMenuTypeExtension.create((id, inventory, data) -> new BagStorageMenu(id, inventory)));
        MENUS.register("bag_opener", () -> LootBags.BAG_OPENER_MENU = IMenuTypeExtension.create((id, inventory, data) -> new BagOpenerMenu(id, inventory)));
        MENUS.register("loot_recycler", () -> LootBags.LOOT_RECYCLER_MENU = IMenuTypeExtension.create((id, inventory, data) -> new LootRecyclerMenu(id, inventory)));

        LOOT_MODIFIERS.register("loot_bag", () -> LootBagModifier.CODEC);
    }

    public LootBagsNeoForge(IEventBus eventBus, net.neoforged.fml.ModContainer context) {
        LootBags.init();
        ITEMS.register(eventBus);
        BLOCKS.register(eventBus);
        BLOCK_ENTITY_TYPES.register(eventBus);
        MENUS.register(eventBus);
        LOOT_MODIFIERS.register(eventBus);
        context.registerConfig(ModConfig.Type.SYNCED, SERVER_SPEC);
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
        eventBus.addListener(this::addCreativeEntries);
        eventBus.addListener(this::onConfigLoad);
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            eventBus.addListener(this::registerScreens);
            NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingIn.class, event -> LootBagsJei.onWorldJoin());
        }
    }

    private void onConfigLoad(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == SERVER_SPEC) {
            applyConfig();
        }
    }

    private void applyConfig() {
        LootBagsConfig.dropsEnabled = DROPS_ENABLED.get();
        LootBagsConfig.dropChanceMultiplier = DROP_CHANCE_MULTIPLIER.get();
    }

    private void registerCommands(RegisterCommandsEvent event) {
        LootBagsCommand.register(event.getDispatcher());
    }

    private void addCreativeEntries(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.INGREDIENTS)) {
            for (LootBagType type : LootBagType.values()) {
                if (!type.secret) {
                    event.accept(type.asItem());
                }
            }
        } else if (event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
            event.accept(new ItemStack(LootBags.BAG_STORAGE_BLOCK));
            event.accept(new ItemStack(LootBags.BAG_OPENER_BLOCK));
            event.accept(new ItemStack(LootBags.LOOT_RECYCLER_BLOCK));
        }
    }

    private void registerScreens(RegisterMenuScreensEvent event) {
        event.register(LootBags.BAG_STORAGE_MENU, BagStorageScreen::new);
        event.register(LootBags.BAG_OPENER_MENU, BagOpenerScreen::new);
        event.register(LootBags.LOOT_RECYCLER_MENU, LootRecyclerScreen::new);
    }
}
