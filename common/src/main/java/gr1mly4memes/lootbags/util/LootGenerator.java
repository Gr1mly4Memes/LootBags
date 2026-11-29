package gr1mly4memes.lootbags.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

public class LootGenerator {
    private static final ContextKeySet CONTEXT_SET = new ContextKeySet.Builder()
            .required(LootContextParams.ORIGIN)
            .optional(LootContextParams.THIS_ENTITY)
            .optional(LootContextParams.LAST_DAMAGE_PLAYER)
            .optional(LootContextParams.ATTACKING_ENTITY)
            .optional(LootContextParams.DIRECT_ATTACKING_ENTITY)
            .optional(LootContextParams.TOOL)
            .optional(LootContextParams.BLOCK_STATE)
            .optional(LootContextParams.BLOCK_ENTITY)
            .build();

    private static final Map<HolderLookup.Provider, List<ResourceKey<LootTable>>> LOOT_TABLE_CACHE = new HashMap<>();

    private final LootBagType bagType;

    public LootGenerator(LootBagType bagType) {
        this.bagType = bagType;
    }

    public List<ItemStack> generateLoot(ServerLevel level, LootParams.Builder paramsBuilder) {
        RandomSource random = level.getRandom();
        return switch (bagType) {
            case COMMON -> generateFromTables(level, 0.0F, 50.0F, 1, 1, true, true, paramsBuilder);
            case UNCOMMON -> generateFromTables(level, 0.0F, 50.0F, 1, 4, true, true, paramsBuilder);
            case RARE -> generateFromTables(level, 0.0F, 100.0F, 2, 4, false, false, paramsBuilder);
            case EPIC -> generateFromTables(level, 100.0F, 200.0F, 4, 8, false, false, paramsBuilder);
            case LEGENDARY -> generateFromTables(level, 200.0F, 400.0F, 8, 16, false, false, paramsBuilder);
            case PATIENT -> generateFromTables(level, 400.0F, 800.0F, 16, 32, false, false, paramsBuilder);
            case ARTIFICIAL -> generateFromTables(level, 800.0F, 1024.0F, 32, 64, true, true, paramsBuilder);
            case BACON -> List.of(new ItemStack(Items.PORKCHOP, random.nextIntBetweenInclusive(1, 8)));
            case WORN_OUT -> {
                List<Item> beds = Items.BED.asList();
                yield List.of(new ItemStack(beds.get(random.nextInt(beds.size()))));
            }
            case SOARYN -> List.of(
                    new ItemStack(Items.CHEST, random.nextIntBetweenInclusive(1, 2)),
                    new ItemStack(Items.STICK),
                    new ItemStack(Items.QUARTZ, 4));
            case WYLD -> List.of(new ItemStack(Items.CHICKEN_SPAWN_EGG));
            case BAT -> List.of(new ItemStack(Items.BAT_SPAWN_EGG));
            case DARKOSTO -> List.of(new ItemStack(Items.CAKE, random.nextIntBetweenInclusive(3, 5)));
            case WAFFLE -> List.of(new ItemStack(Items.CAKE, random.nextIntBetweenInclusive(1, 3)));
        };
    }

    private static List<ResourceKey<LootTable>> lootTables(ServerLevel level) {
        HolderLookup.Provider provider = level.getServer().reloadableRegistries().lookup();
        return LOOT_TABLE_CACHE.computeIfAbsent(provider, p -> {
            Set<ResourceKey<LootTable>> tables = new HashSet<>();
            p.lookup(Registries.LOOT_TABLE).ifPresent(lookup ->
                    lookup.listElements().forEach(holder -> tables.add(holder.key())));
            for (var entry : BuiltInRegistries.ENTITY_TYPE.entrySet()) {
                entry.getValue().getDefaultLootTable().ifPresent(tables::add);
            }
            tables.removeIf(key -> {
                String path = key.identifier().getPath();
                return path.contains("debug") || path.contains("empty");
            });
            return new ArrayList<>(tables);
        });
    }

    private List<ItemStack> generateFromTables(ServerLevel level, float luckMin, float luckMax, int tableCount, int poolCountPerTable, boolean allowSameTable, boolean allowSamePool, LootParams.Builder paramsBuilder) {
        RandomSource random = level.getRandom();
        List<ResourceKey<LootTable>> tables = lootTables(level);
        List<ItemStack> result = new ArrayList<>();
        int attempts = 0;
        do {
            result.clear();
            Set<Integer> tried = new HashSet<>();
            int count = Math.min(tableCount, tables.size());
            for (int i = 0; i < count; i++) {
                int index;
                if (allowSameTable) {
                    index = random.nextInt(tables.size());
                } else {
                    do {
                        index = random.nextInt(tables.size());
                    } while (!tried.add(index));
                }
                ResourceKey<LootTable> key = tables.get(index);
                LootTable table = level.getServer().reloadableRegistries().getLootTable(key);
                if (table.pools.isEmpty()) {
                    continue;
                }
                result.addAll(generateFromPools(luckMin, luckMax, table.pools, poolCountPerTable, allowSamePool, random, paramsBuilder));
            }
            attempts++;
        } while (result.isEmpty() && attempts < 100);
        result.removeIf(ItemStack::isEmpty);
        return result;
    }

    private List<ItemStack> generateFromPools(float luckMin, float luckMax, List<LootPool> pools, int poolCount, boolean allowSamePool, RandomSource random, LootParams.Builder paramsBuilder) {
        List<ItemStack> result = new ArrayList<>();
        Set<Integer> tried = new HashSet<>();
        int attempts = 0;
        do {
            tried.clear();
            int count = Math.min(poolCount, pools.size());
            for (int i = 0; i < count; i++) {
                int poolIndex;
                if (allowSamePool) {
                    poolIndex = random.nextInt(pools.size());
                } else {
                    do {
                        poolIndex = random.nextInt(pools.size());
                    } while (!tried.add(poolIndex));
                }
                float luck = luckMin >= luckMax ? luckMax : Mth.randomBetween(random, luckMin, luckMax);
                LootParams params = paramsBuilder.withLuck(luck).create(CONTEXT_SET);
                LootContext context = new LootContext.Builder(params).create(Optional.empty());
                addRandomItemFromPoolEntries(pools.get(poolIndex).entries, result::add, context);
            }
            attempts++;
        } while (result.isEmpty() && attempts < 100);
        result.removeIf(ItemStack::isEmpty);
        return result;
    }

    private void addRandomItemFromPoolEntries(List<LootPoolEntryContainer> entries, Consumer<ItemStack> output, LootContext context) {
        RandomSource random = context.getRandom();
        List<LootPoolEntry> validEntries = new ArrayList<>();
        int[] totalWeight = {0};
        for (LootPoolEntryContainer container : entries) {
            container.expand(context, entry -> {
                int weight = entry.getWeight(context.getLuck());
                if (weight > 0) {
                    validEntries.add(entry);
                    totalWeight[0] += weight;
                }
            });
        }
        if (totalWeight[0] == 0 || validEntries.isEmpty()) {
            return;
        }
        if (validEntries.size() == 1) {
            validEntries.get(0).createItemStack(output, context);
            return;
        }
        int roll = random.nextInt(totalWeight[0]);
        for (LootPoolEntry entry : validEntries) {
            roll -= entry.getWeight(context.getLuck());
            if (roll < 0) {
                entry.createItemStack(output, context);
                return;
            }
        }
    }
}
