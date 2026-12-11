package dev.merosssany.onceuponaworld.mutations;

import dev.merosssany.onceuponaworld.registry.ModDamageTypes;
import dev.merosssany.onceuponaworld.renderer.TranslucentBufferSource;
import dev.merosssany.osmiumlib.events.PlayerNaturalHealingEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import static dev.merosssany.onceuponaworld.mutations.MutationStorage.getMutationLevel;
import static dev.merosssany.onceuponaworld.mutations.MutationStorage.isMutated;

public class Umbral extends Mutation {
    public static final double DAMAGE_PER_LEVEL = 1;
    public static final double TIME_REDUCTION_PER_LIGHT = 1;
    public static final double TIME_REDUCTION_MULTIPLIER = 1;
    public static final double HEAL_PER_LEVEL = 1;
    public static final double DAMAGE_BONUS_PER_LEVEL = 2;
    
    public Umbral() {
        super("umbral", "Umbral");
    }
    
    @Override
    public void apply(Level level, Player player, int lvl) {
    
    }
    
    @Override
    public void clear(Player player) {
    
    }
    
    @SubscribeEvent
    public void onPlayerNaturalHealing(PlayerNaturalHealingEvent event) {
        Player player = event.getEntity();
        
        if (isMutated(player, name)) {
            event.setCanceled(true);
        }
    }
    
    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        Level world = player.level();
        int level = getMutationLevel(player, name);
        
        if (level > 0 && !world.isClientSide) {
            player.getFoodData().setFoodLevel(16);
            if (isSafe(player)) {
                if (player.tickCount % 20 == 0) {
                    player.heal((float) (HEAL_PER_LEVEL + ((double) level / 2)));
                }
                
                return;
            }
            
            player.setSprinting(false);
            
            int light = world.getBrightness(LightLayer.BLOCK, player.blockPosition());
            
            if (world.isDay()) {
                light = Math.max(light, world.getBrightness(LightLayer.SKY, player.blockPosition()));
            }
            
            int damage = (int) (DAMAGE_PER_LEVEL * level);
            var damageTypeRegistry = world.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE);
            var holder = damageTypeRegistry.getOrThrow(ModDamageTypes.FADED);
            
            double multiplier = level > 1 ? TIME_REDUCTION_MULTIPLIER * level : 1;
            int reduction = (int) ((TIME_REDUCTION_PER_LIGHT * light) * multiplier);
            int tickTime = Math.max(5, 20 - reduction);
            
            if (player.tickCount % tickTime == 0) {
                player.hurt(new DamageSource(holder), damage);
            }
        }
    }
    
    @SubscribeEvent
    public void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        Entity source = event.getSource().getEntity();
        
        // Umbral gets hit
        if (target instanceof Player player) {
            int level = getMutationLevel(player, name);
            if (level > 0) {
                if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
                    float damage = event.getOriginalAmount() * 5; // a flat * 5, no scaling to level as it's already harsh
                    if (!Float.isFinite(damage)) return; // interesting...
                    event.setAmount(damage);
                }
            }
        }
        
        // Umbral hits
        if (source instanceof Player player) {
            int level = getMutationLevel(player, name);
            if (level > 0) {
                if (isSafe(player)) {
                    float damage = (float) (event.getOriginalAmount() * 5 + (DAMAGE_BONUS_PER_LEVEL * level));
                    if (!Float.isFinite(damage)) return;
                    event.setAmount(damage);
                }
            }
        }
    }
    
    public static boolean isSafe(Player player) {
        Level level = player.level();
        BlockPos pos = player.blockPosition();
        
        int blockLight = level.getBrightness(LightLayer.BLOCK, pos);
        int skyLight = level.getBrightness(LightLayer.SKY, pos);
        boolean hasSkyAtNight = (blockLight == 0) && level.isNight();
        boolean isDark = (blockLight == 0) && (skyLight == 0);
        
        return (hasSkyAtNight || isDark) && (!player.isInWaterOrBubble());
    }
    
    @Override
    public Object getClientEventListener() {
        return new ClientEventListener(this);
    }
    
    public static class ClientEventListener {
        private final Umbral umbral;
        private static boolean renderingTranslucentPlayer;
        
        public ClientEventListener(Umbral umbral) {
            this.umbral = umbral;
        }
        
        @SubscribeEvent
        public void onRenderGuiLayer(RenderGuiLayerEvent.Pre event) {
            LocalPlayer player = Minecraft.getInstance().player;
            
            int level = getMutationLevel(player, umbral.name);
            if (level > 0) {
                if (event.getName().getPath().equals("food_level")) event.setCanceled(true);
            }
        }
        
        @SubscribeEvent
        public void onPlayerTick(PlayerTickEvent.Post event) {
            if (event.getEntity().level().isClientSide) {
                Player player = event.getEntity();
                int level = getMutationLevel(player, umbral.name);
                if (level > 0) {
                    BlockPos pos = player.blockPosition();
                    int blockLight = player.level().getBrightness(LightLayer.BLOCK, pos);
                    int skyLight = player.level().getBrightness(LightLayer.SKY, pos);
                    boolean hasSkyAtNight = (blockLight == 0) && player.level().isNight();
                    boolean isDark = (blockLight == 0) && (skyLight == 0);
                    
                    if (!(hasSkyAtNight || isDark) && !player.isInWaterOrBubble()) {
                        player.setSprinting(false);
                    }
                }
            }
        }
        
        @SubscribeEvent
        public void onRenderLivingPre(RenderLivingEvent.Pre<?, ?> event) {
            if (!(event.getEntity() instanceof Player player)) return;
            if (!(isMutated(player, umbral.name))) return;
            if (renderingTranslucentPlayer) return;
            float fadeProgress = player.getHealth() / player.getMaxHealth();
            
            event.setCanceled(true);
            MultiBufferSource wrapped = new TranslucentBufferSource(event.getMultiBufferSource(), (int) (255 * fadeProgress));
            
            @SuppressWarnings("unchecked")
            LivingEntityRenderer<Player, EntityModel<Player>> renderer =
                    (LivingEntityRenderer<Player, EntityModel<Player>>) event.getRenderer();
            
            renderingTranslucentPlayer = true;
            try {
                float entityYaw = Mth.rotLerp(event.getPartialTick(), player.yRotO, player.getYRot());
                renderer.render(
                        player,
                        entityYaw,
                        event.getPartialTick(),
                        event.getPoseStack(),
                        wrapped,
                        event.getPackedLight()
                );
            } finally {
                renderingTranslucentPlayer = false;
            }
        }
    }
}
