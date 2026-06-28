package dev.merosssany.onceuponaworld.mixin;

import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.attachment.LiveMutation;
import dev.merosssany.onceuponaworld.attachment.ModAttachments;
import dev.merosssany.onceuponaworld.mutations.Mutation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "getMaxAirSupply", at = @At("HEAD"), cancellable = true)
    public void onceuponaworld$changeMaxAirSupply(CallbackInfoReturnable<Integer> cir) {
        Entity entity = (Entity) (Object) this;
        
        if (entity instanceof Player player) {
            if (player instanceof ServerPlayer plr) {
                if (plr.connection == null) return;
            }
            
            List<LiveMutation> mutationList = player.getData(ModAttachments.PLAYER_MUTATION).mutationList();
            
            for (LiveMutation liveMutation : mutationList) {
                Mutation mutation = UponAWorld.getRegistry().get(liveMutation.id());
                if (mutation == null) continue;
                
                int air = mutation.maxAir(player, liveMutation.lvl());
                if (air == -1) continue;
                
                cir.setReturnValue(air);
                return;
            }
        }
    }
}
