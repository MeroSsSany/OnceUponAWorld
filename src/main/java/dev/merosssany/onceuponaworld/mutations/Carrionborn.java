package dev.merosssany.onceuponaworld.mutations;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.TickTask;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import static dev.merosssany.onceuponaworld.mutations.Leviathan.RAW_FISH;
import static dev.merosssany.onceuponaworld.mutations.MutationStorage.getMutationLevel;

public class Carrionborn extends Mutation {
    public static final TagKey<Item> RAW_MEAT = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "foods/raw_meat"));
    public static final TagKey<Item> ROTTEN_FLESH = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "foods/rotten_flesh"));
    public static final TagKey<Item> FOOD_POISONING = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "foods/food_poisoning"));
    
    public Carrionborn() {
        super("carrionborn", "Carrionborn");
    }
    
    @Override
    public void apply(Level level, Player player, int lvl) {
    }
    
    @Override
    public void clear(Player player) {
    }
    
    @SubscribeEvent
    public void onLivingEntityUseItem(LivingEntityUseItemEvent.Finish event) {
        LivingEntity entity = event.getEntity();
        ItemStack stack = event.getItem();
        
        if (!stack.has(DataComponents.FOOD)) return;
        
        if (entity instanceof Player player) {
            int level = getMutationLevel(player, name);
            
            if (level > 0) {
                var food = stack.get(DataComponents.FOOD);
                FoodData foodData = player.getFoodData();
                
                if (stack.is(RAW_MEAT) || stack.is(RAW_FISH) || stack.is(ROTTEN_FLESH) || stack.is(FOOD_POISONING)) {
                    if (!player.level().isClientSide() && player.level().getServer() != null) {
                        for (FoodProperties.PossibleEffect effect : food.effects()) {
                            player.removeEffect(effect.effect().getEffect());
                        }
                    }
                    
                    foodData.setSaturation(foodData.getSaturationLevel() + 4.0F);
                } else {
                    float originalSaturationModifier = food.saturation();
                    int nutrition = food.nutrition();
                    float exactSaturationGained = nutrition * originalSaturationModifier * 2.0F;
                    foodData.setSaturation(foodData.getSaturationLevel() - (exactSaturationGained / 2.0F));
                }
            }
        }
    }
    
    @SubscribeEvent
    public void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        Entity source = event.getSource().getEntity();
        
        // Carrionborn gets hit
        if (target instanceof Player player) {
            int level = getMutationLevel(player, name);
            if (level > 0) {
                // Poison damage
                if (event.getSource().is(Tags.DamageTypes.IS_POISON)) {
                    event.setCanceled(true);
                }
                // Fire damage
                else if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
                    event.setAmount(event.getOriginalAmount() * 2);
                }
            }
        }
        
        // Carrionborn hits an entity
        if (source instanceof Player player) {
            if (getMutationLevel(player, name) == 0) return;
            if (!target.isInvertedHealAndHarm()) { // Is non-undead?
                event.setAmount(event.getOriginalAmount() * 2);
            }
        }
    }
    
    @SubscribeEvent
    public void onEffectTickCheck(MobEffectEvent.Applicable event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            int level = getMutationLevel(player, name);
            if (level == 0) return;
            
            // Regeneration
            if (event.getEffectInstance().getEffect() == MobEffects.REGENERATION) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            }
            
            // Instant Health
            if (event.getEffectInstance().getEffect() == MobEffects.HEAL) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
                int amp = event.getEffectInstance().getAmplifier() + 1;
                player.level().getServer().tell(new TickTask(0, () -> {
                    player.hurt(player.damageSources().magic(), 2.0F * amp);
                }));
            }
            
            // Instant Harming
            if (event.getEffectInstance().getEffect() == MobEffects.HARM) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
                int amp = event.getEffectInstance().getAmplifier() + 1;
                player.level().getServer().tell(new TickTask(0, () -> player.heal(2.0F * amp)));
            }
        }
    }
    
    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        int lvl = getMutationLevel(player, name);
        
        if (lvl > 0) {
            if (!player.isInWater()) return;
            
            Vec3 velocity = player.getDeltaMovement();
            player.setDeltaMovement(velocity.x, -0.02D, velocity.z);
            
            if (player.isSwimming()) {
                player.setSwimming(false);
            }
        }
    }
    
    @SubscribeEvent
    public void onLivingBreathe(LivingBreatheEvent event) {
        LivingEntity entity = event.getEntity();
        
        if (entity instanceof Player player) {
            if (getMutationLevel(player, name) > 0) {
                event.setCanBreathe(true); // can breathe in water and land
            }
        }
    }
    
    
    @Override
    public Object getClientEventListener() {
        return new CarrionbornClientEvents(this);
    }
    
    public static class CarrionbornClientEvents {
        private final Carrionborn mutation;
        
        public CarrionbornClientEvents(Carrionborn mutation) {
            this.mutation = mutation;
        }
        
        @SubscribeEvent
        public void onMovementInput(MovementInputUpdateEvent event) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) return;
            int level = MutationStorage.getMutationLevel(player, mutation.name);
            
            if (level > 0 && player.isInWater()) {
                if (event.getInput().jumping) {
                    event.getInput().jumping = false;
                }
                
                if (player.isSwimming()) {
                    player.setSwimming(false);
                }
                
                player.setSprinting(false);
            }
        }
    }
}