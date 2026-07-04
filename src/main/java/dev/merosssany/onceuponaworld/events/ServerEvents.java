package dev.merosssany.onceuponaworld.events;

import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.attachment.LiveMutation;
import dev.merosssany.onceuponaworld.attachment.ModAttachments;
import dev.merosssany.onceuponaworld.mutations.Mutation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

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
}
