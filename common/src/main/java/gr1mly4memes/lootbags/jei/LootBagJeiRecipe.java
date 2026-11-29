package gr1mly4memes.lootbags.jei;

import gr1mly4memes.lootbags.util.LootBagType;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class LootBagJeiRecipe {
    private final LootBagType type;
    private final List<ItemStack> drops;

    public LootBagJeiRecipe(LootBagType type, List<ItemStack> drops) {
        this.type = type;
        this.drops = drops;
    }

    public LootBagType getType() {
        return type;
    }

    public List<ItemStack> getDrops() {
        return drops;
    }
}
