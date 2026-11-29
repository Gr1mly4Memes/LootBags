package gr1mly4memes.lootbags.menu;

import gr1mly4memes.lootbags.LootBags;
import gr1mly4memes.lootbags.block.entity.BagStorageBlockEntity;
import gr1mly4memes.lootbags.item.LootBagItem;
import gr1mly4memes.lootbags.util.LootBagType;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class BagStorageMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    public BagStorageMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(2), new SimpleContainerData(2));
    }

    public BagStorageMenu(int containerId, Inventory inventory, BagStorageBlockEntity entity, ContainerData data) {
        this(containerId, inventory, (Container) entity, data);
    }

    private BagStorageMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(LootBags.BAG_STORAGE_MENU, containerId);
        checkContainerSize(container, 2);
        checkContainerDataCount(data, 2);
        this.container = container;
        this.data = data;
        this.addSlot(new Slot(container, BagStorageBlockEntity.INPUT_SLOT, 26, 16) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof LootBagItem bagItem && bagItem.getBagType().storable;
            }
        });
        this.addSlot(new Slot(container, BagStorageBlockEntity.OUTPUT_SLOT, 135, 16) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        this.addInventoryExtendedSlots(inventory, 8, 66);
        this.addInventoryHotbarSlots(inventory, 8, 123);
        this.addDataSlots(data);
    }

    public int getStoredBags() {
        return data.get(0);
    }

    public LootBagType getTargetBagType() {
        LootBagType[] types = LootBagType.values();
        return types[data.get(1) % types.length];
    }

    public void setTargetBagType(LootBagType type) {
        data.set(1, type.ordinal());
        broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId == 0) {
            LootBagType[] types = LootBagType.values();
            int next = getTargetBagType().ordinal();
            do {
                next = (next + 1) % types.length;
            } while (types[next].creativeOnly || !types[next].storable);
            setTargetBagType(types[next]);
            return true;
        }
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            clicked = stack.copy();
            if (slotIndex < 2) {
                if (!this.moveItemStackTo(stack, 2, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (stack.getItem() instanceof LootBagItem bagItem && bagItem.getBagType().storable) {
                if (!this.moveItemStackTo(stack, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return clicked;
    }
}
