package gr1mly4memes.lootbags.jei;

import gr1mly4memes.lootbags.util.LootBagType;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class LootBagJeiSampler {
    private static final int SAMPLES_PER_BAG = 40;
    private static final int MAX_DROPS = 16;

    private LootBagJeiSampler() {
    }

    public static List<ItemStack> sample(LootBagType type) {
        Minecraft minecraft = Minecraft.getInstance();
        MinecraftServer server = minecraft.getSingleplayerServer();
        if (server == null) {
            return List.of();
        }
        ServerLevel level = server.overworld();
        LootParams.Builder params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.ZERO);
        Map<Item, ItemStack> unique = new LinkedHashMap<>();
        for (int i = 0; i < SAMPLES_PER_BAG && unique.size() < MAX_DROPS; i++) {
            for (ItemStack stack : type.lootGenerator().generateLoot(level, params)) {
                if (!stack.isEmpty()) {
                    unique.putIfAbsent(stack.getItem(), stack.copy());
                }
            }
        }
        return new ArrayList<>(unique.values());
    }
}
