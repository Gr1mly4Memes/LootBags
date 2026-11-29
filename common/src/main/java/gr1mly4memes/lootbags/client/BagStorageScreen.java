package gr1mly4memes.lootbags.client;

import gr1mly4memes.lootbags.LootBags;
import gr1mly4memes.lootbags.menu.BagStorageMenu;
import gr1mly4memes.lootbags.util.LootBagType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class BagStorageScreen extends AbstractLootBagScreen<BagStorageMenu> {
    private static final Identifier GUI_TEXTURE = LootBags.id("textures/gui/storage_gui.png");

    public BagStorageScreen(BagStorageMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 147);
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 54;
    }

    @Override
    protected Identifier getGuiTexture() {
        return GUI_TEXTURE;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractLabels(graphics, mouseX, mouseY);
        graphics.text(this.font, Component.translatable("tooltip.lootbags.bag_storage.stored"), 44, 16, -12566464, false);
        graphics.text(this.font, Component.literal(String.valueOf(this.menu.getStoredBags())), 44, 25, -12566464, false);
        graphics.text(this.font, Component.translatable("tooltip.lootbags.bag_storage.needed"), 88, 16, -12566464, false);
        int needed = (int) this.menu.getTargetBagType().amountFactorEquivalentTo(LootBagType.COMMON);
        graphics.text(this.font, Component.literal(String.valueOf(needed)), 88, 25, -12566464, false);
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(Button.builder(
                Component.translatable("tooltip.lootbags.bag_storage.switch_bag_type"),
                button -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0)
        ).bounds(this.leftPos + 44, this.topPos + 40, 90, 16).build());
    }
}