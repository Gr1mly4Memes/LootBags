package gr1mly4memes.lootbags.item;

import gr1mly4memes.lootbags.util.LootBagType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class LootBagItem extends Item {
    private final LootBagType type;

    public LootBagItem(LootBagType type, Properties properties) {
        super(properties);
        this.type = type;
    }

    public LootBagType getBagType() {
        return type;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            LootParams.Builder params = new LootParams.Builder(serverLevel)
                    .withParameter(LootContextParams.THIS_ENTITY, player)
                    .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player)
                    .withParameter(LootContextParams.ATTACKING_ENTITY, player)
                    .withParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, player)
                    .withParameter(LootContextParams.ORIGIN, player.getEyePosition())
                    .withParameter(LootContextParams.TOOL, stack);
            List<ItemStack> loot = type.lootGenerator().generateLoot(serverLevel, params);
            Vec3 eye = player.getEyePosition();
            for (ItemStack drop : loot) {
                ItemEntity entity = new ItemEntity(serverLevel, eye.x, eye.y - 0.1, eye.z, drop);
                setShootMovement(entity, player.getXRot(), player.getYRot(), 0.25F, 0.1F);
                entity.setDefaultPickUpDelay();
                serverLevel.addFreshEntity(entity);
            }
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
        return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
    }

    private static void setShootMovement(ItemEntity entity, float xRot, float yRot, float velocity, float inaccuracy) {
        double xRotRad = Math.toRadians(xRot);
        double yRotRad = Math.toRadians(yRot);
        double x = -Math.sin(yRotRad) * Math.cos(xRotRad);
        double y = -Math.sin(xRotRad);
        double z = Math.cos(yRotRad) * Math.cos(xRotRad);
        Vec3 vec = new Vec3(x, y, z).normalize().scale(velocity);
        entity.setDeltaMovement(vec);
    }
}
