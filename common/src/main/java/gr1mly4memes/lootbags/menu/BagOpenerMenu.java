package gr1mly4memes.lootbags.menu;

import gr1mly4memes.lootbags.LootBags;
import gr1mly4memes.lootbags.block.entity.BagOpenerBlockEntity;
import gr1mly4memes.lootbags.item.LootBagItem;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class BagOpenerMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    public BagOpenerMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(BagOpenerBlockEntity.SLOTS_COUNT), new SimpleContainerData(2));
    }

    public BagOpenerMenu(int containerId, Inventory inventory, BagOpenerBlockEntity entity, ContainerData data) {
        this(containerId, inventory, (Container) entity, data);
    }

    private BagOpenerMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(LootBags.BAG_OPENER_MENU, containerId);
        checkContainerSize(container, BagOpenerBlockEntity.SLOTS_COUNT);
        checkContainerDataCount(data, 2);
        this.container = container;
        this.data = data;
        for (int i = 0; i < BagOpenerBlockEntity.INPUT_SLOTS_COUNT; i++) {
            this.addSlot(new Slot(container, i, 8 + i * 18, 19) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.getItem() instanceof LootBagItem;
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int index = BagOpenerBlockEntity.INPUT_SLOTS_COUNT + col + row * 9;
                this.addSlot(new Slot(container, index, 8 + col * 18, 43 + row * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return false;
                    }
                });
            }
        }
        this.addInventoryExtendedSlots(inventory, 8, 102);
        this.addInventoryHotbarSlots(inventory, 8, 159);
        this.addDataSlots(data);
    }

    public int getProgress() {
        return data.get(0);
    }

    public int getMaxProgress() {
        return data.get(1);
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
            int beSlots = BagOpenerBlockEntity.SLOTS_COUNT;
            int playerStart = beSlots;
            if (slotIndex < beSlots) {
                if (!this.moveItemStackTo(stack, playerStart, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (stack.getItem() instanceof LootBagItem) {
                if (!this.moveItemStackTo(stack, 0, BagOpenerBlockEntity.INPUT_SLOTS_COUNT, false)) {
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
