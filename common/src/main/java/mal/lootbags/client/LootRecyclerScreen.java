package mal.lootbags.client;

import mal.lootbags.menu.LootRecyclerMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class LootRecyclerScreen extends AbstractLootBagScreen<LootRecyclerMenu> {
    public LootRecyclerScreen(LootRecyclerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }
}
