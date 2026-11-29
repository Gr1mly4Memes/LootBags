package gr1mly4memes.lootbags.menu;

import gr1mly4memes.lootbags.LootBags;
import gr1mly4memes.lootbags.block.entity.LootRecyclerBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class LootRecyclerMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    public LootRecyclerMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(2), new SimpleContainerData(1));
    }

    public LootRecyclerMenu(int containerId, Inventory inventory, LootRecyclerBlockEntity entity, ContainerData data) {
        this(containerId, inventory, (Container) entity, data);
    }

    private LootRecyclerMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(LootBags.LOOT_RECYCLER_MENU, containerId);
        checkContainerSize(container, 2);
        checkContainerDataCount(data, 1);
        this.container = container;
        this.data = data;
        this.addSlot(new Slot(container, LootRecyclerBlockEntity.INPUT_SLOT, 44, 15));
        this.addSlot(new Slot(container, LootRecyclerBlockEntity.OUTPUT_SLOT, 116, 15) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        this.addInventoryExtendedSlots(inventory, 8, 50);
        this.addInventoryHotbarSlots(inventory, 8, 107);
        this.addDataSlots(data);
    }

    public int getStoredBags() {
        return data.get(0);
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
            } else {
                if (!this.moveItemStackTo(stack, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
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
