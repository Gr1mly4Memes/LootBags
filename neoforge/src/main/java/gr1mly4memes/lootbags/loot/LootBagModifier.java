package gr1mly4memes.lootbags.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import gr1mly4memes.lootbags.config.LootBagsConfig;
import gr1mly4memes.lootbags.util.LootBagType;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.LootModifier;

import java.util.Optional;

public class LootBagModifier extends LootModifier {
    public static final MapCodec<LootBagModifier> CODEC = RecordCodecBuilder.mapCodec(
            inst -> codecStart(inst).apply(inst, LootBagModifier::new));

    private LootBagModifier(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        Identifier tableId = context.getQueriedLootTableId();
        if (tableId == null || !tableId.getPath().startsWith("entities/")) {
            return generatedLoot;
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
                    generatedLoot.add(new ItemStack(type.asItem(), count));
                }
            }
        }
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends net.neoforged.neoforge.common.loot.IGlobalLootModifier> codec() {
        return CODEC;
    }
}
