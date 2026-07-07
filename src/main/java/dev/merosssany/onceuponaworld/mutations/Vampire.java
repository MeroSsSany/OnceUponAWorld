package dev.merosssany.onceuponaworld.mutations;

import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.osmiumlib.events.PlayerNaturalHealingEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Objects;

import static dev.merosssany.onceuponaworld.mutations.MutationStorage.getMutationLevel;
import static dev.merosssany.onceuponaworld.mutations.MutationStorage.isMutated;

public class Vampire extends Mutation {
    public static final ResourceLocation VAMPIRIC_SPEED_MODIFIER =
            ResourceLocation.fromNamespaceAndPath(UponAWorld.MODID, "vampire_speed");
    
    public Vampire() {
        super("vampire", "Bloodthirst");
    }
    
    @Override
    public void apply(Level level, Player player, int lvl) {
    
    }
    
    @Override
    public void clear(Player player) {
        Objects.requireNonNull(player.getAttribute(Attributes.MOVEMENT_SPEED)).removeModifier(VAMPIRIC_SPEED_MODIFIER);
    }
    
    @SubscribeEvent
    public void onPlayerNaturalHealing(PlayerNaturalHealingEvent event) {
        Player player = event.getEntity();
        
        if (isMutated(player, name)) {
            event.setCanceled(false);
        }
    }
    
    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        int level = getMutationLevel(player, name);
        
        if (level > 0) {
            player.getFoodData().setFoodLevel(16);
            BlockPos blockPos = player.blockPosition();
            int lightLevel = player.level().getBrightness(LightLayer.SKY, blockPos);
            
            if (player.level().isDay() && player.level().canSeeSky(blockPos)) {
                player.setRemainingFireTicks(20);
            }
            
            AttributeInstance instance = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (instance == null) return;
            
            AttributeInstance speedAttribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speedAttribute != null) {
                if (player.level().isNight() && lightLevel > 0) {
                    speedAttribute.addOrUpdateTransientModifier(new AttributeModifier(
                            VAMPIRIC_SPEED_MODIFIER, 0.25f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    ));
                } else {
                    speedAttribute.removeModifier(VAMPIRIC_SPEED_MODIFIER);
                }
            }
        }
    }
    
    @SubscribeEvent
    public void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            int lvl = getMutationLevel(player, name);
            
            if (lvl > 0) {
                if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
                    event.setAmount(event.getOriginalAmount() * 2);
                }
            }
        }
    }
    
    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent.Post event) {
        Entity source = event.getSource().getEntity();
        
        if (source instanceof Player player) {
            int lvl = getMutationLevel(player, name);
            
            if (lvl > 0) {
                player.heal(Math.min(event.getEntity().getHealth(),(event.getNewDamage() + lvl) * 0.5f));
            }
        }
    }
    
    @Override
    public Object getClientEventListener() {
        return new ClientListener();
    }
    
    public static class ClientListener {
        @SubscribeEvent
        public void onRenderGuiLayer(RenderGuiLayerEvent.Pre event) {
            if (!isMutated(Minecraft.getInstance().player, "vampire")) return;
            
            if (event.getName().getPath().equals("food_level")) {
                event.setCanceled(true);
            }
        }
    }
}
