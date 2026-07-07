package dev.merosssany.onceuponaworld.mutations;

import dev.merosssany.onceuponaworld.registry.ModDamageTypes;
import dev.merosssany.osmiumlib.events.LivingShouldSwimInLiquidEvent;
import dev.merosssany.osmiumlib.events.LivingSwimSpeedEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FogType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import static dev.merosssany.onceuponaworld.mutations.MutationStorage.getMutationLevel;
import static dev.merosssany.onceuponaworld.mutations.MutationStorage.isMutated;

public class Emberborn extends Mutation {
    
    public Emberborn() {
        super("emberborn", "Emberborn");
    }
    
    @Override
    public void apply(Level level, Player player, int lvl) {
    
    }
    
    @Override
    public void clear(Player player) {
    
    }
    
    @SubscribeEvent
    public void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        Entity source = event.getSource().getEntity();
        
        // Emberborn gets hit
        if (target instanceof Player player) {
            if (isMutated(player, name)) {
                
                // Fire damage
                if (event.getSource().is(DamageTypeTags.IS_FIRE)) event.setCanceled(true); // no damage
                
                // Emberborn gets hit by a player
                if (source instanceof Player sourcePlayer) {
                    if (isMutated(sourcePlayer, "leviathan") || isMutated(sourcePlayer, "pelagic")) {
                        float damage = event.getOriginalAmount() * 1.5f;
                        if (Float.isFinite(damage)) {
                            event.setAmount(damage);
                        }
                    }
                }
            }
        }
        
        if (source instanceof Player player) {
            int lvl = getMutationLevel(player, name);
            
            if (lvl > 0) {
                if (!target.isOnFire()) target.setRemainingFireTicks((int) (source.getRemainingFireTicks() * 1.5f));
            }
        }
    }
    
    @SubscribeEvent
    public void onPlayerInteractLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) return;
        
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        BlockPos pos = event.getPos();
        Level level = player.level();
        Direction face = event.getFace();
        
        if (level.isClientSide()) return;
        if (stack.isEmpty()) {
            if (isMutated(player, name) && player.isOnFire()) {
                BlockState state = level.getBlockState(pos);
                if (state.isFlammable(level, pos, face)) {
                    BlockPos firePos = pos.relative(face);
                    BlockState fire = FireBlock.getState(level, firePos);
                    level.setBlockAndUpdate(firePos, fire);
                    event.setCanceled(true);
                }
            }
        }
    }
    
    @SubscribeEvent
    public void onLivingChangeTarget(LivingChangeTargetEvent event) {
        LivingEntity mob = event.getEntity();
        LivingEntity target = event.getOriginalAboutToBeSetTarget();
        
        if (target instanceof Player player) {
            if (isMutated(player, name)) {
                if (mob instanceof AbstractPiglin) {
                    if (mob.getLastHurtByMob() == player) return;
                    event.setCanceled(true); // piglins do not target Emberborn, at least if they didn't hit them...
                }
            }
        }
    }
    
    @SubscribeEvent
    public void onLivingSwimSpeed(LivingSwimSpeedEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (isMutated(player, name)) {
                event.setShouldSwimFaster(true);
                event.setCanceled(true);
            }
        }
    }
    
    @SubscribeEvent
    public void onLivingShouldSwimInLiquid(LivingShouldSwimInLiquidEvent event) {
        if (event.getFluidType() == Fluids.LAVA.getFluidType()) {
            if (event.getEntity() instanceof Player player) {
                if (isMutated(player, name)) {
                    event.setShouldSwim(true);
                    event.setCanceled(true);
                }
            }
        }
    }
    
    @SubscribeEvent
    public void onPlayerTickPre(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        Level level = player.level();
        
        if (isMutated(player, name)) {
            BlockPos pos = player.blockPosition();
            var biomeHolder = level.getBiome(pos);
            boolean coldEnoughToSnow = biomeHolder.value().coldEnoughToSnow(pos);
            
            // Freeze in cold biomes
            boolean shouldFreeze = coldEnoughToSnow && level.canSeeSky(pos);
            
            if (shouldFreeze) {
                player.setIsInPowderSnow(true);
            }
        }
    }
    
    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        Level level = player.level();
        int lvl = getMutationLevel(player, name);
        
        if (lvl > 0) {
            BlockPos pos = player.blockPosition();
            var biomeHolder = level.getBiome(pos);
            boolean coldEnoughToSnow = biomeHolder.value().coldEnoughToSnow(pos);
            var damageTypeRegistry = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE);
            
            // Dissolve in water
            if (player.isInWaterOrBubble()) {
                if (player.tickCount % 20 == 0) {
                    var holder = damageTypeRegistry.getOrThrow(ModDamageTypes.DISSOLVED_IN_WATER);
                    player.hurt(new DamageSource(holder), lvl);
                }
            }
            
            // Dissolve in rain
            if (!coldEnoughToSnow && level.isRaining() && level.canSeeSky(pos)) {
                if (player.tickCount % 10 == 0) {
                    var holder = damageTypeRegistry.getOrThrow(ModDamageTypes.DISSOLVED_IN_RAIN);
                    player.hurt(new DamageSource(holder), lvl);
                }
            }
        }
    }
    
    @Override
    public Object getClientEventListener() {
        return new ClientEventListener(this);
    }
    
    public static class ClientEventListener {
        private final Emberborn emberborn;
        
        public ClientEventListener(Emberborn emberborn) {
            this.emberborn = emberborn;
        }
        
        @SubscribeEvent
        public void onViewportRenderFog(ViewportEvent.RenderFog event) {
            LocalPlayer player = Minecraft.getInstance().player;
            int lvl = getMutationLevel(player, emberborn.name);
            
            if (lvl > 0) {
                if (event.getType() == FogType.LAVA) {
                    event.setNearPlaneDistance(1);
                    int distance = 5 + (5 * lvl);
                    event.setFarPlaneDistance(Math.min(distance, Minecraft.getInstance().gameRenderer.getRenderDistance()));
                    event.setCanceled(true);
                }
            }
        }
    }
}
