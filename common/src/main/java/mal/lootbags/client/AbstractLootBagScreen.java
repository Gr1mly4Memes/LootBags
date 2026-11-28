package mal.lootbags.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public abstract class AbstractLootBagScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    protected AbstractLootBagScreen(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166);
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        int xo = (this.width - this.imageWidth) / 2;
        int yo = (this.height - this.imageHeight) / 2;
        graphics.fill(xo, yo, xo + this.imageWidth, yo + this.imageHeight, 0xFF2B2B2B);
        graphics.outline(xo, yo, this.imageWidth, this.imageHeight, 0xFF555555);
        for (var slot : this.menu.slots) {
            int x = xo + slot.x;
            int y = yo + slot.y;
            graphics.fill(x, y, x + 18, y + 18, 0xFF6F6F6F);
            graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFF9E9E9E);
        }
    }
}
