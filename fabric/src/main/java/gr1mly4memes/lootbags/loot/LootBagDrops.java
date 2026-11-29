package gr1mly4memes.lootbags.loot;

import gr1mly4memes.lootbags.config.LootBagsConfig;
import gr1mly4memes.lootbags.util.LootBagType;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.List;

public final class LootBagDrops {
    private LootBagDrops() {
    }

    public static void onModifyDrops(Holder<LootTable> holder, LootContext context, List<ItemStack> drops) {
        boolean isEntityLoot = holder.unwrapKey()
                .map(key -> key.identifier().getPath().startsWith("entities/"))
                .orElse(false);
        if (!isEntityLoot) {
            return;
        }
        RandomSource random = context.getRandom();
        for (LootBagType type : LootBagType.values()) {
            double chance = LootBagsConfig.effectiveDropChance(type.dropChance);
            if (chance <= 0.0) {
                continue;
            }
            if (random.nextFloat() < chance) {
                int count = Mth.randomBetweenInclusive(random, type.dropAmountMin, type.dropAmountMax);
                if (count > 0) {
                    drops.add(new ItemStack(type.asItem(), count));
                }
            }
        }
    }
}
