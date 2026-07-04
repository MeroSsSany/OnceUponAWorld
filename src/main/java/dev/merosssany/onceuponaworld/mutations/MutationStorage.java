package dev.merosssany.onceuponaworld.mutations;

import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.attachment.LiveMutation;
import dev.merosssany.onceuponaworld.attachment.ModAttachments;
import dev.merosssany.onceuponaworld.attachment.PlayerMutations;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public class MutationStorage {
    public static void addOrUpdateMutation(ServerPlayer player, String mutationId, int level) {
        Mutation mutation = UponAWorld.getRegistry().get(mutationId);
        if (mutation == null) return;
        
        if (!player.hasData(ModAttachments.PLAYER_MUTATION)) {
            player.setData(ModAttachments.PLAYER_MUTATION, PlayerMutations.empty());
        }
        
        List<LiveMutation> liveMutations = new ArrayList<>(
                player.getData(ModAttachments.PLAYER_MUTATION).mutationList()
        );
        
        LiveMutation liveMutation = new LiveMutation(mutationId, level);
        liveMutations.removeIf(m -> m.id().equals(mutationId));
        
        if (level > 0) {
            liveMutations.add(liveMutation);
            mutation.apply(player.level(), player, level);
        } else mutation.clear(player);
        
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
    
    public static void wipeAllMutations(ServerPlayer player) {
        if (player.hasData(ModAttachments.PLAYER_MUTATION)) {
            for (LiveMutation liveMutation : player.getData(ModAttachments.PLAYER_MUTATION).mutationList()) {
                Mutation mutation = UponAWorld.getRegistry().get(liveMutation.id());
                mutation.clear(player);
            }
        }
        
        player.setData(ModAttachments.PLAYER_MUTATION, PlayerMutations.empty());
    }
    
    public static void wipeMutation(ServerPlayer player, String removingMutation) {
        if (player.hasData(ModAttachments.PLAYER_MUTATION)) {
            List<LiveMutation> mutations = new ArrayList<>(player.getData(ModAttachments.PLAYER_MUTATION).mutationList());
            mutations.removeIf(liveMutation -> removingMutation.equals(liveMutation.id()));
            Mutation mutation = UponAWorld.getRegistry().get(removingMutation);
            
            if (mutation != null) mutation.clear(player);
            player.setData(ModAttachments.PLAYER_MUTATION, new PlayerMutations(mutations));
        }
    }
    
    public static boolean isMutated(Player player, String name) {
        return getMutationLevel(player, name) > 0;
    }
}