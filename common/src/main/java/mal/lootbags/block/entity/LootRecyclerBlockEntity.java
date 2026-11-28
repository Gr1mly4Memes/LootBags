package mal.lootbags.block.entity;

import mal.lootbags.LootBags;
import mal.lootbags.item.LootBagItem;
import mal.lootbags.util.LootBagType;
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

public class LootRecyclerBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;
    private static final int[] SLOTS = {INPUT_SLOT, OUTPUT_SLOT};

    private final SimpleContainer container = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            LootRecyclerBlockEntity.this.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return Container.stillValidBlockEntity(LootRecyclerBlockEntity.this, player);
        }
    };

    private int storedBags;
    private float accumulatedBags;
    private @Nullable LootBagType storedType;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return index == 0 ? storedBags : 0;
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                storedBags = value;
            }
        }

        @Override
        public int getCount() {
            return 1;
        }
    };

    public LootRecyclerBlockEntity(BlockPos pos, BlockState state) {
        super(LootBags.LOOT_RECYCLER_BLOCK_ENTITY, pos, state);
    }

    public ContainerData getData() {
        return data;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, LootRecyclerBlockEntity entity) {
        if (level.isClientSide()) {
            return;
        }
        ItemStack input = entity.container.getItem(INPUT_SLOT);
        if (!input.isEmpty() && input.getItem() instanceof LootBagItem bagItem) {
            ItemStack consumed = entity.container.removeItem(INPUT_SLOT, 1);
            if (!consumed.isEmpty()) {
                entity.storedType = bagItem.getBagType();
                entity.accumulatedBags += 1.0F;
                while (entity.accumulatedBags >= 1.0F) {
                    entity.accumulatedBags -= 1.0F;
                    entity.storedBags++;
                }
                entity.updateOutput();
                entity.setChanged();
            }
        }
    }

    private void updateOutput() {
        if (storedBags > 0 && storedType != null) {
            ItemStack output = new ItemStack(storedType.asItem(), 1);
            output.set(LootBags.STORED_BAGS, storedBags);
            container.setItem(OUTPUT_SLOT, output);
        } else {
            container.setItem(OUTPUT_SLOT, ItemStack.EMPTY);
        }
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack result = container.removeItem(slot, count);
        if (slot == OUTPUT_SLOT && !result.isEmpty()) {
            storedBags = 0;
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
        return slot == INPUT_SLOT && stack.getItem() instanceof LootBagItem;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return slot == OUTPUT_SLOT;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.lootbags.loot_recycler");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new mal.lootbags.menu.LootRecyclerMenu(containerId, inventory, this, data);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("stored_bags", storedBags);
        output.putFloat("accumulated_bags", accumulatedBags);
        output.storeNullable("stored_type", LootBagType.CODEC, storedType);
        container.storeAsItemList(output.list("inventory", ItemStack.CODEC));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        storedBags = input.getIntOr("stored_bags", 0);
        accumulatedBags = input.getFloatOr("accumulated_bags", 0.0F);
        storedType = input.read("stored_type", LootBagType.CODEC).orElse(null);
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
