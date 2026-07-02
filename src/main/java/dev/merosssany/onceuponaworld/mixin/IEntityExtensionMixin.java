package dev.merosssany.onceuponaworld.mixin;

import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.attachment.LiveMutation;
import dev.merosssany.onceuponaworld.attachment.ModAttachments;
import dev.merosssany.onceuponaworld.mutations.Mutation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(IEntityExtension.class)
public interface IEntityExtensionMixin {
    @Inject(
            method = "canSwimInFluidType",
            at = @At("HEAD"),
            cancellable = true
    )
    default void onceuponaworld$swimInLava(FluidType type, CallbackInfoReturnable<Boolean> cir) {
        if (type != Fluids.LAVA.getFluidType()) return;
        if (this instanceof Player player) {
            if (player.hasData(ModAttachments.PLAYER_MUTATION)) {
                List<LiveMutation> mutations = player.getData(ModAttachments.PLAYER_MUTATION).mutationList();
                
                for (LiveMutation liveMutation : mutations) {
                    Mutation mutation = UponAWorld.getRegistry().get(liveMutation.id());
                    
                    if (mutation != null && mutation.swimInLava()) {
                        cir.setReturnValue(true);
                        return;
                    }
                }
            }
        }
    }
}
