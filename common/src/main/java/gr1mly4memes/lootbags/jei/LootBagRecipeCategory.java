package gr1mly4memes.lootbags.jei;

import gr1mly4memes.lootbags.LootBags;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class LootBagRecipeCategory extends AbstractRecipeCategory<LootBagJeiRecipe> {
    private static final int COLS = 4;
    private static final int ROWS = 4;
    private static final int MAX_DROPS = COLS * ROWS;
    private static final int OUTPUT_X = 46;
    private static final int OUTPUT_Y = 1;

    private final IGuiHelper guiHelper;

    public LootBagRecipeCategory(IGuiHelper guiHelper) {
        super(LootBagsJeiPlugin.LOOT_BAG_TYPE,
                Component.translatable("jei.lootbags.loot_bag"),
                guiHelper.createDrawableItemStack(new ItemStack(LootBags.COMMON_LOOT_BAG)),
                120, 92);
        this.guiHelper = guiHelper;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, LootBagJeiRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 1).add(recipe.getType().asItem());
        int i = 0;
        for (ItemStack drop : recipe.getDrops()) {
            if (i >= MAX_DROPS) {
                break;
            }
            builder.addOutputSlot(OUTPUT_X + (i % COLS) * 18, OUTPUT_Y + (i / COLS) * 18).add(drop);
            i++;
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder extras, LootBagJeiRecipe recipe, IFocusGroup focuses) {
        extras.addDrawable(guiHelper.getRecipeArrow()).setPosition(24, 3);
        if (recipe.getDrops().isEmpty()) {
            extras.addText(List.of(Component.translatable("jei.lootbags.no_sample")), OUTPUT_X, 76);
        } else {
            extras.addText(List.of(Component.translatable("jei.lootbags.sample_info")), OUTPUT_X, 76);
        }
    }

    @Override
    public void draw(LootBagJeiRecipe recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, LootBagJeiRecipe recipe, IRecipeSlotsView slots, double mouseX, double mouseY) {
    }
}
