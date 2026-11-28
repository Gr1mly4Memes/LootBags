package mal.lootbags.util;

import com.mojang.serialization.Codec;
import mal.lootbags.LootBags;
import net.minecraft.world.item.Item;

public enum LootBagType {
    COMMON("common_loot_bag", 0, true, false, 0.40, 0, 5),
    UNCOMMON("uncommon_loot_bag", 1, true, false, 0.10, 0, 3),
    RARE("rare_loot_bag", 2, true, false, 0.025, 0, 2),
    EPIC("epic_loot_bag", 3, true, false, 0.00625, 0, 2),
    LEGENDARY("legendary_loot_bag", 4, true, false, 0.0015625, 0, 1),
    PATIENT("patient_loot_bag", 5, true, false, 0.000390625, 0, 1),
    ARTIFICIAL("artificial_loot_bag", 6, false, true, 0.0, 0, 0),
    BACON("bacon_loot_bag", 0, true, false, 0.40, 0, 10);

    public static final int AMOUNT_TO_NEXT_RARITY = 4;
    public static final Codec<LootBagType> CODEC = Codec.STRING.xmap(LootBagType::valueOf, LootBagType::name);

    public final String itemId;
    public final int rarity;
    public final boolean droppable;
    public final boolean creativeOnly;
    public final double dropChance;
    public final int dropAmountMin;
    public final int dropAmountMax;

    LootBagType(String itemId, int rarity, boolean droppable, boolean creativeOnly, double dropChance, int dropAmountMin, int dropAmountMax) {
        this.itemId = itemId;
        this.rarity = rarity;
        this.droppable = droppable;
        this.creativeOnly = creativeOnly;
        this.dropChance = dropChance;
        this.dropAmountMin = dropAmountMin;
        this.dropAmountMax = dropAmountMax;
    }

    public LootGenerator lootGenerator() {
        return new LootGenerator(this);
    }

    public Item asItem() {
        return switch (this) {
            case COMMON -> LootBags.COMMON_LOOT_BAG;
            case UNCOMMON -> LootBags.UNCOMMON_LOOT_BAG;
            case RARE -> LootBags.RARE_LOOT_BAG;
            case EPIC -> LootBags.EPIC_LOOT_BAG;
            case LEGENDARY -> LootBags.LEGENDARY_LOOT_BAG;
            case PATIENT -> LootBags.PATIENT_LOOT_BAG;
            case ARTIFICIAL -> LootBags.ARTIFICIAL_LOOT_BAG;
            case BACON -> LootBags.BACON_LOOT_BAG;
        };
    }

    public float amountFactorEquivalentTo(LootBagType other) {
        return (float) Math.pow(AMOUNT_TO_NEXT_RARITY, this.rarity - other.rarity);
    }

    public static LootBagType fromItem(Item item) {
        for (LootBagType type : values()) {
            if (type.asItem() == item) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid loot bag item: " + item);
    }
}
