package mal.lootbags.client;

import mal.lootbags.menu.BagOpenerMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class BagOpenerScreen extends AbstractLootBagScreen<BagOpenerMenu> {
    public BagOpenerScreen(BagOpenerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int xo = (this.width - this.imageWidth) / 2;
        int yo = (this.height - this.imageHeight) / 2;
        int progress = this.menu.getProgress();
        int max = this.menu.getMaxProgress();
        int x = xo + 62;
        int y = yo + 38;
        graphics.fill(x, y, x + 52, y + 10, 0xFF555555);
        if (max > 0 && progress > 0) {
            int width = Math.min(52, (int) (52.0F * progress / max));
            graphics.fill(x, y, x + width, y + 10, 0xFF55FF55);
        }
    }
}
