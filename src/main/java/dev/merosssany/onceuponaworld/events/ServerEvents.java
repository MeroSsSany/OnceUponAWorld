package dev.merosssany.onceuponaworld.events;

import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.attachment.LiveMutation;
import dev.merosssany.onceuponaworld.attachment.ModAttachments;
import dev.merosssany.onceuponaworld.minigame.WheelOfFaith;
import dev.merosssany.onceuponaworld.mutations.Mutation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

import java.io.IOException;
import java.util.List;

@EventBusSubscriber(modid = UponAWorld.MODID)
public class ServerEvents {
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        Player player = event.getEntity();
        
        if (player.hasData(ModAttachments.PLAYER_MUTATION)) {
            List<LiveMutation> mutations = player.getData(ModAttachments.PLAYER_MUTATION).mutationList();
            
            for (LiveMutation liveMutation : mutations) {
                Mutation mutation = UponAWorld.getRegistry().get(liveMutation.id());
                mutation.apply(player.level(), player, liveMutation.lvl());
            }
        }
    }
    
    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        try {
            WheelOfFaith.load();
            UponAWorld.LOGGER.info("Successfully loaded Wheel of Faith configurations.");
        } catch (IOException e) {
            UponAWorld.LOGGER.error("Failed to load Wheel of Faith configuration file!", e);
        }
    }
    
    @SubscribeEvent
    public static void onLevelSave(LevelEvent.Save event) {
        try {
            WheelOfFaith.save();
        } catch (IOException e) {
            UponAWorld.LOGGER.error("Failed to auto-save Wheel of Faith data during world save event!", e);
        }
    }
    
    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        try {
            WheelOfFaith.save();
            UponAWorld.LOGGER.info("Saved Wheel of Faith state before server shutdown.");
        } catch (IOException e) {
            UponAWorld.LOGGER.error("Critical error saving Wheel of Faith state during shutdown!", e);
        }
    }
}
