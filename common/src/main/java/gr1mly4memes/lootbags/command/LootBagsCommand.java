package gr1mly4memes.lootbags.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import gr1mly4memes.lootbags.util.LootBagType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public final class LootBagsCommand {
    private LootBagsCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("lootbags")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("give")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(typeArgument()
                                        .executes(ctx -> give(ctx, 1))
                                        .then(Commands.argument("count", IntegerArgumentType.integer(1, 64))
                                                .executes(ctx -> give(ctx, IntegerArgumentType.getInteger(ctx, "count"))))))));
    }

    private static RequiredArgumentBuilder<CommandSourceStack, String> typeArgument() {
        return Commands.argument("type", StringArgumentType.word())
                .suggests((ctx, builder) -> suggestTypes(builder))
                .executes(ctx -> give(ctx, 1));
    }

    private static CompletableFuture<Suggestions> suggestTypes(SuggestionsBuilder builder) {
        String remaining = builder.getRemaining().toLowerCase();
        for (LootBagType type : LootBagType.values()) {
            if (type.name().toLowerCase().startsWith(remaining)) {
                builder.suggest(type.name().toLowerCase());
            }
        }
        return builder.buildFuture();
    }

    private static int give(CommandContext<CommandSourceStack> ctx, int count) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        String typeName = StringArgumentType.getString(ctx, "type");
        LootBagType type;
        try {
            type = LootBagType.valueOf(typeName.toUpperCase());
        } catch (IllegalArgumentException e) {
            ctx.getSource().sendFailure(Component.literal("Unknown loot bag type: " + typeName));
            return 0;
        }
        Collection<? extends Player> targets = EntityArgument.getPlayers(ctx, "targets");
        ItemStack stack = new ItemStack(type.asItem(), count);
        for (Player player : targets) {
            player.getInventory().placeItemBackInInventory(stack.copy(), Prediction.SERVER_ONLY);
        }
        ctx.getSource().sendSuccess(() -> Component.literal("Gave " + count + " " + type.name().toLowerCase() + " loot bag(s) to " + targets.size() + " player(s)"), true);
        return targets.size();
    }
}
