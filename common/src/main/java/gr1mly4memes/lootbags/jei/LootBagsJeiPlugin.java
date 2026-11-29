package gr1mly4memes.lootbags.jei;

import gr1mly4memes.lootbags.LootBags;
import gr1mly4memes.lootbags.util.LootBagType;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class LootBagsJeiPlugin implements IModPlugin {
    public static final IRecipeType<LootBagJeiRecipe> LOOT_BAG_TYPE =
            IRecipeType.create(LootBags.id("loot_bag"), LootBagJeiRecipe.class);

    private static IJeiRuntime runtime;
    private static boolean recipesAdded;

    @Override
    public Identifier getPluginUid() {
        return LootBags.id("jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new LootBagRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<ItemStack> bags = new ArrayList<>();
        for (LootBagType type : LootBagType.values()) {
            bags.add(new ItemStack(type.asItem()));
        }
        registration.addIngredientInfo(bags, VanillaTypes.ITEM_STACK,
                Component.translatable("jei.lootbags.info"));
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
        addRecipesForWorld();
    }

    @Override
    public void onRuntimeRefreshed() {
        recipesAdded = false;
        addRecipesForWorld();
    }

    public static void onWorldJoin() {
        addRecipesForWorld();
    }

    private static void addRecipesForWorld() {
        if (recipesAdded || runtime == null || Minecraft.getInstance().level == null) {
            return;
        }
        List<LootBagJeiRecipe> recipes = new ArrayList<>();
        for (LootBagType type : LootBagType.values()) {
            recipes.add(new LootBagJeiRecipe(type, LootBagJeiSampler.sample(type)));
        }
        runtime.getRecipeManager().addRecipes(LOOT_BAG_TYPE, recipes);
        recipesAdded = true;
    }
}
