package dev.merosssany.onceuponaworld.minigame;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.mutations.Mutation;
import dev.merosssany.onceuponaworld.mutations.MutationStorage;
import dev.merosssany.onceuponaworld.registry.MutationRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.loading.FMLPaths;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class WheelOfFaith {
    private static final Set<String> goals = new HashSet<>();
    private static final Set<String> backups = new HashSet<>();
    private static final List<ExecCommand> twists = new ArrayList<>();
    private static final Path PATH = FMLPaths.CONFIGDIR.get().resolve(UponAWorld.MODID).resolve("minigames").resolve("wheel_of_faith.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    
    public static void load() throws IOException {
        if (!Files.exists(PATH)) {
            Files.createDirectories(PATH.getParent());
            saveEmptyConfig();
        }
        
        Config config;
        try (FileReader reader = new FileReader(PATH.toFile())) {
            config = GSON.fromJson(reader, Config.class);
        } catch (JsonSyntaxException e) {
            UponAWorld.LOGGER.error("Cannot load config",e);
            return;
        }
        
        if (config != null) {
            if (config.goals != null) goals.addAll(config.goals);
            if (config.backup != null) backups.addAll(config.backup);
            if (config.twists != null) twists.addAll(config.twists);
        }
    }
    
    private static void saveEmptyConfig() throws IOException {
        try (FileWriter writer = new FileWriter(PATH.toFile())) {
            GSON.toJson(new Config(new ArrayList<>(), new ArrayList<>(), new ArrayList<>()), writer);
        }
    }
    
    public static void save() throws IOException {
        try (FileWriter writer = new FileWriter(PATH.toFile())) {
            GSON.toJson(new Config(new ArrayList<>(goals), new ArrayList<>(backups), new ArrayList<>(twists)), writer);
        }
    }
    
    public static Collection<String> getGoals() {
        return goals;
    }
    
    public static void start(ServerLevel level) {
        if (goals.isEmpty() || twists.isEmpty()) {
            UponAWorld.LOGGER.error("Cannot start Wheel of Faith: Goals or Twists lists are completely empty!");
            return;
        }
        
        ThreadLocalRandom random = ThreadLocalRandom.current();
        MutationRegistry registry = UponAWorld.getRegistry();
        List<Mutation> mutations = new ArrayList<>(registry.values());
        MinecraftServer server = level.getServer();
        
        List<String> goalList = new ArrayList<>(goals);
        String selectedGoal = goalList.get(random.nextInt(goalList.size()));
        
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            MutationStorage.wipeAllMutations(player);
            Mutation mutation = mutations.get(random.nextInt(mutations.size()));
            int lvl = random.nextInt(1, 4);
            
            MutationStorage.addOrUpdateMutation(player, mutation.name, lvl);
            
            player.sendSystemMessage(
                    Component.literal("You are a ").append(Component.literal(mutation.displayName + " " + lvl).withStyle(ChatFormatting.YELLOW))
            );
            
            ExecCommand selectedTwist = twists.get(random.nextInt(twists.size()));
            
            player.sendSystemMessage(
                    Component.literal("The goal is: " + selectedGoal + ". ").append(Component.literal("HOWEVER").withStyle(ChatFormatting.RED))
                            .append(Component.literal(", you have ").append(Component.literal(selectedTwist.text).withStyle(ChatFormatting.AQUA)))
            );
            
            CommandSourceStack stack = server.createCommandSourceStack().withSuppressedOutput();
            for (String command : selectedTwist.command) {
                String resolvedCommand = command.replace("<$plr>", player.getGameProfile().getName());
                server.getCommands().performPrefixedCommand(stack, resolvedCommand);
            }
        }
    }
    
    public static void backup(ServerPlayer player) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        player.getServer().sendSystemMessage(player.getDisplayName().copy().append(" has got " + new ArrayList<>(backups).get(random.nextInt(backups.size()))));
    }
    
    public record ExecCommand(String text, String[] command) {}
    public record Config(List<String> goals, List<String> backup, List<ExecCommand> twists) {}
}