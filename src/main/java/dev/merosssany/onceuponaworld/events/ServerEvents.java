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

import static dev.merosssany.onceuponaworld.mutations.MutationStorage.getMutationLevel;

@EventBusSubscriber(modid = UponAWorld.MODID)
public class ServerEvents {
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            Player player = event.getOriginal();
            if (player.hasData(ModAttachments.PLAYER_MUTATION)) {
                List<LiveMutation> mutationList = player.getData(ModAttachments.PLAYER_MUTATION).mutationList();
                
                for (LiveMutation liveMutation : mutationList) {
                    Mutation mutation = UponAWorld.getRegistry().get(liveMutation.id());
                    mutation.apply(event.getEntity().level(), event.getEntity(), getMutationLevel(player, mutation.name));
                }
            }
        }
    }
}
