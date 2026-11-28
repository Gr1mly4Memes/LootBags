package mal.lootbags.client;

import mal.lootbags.menu.BagStorageMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class BagStorageScreen extends AbstractLootBagScreen<BagStorageMenu> {
    public BagStorageScreen(BagStorageMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }
}
