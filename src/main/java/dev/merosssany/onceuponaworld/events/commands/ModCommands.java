package dev.merosssany.onceuponaworld.events.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.attachment.LiveMutation;
import dev.merosssany.onceuponaworld.attachment.ModAttachments;
import dev.merosssany.onceuponaworld.minigame.WheelOfFaith;
import dev.merosssany.onceuponaworld.mutations.Mutation;
import dev.merosssany.onceuponaworld.mutations.MutationStorage;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

@EventBusSubscriber(modid = UponAWorld.MODID)
public class ModCommands {
    
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        
        dispatcher.register(
                Commands.literal("onceuponaworld")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("mutation")
                                .then(Commands.literal("set")
                                        .then(Commands.argument("players", EntityArgument.players())
                                                .then(Commands.argument("mutation", new MutationCommandType())
                                                        .executes(ctx -> executeSetMutation(ctx, 1))
                                                        .then(Commands.argument("level", IntegerArgumentType.integer(0))
                                                                .executes(ctx -> executeSetMutation(ctx, IntegerArgumentType.getInteger(ctx, "level")))
                                                        )
                                                )
                                        )
                                )
                                .then(Commands.literal("remove")
                                        .then(Commands.argument("players", EntityArgument.players())
                                                .then(Commands.argument("mutation", StringArgumentType.greedyString())
                                                        .suggests((c, suggestion) -> {
                                                            suggestion.suggest("*");
                                                            try {
                                                                Collection<ServerPlayer> players = EntityArgument.getPlayers(c, "players");
                                                                
                                                                for (ServerPlayer player : players) {
                                                                    if (player.hasData(ModAttachments.PLAYER_MUTATION)) {
                                                                        List<LiveMutation> mutations = player.getData(ModAttachments.PLAYER_MUTATION).mutationList();
                                                                        for (LiveMutation mutation : mutations) {
                                                                            suggestion.suggest(mutation.id());
                                                                        }
                                                                    }
                                                                }
                                                            } catch (Exception ignored) {
                                                            }
                                                            return suggestion.buildFuture();
                                                        })
                                                        .executes(ModCommands::removeMutations)
                                                )
                                        )
                                )
                        ).then(Commands.literal("minigame")
                                .then(Commands.literal("wheel_of_faith")
                                        .executes(ModCommands::startWheelOfFaith)
                                        .then(Commands.literal("add")
                                                .then(Commands.literal("goal")
                                                        .then(Commands.argument("name", StringArgumentType.greedyString())
                                                                .executes(ModCommands::addGoal)
                                                        )
                                                )
                                        )
                                        .then(Commands.literal("remove")
                                                .then(Commands.literal("goal")
                                                        .then(Commands.argument("name", StringArgumentType.greedyString())
                                                                .suggests((context, builder) -> {
                                                                    for (String goal : WheelOfFaith.getGoals()) {
                                                                        builder.suggest(goal);
                                                                    }
                                                                    return builder.buildFuture();
                                                                })
                                                                .executes(ModCommands::removeGoal)
                                                        )
                                                )
                                        )
                                        .then(Commands.literal("backup")
                                                .executes(ModCommands::spinBackup)
                                                .then(
                                                        Commands.argument("player", EntityArgument.player())
                                                                .executes(ModCommands::spinFor)
                                                )
                                        )
                                )
                        )
        );
    }
    
    private static int spinFor(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        WheelOfFaith.backup(player);
        return 1;
    }
    
    private static int spinBackup(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        WheelOfFaith.backup(context.getSource().getPlayerOrException());
        return 1;
    }
    
    private static int startWheelOfFaith(CommandContext<CommandSourceStack> context) {
        WheelOfFaith.start(context.getSource().getLevel());
        context.getSource().sendSuccess(() -> Component.literal("§aSpun the Wheel of Faith successfully!"), true);
        return 1;
    }
    
    private static int addGoal(CommandContext<CommandSourceStack> context) {
        String newGoal = StringArgumentType.getString(context, "name");
        Collection<String> currentGoals = WheelOfFaith.getGoals();
        
        if (currentGoals.contains(newGoal)) {
            context.getSource().sendFailure(Component.literal("Goal '" + newGoal + "' already exists inside the pool."));
            return 0;
        }
        
        currentGoals.add(newGoal);
        try {
            WheelOfFaith.save();
            context.getSource().sendSuccess(() -> Component.literal("§aSuccessfully added goal: §e" + newGoal), true);
            return 1;
        } catch (IOException e) {
            context.getSource().sendFailure(Component.literal("Added to cache, but failed saving JSON configuration: " + e.getMessage()));
            return 0;
        }
    }
    
    private static int removeGoal(CommandContext<CommandSourceStack> context) {
        String targetedGoal = StringArgumentType.getString(context, "name");
        Collection<String> currentGoals = WheelOfFaith.getGoals();
        
        if (!currentGoals.contains(targetedGoal)) {
            context.getSource().sendFailure(Component.literal("Goal '" + targetedGoal + "' could not be found inside the active pool."));
            return 0;
        }
        
        currentGoals.remove(targetedGoal);
        try {
            WheelOfFaith.save();
            context.getSource().sendSuccess(() -> Component.literal("§cSuccessfully removed goal: §e" + targetedGoal), true);
            return 1;
        } catch (IOException e) {
            context.getSource().sendFailure(Component.literal("Removed from cache, but failed flushing down to file storage: " + e.getMessage()));
            return 0;
        }
    }
    
    private static int removeMutations(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, "players");
        String removingMutation = StringArgumentType.getString(context, "mutation");
        boolean removeAll = removingMutation.equals("*");
        
        if (!removeAll && !UponAWorld.getRegistry().containsKey(removingMutation)) {
            context.getSource().sendFailure(Component.literal("Mutation '" + removingMutation + "' does not exist."));
            return 0;
        }
        
        String mutationName = removeAll? "all" : UponAWorld.getRegistry().get(removingMutation).displayName;
        int tasks = 0;
        
        for (ServerPlayer player : players) {
            if (player.hasData(ModAttachments.PLAYER_MUTATION)) {
                if (removeAll) {
                    MutationStorage.wipeAllMutations(player);
                } else {
                    var mutObject = UponAWorld.getRegistry().get(removingMutation);
                    if (mutObject != null) mutObject.apply(player.level(), player, 0);
                    
                    MutationStorage.wipeMutation(player, removingMutation);
                }
                
                if (!player.equals(context.getSource().getPlayer())) {
                    String alertMsg = removeAll
                            ? "§cAll of your mutations have been removed."
                            : "§cYour " + mutationName + " mutation has been removed.";
                    player.sendSystemMessage(Component.literal(alertMsg));
                }
                
                tasks++;
            }
        }
        
        int finalTasks = tasks;
        context.getSource().sendSuccess(() -> Component.literal((removeAll? "Successfully removed all mutations" : "Successfully removed mutation §e" + mutationName) + "§r from " + finalTasks + " player" + (finalTasks != 1? "s." : ".")), false);
        
        return tasks;
    }
    
    private static int executeSetMutation(CommandContext<CommandSourceStack> context, int level) throws CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(context, "players");
        Mutation mutation = context.getArgument("mutation", Mutation.class);
        
        String mutationName = mutation.displayName;
        
        for (ServerPlayer player : targets) {
            MutationStorage.addOrUpdateMutation(player, mutation.name, level);
            
            if (player.equals(context.getSource().getPlayer())) continue;
            if (level > 0) {
                player.sendSystemMessage(Component.literal("§aYour " + mutationName + " mutation has been set to level " + level + "!"));
            } else {
                player.sendSystemMessage(Component.literal("§cYour " + mutationName + " mutation has been removed."));
            }
        }
        
        context.getSource().sendSuccess(() -> Component.literal("§7Successfully set mutation §e" + mutationName + "§7 to level §e" + level + "§7 for " + targets.size() + " player(s)."), true);
        return targets.size();
    }
}