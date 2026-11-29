package gr1mly4memes.lootbags.block.entity;

import gr1mly4memes.lootbags.LootBags;
import gr1mly4memes.lootbags.item.LootBagItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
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
    public static final int INPUT_SLOTS_COUNT = 9;
    public static final int OUTPUT_SLOTS_COUNT = 9 * 3;
    public static final int SLOTS_COUNT = INPUT_SLOTS_COUNT + OUTPUT_SLOTS_COUNT;
    private static final int MAX_PROGRESS = 60;

    private final SimpleContainer container = new SimpleContainer(SLOTS_COUNT) {
        @Override
        public void setChanged() {
            super.setChanged();
            BagOpenerBlockEntity.this.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return Container.stillValidBlockEntity(BagOpenerBlockEntity.this, player);
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return slot < INPUT_SLOTS_COUNT && stack.getItem() instanceof LootBagItem;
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
        int inputSlot = entity.availableInputSlotForCrafting();
        if (inputSlot == -1) {
            entity.decreaseProgress();
        } else {
            entity.increaseProgress();
            if (entity.progress >= MAX_PROGRESS) {
                entity.craft((ServerLevel) level, inputSlot);
                entity.resetProgress();
            }
        }
        entity.setChanged();
    }

    private int availableInputSlotForCrafting() {
        boolean allOutputsOccupied = true;
        for (int i = INPUT_SLOTS_COUNT; i < SLOTS_COUNT; i++) {
            allOutputsOccupied = allOutputsOccupied && !container.getItem(i).isEmpty();
        }
        if (allOutputsOccupied) {
            return -1;
        }
        for (int i = 0; i < INPUT_SLOTS_COUNT; i++) {
            if (!container.getItem(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    private void increaseProgress() {
        if (progress < MAX_PROGRESS) {
            progress++;
        }
    }

    private void decreaseProgress() {
        if (progress > 0) {
            progress--;
        }
    }

    private void resetProgress() {
        progress = 0;
    }

    private void craft(ServerLevel level, int inputSlot) {
        ItemStack input = container.getItem(inputSlot);
        if (!(input.getItem() instanceof LootBagItem bagItem)) {
            return;
        }
        ItemStack consumed = container.removeItem(inputSlot, 1);
        if (consumed.isEmpty()) {
            return;
        }
        LootParams.Builder params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(worldPosition))
                .withParameter(LootContextParams.BLOCK_STATE, getBlockState())
                .withParameter(LootContextParams.BLOCK_ENTITY, this);
        List<ItemStack> loot = bagItem.getBagType().lootGenerator().generateLoot(level, params);
        for (ItemStack stack : loot) {
            if (!putIntoOutputSlots(stack)) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, stack);
                break;
            }
        }
    }

    private boolean putIntoOutputSlots(ItemStack stack) {
        ItemStack remaining = stack.copy();
        for (int i = INPUT_SLOTS_COUNT; i < SLOTS_COUNT; i++) {
            ItemStack current = container.getItem(i);
            if (current.isEmpty()) {
                container.setItem(i, remaining.copy());
                remaining.setCount(0);
                break;
            }
            if (ItemStack.isSameItemSameComponents(remaining, current)) {
                int maxCapacity = current.getMaxStackSize();
                int amountToPut = maxCapacity - current.getCount();
                int remainingAfterPut = remaining.getCount() - amountToPut;
                if (remainingAfterPut < 0) {
                    current.grow(remaining.getCount());
                    container.setItem(i, current);
                    remaining.setCount(0);
                } else {
                    current.setCount(maxCapacity);
                    container.setItem(i, current);
                    remaining.setCount(remainingAfterPut);
                }
            }
            if (remaining.isEmpty()) {
                break;
            }
        }
        return remaining.isEmpty();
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
        if (direction == Direction.DOWN) {
            int[] output = new int[OUTPUT_SLOTS_COUNT];
            for (int i = 0; i < OUTPUT_SLOTS_COUNT; i++) {
                output[i] = INPUT_SLOTS_COUNT + i;
            }
            return output;
        }
        int[] input = new int[INPUT_SLOTS_COUNT];
        for (int i = 0; i < INPUT_SLOTS_COUNT; i++) {
            input[i] = i;
        }
        return input;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction direction) {
        return slot < INPUT_SLOTS_COUNT && stack.getItem() instanceof LootBagItem;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return slot >= INPUT_SLOTS_COUNT;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.lootbags.bag_opener");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new gr1mly4memes.lootbags.menu.BagOpenerMenu(containerId, inventory, this, data);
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
