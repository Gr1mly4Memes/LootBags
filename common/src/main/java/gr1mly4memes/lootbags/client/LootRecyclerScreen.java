package gr1mly4memes.lootbags.client;

import gr1mly4memes.lootbags.LootBags;
import gr1mly4memes.lootbags.menu.LootRecyclerMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class LootRecyclerScreen extends AbstractLootBagScreen<LootRecyclerMenu> {
    private static final Identifier GUI_TEXTURE = LootBags.id("textures/gui/recycler_gui.png");

    public LootRecyclerScreen(LootRecyclerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 131);
        this.titleLabelX = 8;
        this.titleLabelY = 4;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 38;
    }

    @Override
    protected Identifier getGuiTexture() {
        return GUI_TEXTURE;
    }
}