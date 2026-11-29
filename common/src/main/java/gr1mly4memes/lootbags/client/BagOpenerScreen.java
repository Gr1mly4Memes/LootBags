package gr1mly4memes.lootbags.client;

import gr1mly4memes.lootbags.LootBags;
import gr1mly4memes.lootbags.menu.BagOpenerMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class BagOpenerScreen extends AbstractLootBagScreen<BagOpenerMenu> {
    private static final Identifier GUI_TEXTURE = LootBags.id("textures/gui/opener_gui.png");
    private static final Identifier PROGRESS_BAR_TEXTURE = LootBags.id("textures/gui/progress_bar.png");

    public BagOpenerScreen(BagOpenerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 183);
    }

    @Override
    protected Identifier getGuiTexture() {
        return GUI_TEXTURE;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int xo = (this.width - this.imageWidth) / 2;
        int yo = (this.height - this.imageHeight) / 2;
        int progress = this.menu.getProgress();
        int max = this.menu.getMaxProgress();
        if (max > 0 && progress > 0) {
            int width = Math.min(169, (int) (169.0F * progress / max));
            graphics.blit(RenderPipelines.GUI_TEXTURED, PROGRESS_BAR_TEXTURE, xo + 7, yo + 36, 0.0F, 0.0F,
                    width, 6, 256, 256);
        }
    }
}