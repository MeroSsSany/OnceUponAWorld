package dev.merosssany.onceuponaworld.events;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.mutations.MutationStorage;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Collection;

@EventBusSubscriber(modid = UponAWorld.MODID)
public class ModCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(
            Commands.literal("onceuponaworld")
                .requires(source -> source.hasPermission(2)) // Requires OP Level 2 (Admin)
                .then(Commands.literal("mutation")
                    .then(Commands.literal("set")
                        .then(Commands.argument("players", EntityArgument.players())
                            .then(Commands.argument("mutation", StringArgumentType.word())
                                // /onceuponaworld mutation set <players> <mutation> (Defaults to level 1)
                                .executes(ctx -> executeSetMutation(ctx, 1))
                                // /onceuponaworld mutation set <players> <mutation> <level>
                                .then(Commands.argument("level", IntegerArgumentType.integer(0))
                                    .executes(ctx -> executeSetMutation(ctx, IntegerArgumentType.getInteger(ctx, "level")))
                                )
                            )
                        )
                    )
                )
        );
    }

    private static int executeSetMutation(CommandContext<CommandSourceStack> context, int level) throws CommandSyntaxException {
        // Extract the parsed arguments from the context
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(context, "players");
        String mutationId = StringArgumentType.getString(context, "mutation");
        CommandSourceStack source = context.getSource();

        for (ServerPlayer player : targets) {
            MutationStorage.addOrUpdateMutation(player, mutationId, level);

            if (level > 0) {
                player.sendSystemMessage(Component.literal("§aYour " + mutationId + " mutation has been set to level " + level + "!"));
            } else {
                player.sendSystemMessage(Component.literal("§cYour " + mutationId + " mutation has been removed."));
            }
        }

        // Send a success confirmation text to the admin who executed the command
        source.sendSuccess(() -> Component.literal("§7Successfully set mutation §e" + mutationId + "§7 to level §e" + level + "§7 for " + targets.size() + " player(s)."), true);
        
        return targets.size(); // Brigadier expects an integer return reflecting actions completed
    }
}