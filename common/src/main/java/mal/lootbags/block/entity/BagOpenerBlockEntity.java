package mal.lootbags.block.entity;

import mal.lootbags.LootBags;
import mal.lootbags.item.LootBagItem;
import mal.lootbags.util.LootBagType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class BagOpenerBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;
    private static final int[] SLOTS = {INPUT_SLOT, OUTPUT_SLOT};
    private static final int MAX_PROGRESS = 100;

    private final SimpleContainer container = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            BagOpenerBlockEntity.this.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return Container.stillValidBlockEntity(BagOpenerBlockEntity.this, player);
        }
    };

    private int progress;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> MAX_PROGRESS;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                progress = value;
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public BagOpenerBlockEntity(BlockPos pos, BlockState state) {
        super(LootBags.BAG_OPENER_BLOCK_ENTITY, pos, state);
    }

    public ContainerData getData() {
        return data;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, BagOpenerBlockEntity entity) {
        if (level.isClientSide()) {
            return;
        }
        ItemStack input = entity.container.getItem(INPUT_SLOT);
        ItemStack output = entity.container.getItem(OUTPUT_SLOT);
        if (input.isEmpty() || !output.isEmpty()) {
            if (entity.progress != 0) {
                entity.progress = 0;
                entity.setChanged();
            }
            return;
        }
        if (!(input.getItem() instanceof LootBagItem bagItem)) {
            return;
        }
        entity.progress += input.getCount() > 1 ? 2 : 1;
        if (entity.progress >= MAX_PROGRESS) {
            entity.craft((ServerLevel) level, bagItem.getBagType());
        }
        entity.setChanged();
    }

    private void craft(ServerLevel level, LootBagType type) {
        ItemStack consumed = container.removeItem(INPUT_SLOT, 1);
        if (consumed.isEmpty()) {
            progress = 0;
            return;
        }
        LootParams.Builder params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(worldPosition));
        List<ItemStack> loot = type.lootGenerator().generateLoot(level, params);
        ItemStack result = ItemStack.EMPTY;
        for (ItemStack stack : loot) {
            if (!stack.isEmpty()) {
                result = stack;
                break;
            }
        }
        container.setItem(OUTPUT_SLOT, result);
        progress = 0;
    }

    @Override
    public int getContainerSize() {
        return container.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        return container.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return container.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        return container.removeItem(slot, count);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return container.removeItemNoUpdate(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        container.setItem(slot, stack);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        container.clearContent();
    }

    @Override
    public int[] getSlotsForFace(Direction direction) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction direction) {
        return slot == INPUT_SLOT && stack.getItem() instanceof LootBagItem;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return slot == OUTPUT_SLOT;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.lootbags.bag_opener");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new mal.lootbags.menu.BagOpenerMenu(containerId, inventory, this, data);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("progress", progress);
        container.storeAsItemList(output.list("inventory", ItemStack.CODEC));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        progress = input.getIntOr("progress", 0);
        container.fromItemList(input.listOrEmpty("inventory", ItemStack.CODEC));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public void drops() {
        if (level != null) {
            Containers.dropContents(level, worldPosition, container);
        }
    }
}
