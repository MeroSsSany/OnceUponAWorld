package dev.merosssany.onceuponaworld.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.attachment.LiveMutation;
import dev.merosssany.onceuponaworld.attachment.ModAttachments;
import dev.merosssany.onceuponaworld.mutations.Mutation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Redirect(
            method = "aiStep",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/entity/LivingEntity;isInPowderSnow:Z",
                    opcode = Opcodes.GETFIELD
            )
    )
    public boolean onceuponaworld$isFreezing(LivingEntity instance) {
        return instance.isFreezing();
    }
    
    @Inject(
            method = "isInvertedHealAndHarm",
            at = @At("HEAD"),
            cancellable = true
    )
    public void onceuponaworld$invertHeal(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity)(Object)this;
        
        if (entity instanceof Player player) {
            if (player.hasData(ModAttachments.PLAYER_MUTATION)) {
                List<LiveMutation> mutations = player.getData(ModAttachments.PLAYER_MUTATION).mutationList();
                
                for (LiveMutation liveMutation : mutations) {
                    Mutation mutation = UponAWorld.getRegistry().get(liveMutation.id());
                    
                    if (mutation != null) {
                        if (mutation.invertedHealAndHarm(player)) {
                            cir.setReturnValue(true);
                            return;
                        }
                    }
                }
            }
        }
    }
    
    @WrapOperation(
            method = "travel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;isInWater()Z"
            )
    )
    public boolean onceuponaworld$swimInLava(LivingEntity entity, Operation<Boolean> original) {
        if (entity instanceof Player player) {
            if (player.hasData(ModAttachments.PLAYER_MUTATION)) {
                List<LiveMutation> mutations = player.getData(ModAttachments.PLAYER_MUTATION).mutationList();
                
                for (LiveMutation liveMutation : mutations) {
                    Mutation mutation = UponAWorld.getRegistry().get(liveMutation.id());
                    
                    if (mutation != null && entity.isInLava()) {
                        if (mutation.swimInLava()) {
                            return true;
                        }
                    }
                }
            }
        }
        
        return original.call(entity);
    }
    
    @WrapOperation(
            method = "travel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;isInLava()Z"
            )
    )
    public boolean onceuponaworld$speedupInLava(LivingEntity entity, Operation<Boolean> original) {
        if (entity instanceof Player player) {
            if (player.hasData(ModAttachments.PLAYER_MUTATION)) {
                List<LiveMutation> mutations = player.getData(ModAttachments.PLAYER_MUTATION).mutationList();
                
                for (LiveMutation liveMutation : mutations) {
                    Mutation mutation = UponAWorld.getRegistry().get(liveMutation.id());
                    
                    if (mutation != null && entity.isInLava()) {
                        if (mutation.swimInLava()) {
                            return false;
                        }
                    }
                }
            }
        }
        
        return original.call(entity);
    }
}
