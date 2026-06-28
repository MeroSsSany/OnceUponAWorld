package dev.merosssany.onceuponaworld.mutations;

import dev.merosssany.onceuponaworld.attachment.LiveMutation;
import dev.merosssany.onceuponaworld.attachment.ModAttachments;
import dev.merosssany.onceuponaworld.attachment.PlayerMutations;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public class MutationStorage {
    public static void addOrUpdateMutation(ServerPlayer player, String mutationId, int level) {
        if (!player.hasData(ModAttachments.PLAYER_MUTATION)) {
            player.setData(ModAttachments.PLAYER_MUTATION, PlayerMutations.empty());
        }
        
        List<LiveMutation> liveMutations = new java.util.ArrayList<>(
                player.getData(ModAttachments.PLAYER_MUTATION).mutationList()
        );
        
        LiveMutation mutation = new LiveMutation(mutationId, level);
        
        liveMutations.removeIf(m -> m.id().equals(mutationId));
        
        if (level > 0) {
            liveMutations.add(mutation);
        }
        
        player.setData(ModAttachments.PLAYER_MUTATION, new PlayerMutations(liveMutations));
    }
    
    public static int getMutationLevel(Player player, String mutationId) {
        if (player.hasData(ModAttachments.PLAYER_MUTATION)) {
            List<LiveMutation> mutations = player.getData(ModAttachments.PLAYER_MUTATION).mutationList();
            
            for (LiveMutation mutation : mutations) {
                if (mutation.id().equals(mutationId)) {
                    return mutation.lvl();
                }
            }
        }
        
        return 0;
    }
}