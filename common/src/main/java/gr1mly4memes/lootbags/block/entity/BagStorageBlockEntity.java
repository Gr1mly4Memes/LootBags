package gr1mly4memes.lootbags.block.entity;

import gr1mly4memes.lootbags.LootBags;
import gr1mly4memes.lootbags.item.LootBagItem;
import gr1mly4memes.lootbags.util.LootBagType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ContainerData;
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
import org.jspecify.annotations.Nullable;

public class BagStorageBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;
    private static final int[] SLOTS = {INPUT_SLOT, OUTPUT_SLOT};

    private final SimpleContainer container = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            BagStorageBlockEntity.this.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return Container.stillValidBlockEntity(BagStorageBlockEntity.this, player);
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return slot == INPUT_SLOT && stack.getItem() instanceof LootBagItem bagItem && bagItem.getBagType().storable;
        }
    };

    private int storedBagAmount;
    private LootBagType targetBagType = LootBagType.COMMON;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> storedBagAmount;
                case 1 -> targetBagType.ordinal();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> storedBagAmount = value;
                case 1 -> {
                    LootBagType[] types = LootBagType.values();
                    if (value >= 0 && value < types.length) {
                        targetBagType = types[value];
                    }
                }
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public BagStorageBlockEntity(BlockPos pos, BlockState state) {
        super(LootBags.BAG_STORAGE_BLOCK_ENTITY, pos, state);
    }

    public ContainerData getData() {
        return data;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, BagStorageBlockEntity entity) {
        if (level.isClientSide()) {
            return;
        }
        ItemStack input = entity.container.getItem(INPUT_SLOT);
        if (!input.isEmpty() && input.getItem() instanceof LootBagItem bagItem && bagItem.getBagType().storable) {
            int count = input.getCount();
            entity.container.removeItem(INPUT_SLOT, count);
            entity.storedBagAmount += (int) (count * bagItem.getBagType().amountFactorEquivalentTo(LootBagType.COMMON));
            entity.updateOutput();
            entity.setChanged();
        }
    }

    private void updateOutput() {
        int amount = (int) (storedBagAmount * LootBagType.COMMON.amountFactorEquivalentTo(targetBagType));
        amount = Math.min(amount, targetBagType.asItem().getDefaultMaxStackSize());
        if (amount > 0) {
            container.setItem(OUTPUT_SLOT, new ItemStack(targetBagType.asItem(), amount));
        } else {
            container.setItem(OUTPUT_SLOT, ItemStack.EMPTY);
        }
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack result = container.removeItem(slot, count);
        if (slot == OUTPUT_SLOT && !result.isEmpty()) {
            storedBagAmount -= (int) (result.getCount() * targetBagType.amountFactorEquivalentTo(LootBagType.COMMON));
            updateOutput();
        }
        return result;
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
        return slot == INPUT_SLOT && stack.getItem() instanceof LootBagItem bagItem && bagItem.getBagType().storable;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return slot == OUTPUT_SLOT;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.lootbags.bag_storage");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new gr1mly4memes.lootbags.menu.BagStorageMenu(containerId, inventory, this, data);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("stored_bag_amount", storedBagAmount);
        output.putInt("target_bag_type", targetBagType.ordinal());
        container.storeAsItemList(output.list("inventory", ItemStack.CODEC));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        storedBagAmount = input.getIntOr("stored_bag_amount", 0);
        int ordinal = input.getIntOr("target_bag_type", 0);
        LootBagType[] types = LootBagType.values();
        if (ordinal >= 0 && ordinal < types.length) {
            targetBagType = types[ordinal];
        }
        container.fromItemList(input.listOrEmpty("inventory", ItemStack.CODEC));
        updateOutput();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}