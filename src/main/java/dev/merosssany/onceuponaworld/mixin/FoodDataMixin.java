package dev.merosssany.onceuponaworld.mixin;

import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.attachment.LiveMutation;
import dev.merosssany.onceuponaworld.attachment.ModAttachments;
import dev.merosssany.onceuponaworld.mutations.Mutation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(FoodData.class)
public class FoodDataMixin {
    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;heal(F)V")
    )
    private void onceuponaworld$redirectHeal(Player player, float heal) {
        if (player.hasData(ModAttachments.PLAYER_MUTATION)) {
            List<LiveMutation> mutationList = player.getData(ModAttachments.PLAYER_MUTATION).mutationList();
            
            for (LiveMutation liveMutation : mutationList) {
                Mutation mutation = UponAWorld.getRegistry().get(liveMutation.id());
                
                if (!mutation.naturalHealing(player)) return;
            }
        }
        
        player.heal(heal);
    }
}
