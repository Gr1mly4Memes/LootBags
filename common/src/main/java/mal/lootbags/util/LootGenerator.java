package mal.lootbags.util;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    private static List<ResourceKey<LootTable>> lootTables;

    private final LootBagType bagType;

    public LootGenerator(LootBagType bagType) {
        this.bagType = bagType;
    }

    public List<ItemStack> generateLoot(ServerLevel level, LootParams.Builder paramsBuilder) {
        RandomSource random = level.getRandom();
        return switch (bagType) {
            case COMMON -> generateFromTables(level, 0.0F, 50.0F, 1, true, paramsBuilder);
            case UNCOMMON -> generateFromTables(level, 0.0F, 50.0F, 1, true, paramsBuilder);
            case RARE -> generateFromTables(level, 0.0F, 100.0F, 2, false, paramsBuilder);
            case EPIC -> generateFromTables(level, 100.0F, 200.0F, 4, false, paramsBuilder);
            case LEGENDARY -> generateFromTables(level, 200.0F, 400.0F, 8, false, paramsBuilder);
            case PATIENT -> generateFromTables(level, 400.0F, 800.0F, 16, false, paramsBuilder);
            case ARTIFICIAL -> generateFromTables(level, 800.0F, 1024.0F, 32, true, paramsBuilder);
            case BACON -> List.of(new ItemStack(Items.PORKCHOP, random.nextIntBetweenInclusive(1, 8)));
        };
    }

    private static List<ResourceKey<LootTable>> lootTables() {
        if (lootTables == null) {
            Set<ResourceKey<LootTable>> tables = new HashSet<>(BuiltInLootTables.all());
            for (var entry : BuiltInRegistries.ENTITY_TYPE.entrySet()) {
                entry.getValue().getDefaultLootTable().ifPresent(tables::add);
            }
            lootTables = new ArrayList<>(tables);
        }
        return lootTables;
    }

    private List<ItemStack> generateFromTables(ServerLevel level, float luckMin, float luckMax, int tableCount, boolean allowSameTable, LootParams.Builder paramsBuilder) {
        RandomSource random = level.getRandom();
        List<ResourceKey<LootTable>> tables = lootTables();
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
                float luck = luckMin >= luckMax ? luckMax : Mth.randomBetween(random, luckMin, luckMax);
                LootParams params = paramsBuilder.withLuck(luck).create(CONTEXT_SET);
                ObjectArrayList<ItemStack> items = table.getRandomItems(params);
                for (ItemStack stack : items) {
                    if (!stack.isEmpty()) {
                        result.add(stack);
                    }
                }
            }
            attempts++;
        } while (result.isEmpty() && attempts < 100);
        return result;
    }
}
