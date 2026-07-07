package dev.merosssany.onceuponaworld.mutations;

import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.osmiumlib.events.MaxAirSupplyEntityEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import static dev.merosssany.onceuponaworld.mutations.MutationStorage.getMutationLevel;
import static dev.merosssany.onceuponaworld.mutations.MutationStorage.isMutated;

public class Leviathan extends Mutation {
    private static final ResourceLocation SWIMMING_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(UponAWorld.MODID, "mutation_leviathan_swim");
    private static final ResourceLocation MINING_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(UponAWorld.MODID, "mutation_leviathan_mining");
    
    public static final double SWIM_VALUE_PER_LVL = 1.566D;
    public static final double BASE_MINUTES_UNDERWATER = 5;
    public static final double MINUTES_PER_LVL = 5;
    public static final double TIME_TO_REFILL = 10;
    
    public static final double FALL_DAMAGE_PENALTY = 0;
    public static final double DAMAGE_PENALTY_PER_LEVEL = 0.5;
    public static final double FIRE_DAMAGE_PENALTY = 1.5;
    public static final double LAND_PENALTY_MULTIPLIER = 2;
    public static final double LAND_PENALTY_PER_LEVEL = 1;
    public static final double WATER_DAMAGE_MULTIPLIER = 3;
    public static final double WATER_DAMAGE_PER_LEVEL = 1;
    public static final double SLOWNESS_MULTIPLIER = 0.75;
    
    public static final TagKey<Item> RAW_FISH = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "foods/raw_fish"));
    public static final TagKey<Item> COOKED_FISH = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "foods/cooked_fish"));
    
    public Leviathan() {
        super("leviathan", "Leviathan");
    }
    
    @Override
    public void apply(Level level, Player player, int lvl) {
        AttributeInstance instance = player.getAttribute(NeoForgeMod.SWIM_SPEED);
        
        if (instance != null) {
            double maxBoost = SWIM_VALUE_PER_LVL * lvl;
            double totalWeightPenalty = 0.0D;
            
            // Loop through standard armor slots safely
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                    ItemStack stack = player.getItemBySlot(slot);
                    ItemAttributeModifiers modifiers = stack.getAttributeModifiers();
                    
                    if (modifiers != null) {
                        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
                            if (entry.attribute().is(Attributes.ARMOR)) {
                                double armorValue = entry.modifier().amount();
                                
                                // Define how restrictive each slot naturally is (percentage modifier per armor point)
                                double slotFactor = switch (slot) {
                                    case CHEST -> 0.025D; // 2.5% penalty per armor point
                                    case LEGS -> 0.04D; // 4% penalty per armor point
                                    case FEET -> 0.02D; // 2% penalty per armor point
                                    case HEAD -> 0.01D; // 1% penalty per armor point
                                    default -> 0.00D;
                                };
                                
                                totalWeightPenalty += (armorValue * slotFactor * SLOWNESS_MULTIPLIER);
                            }
                        }
                    }
                }
            }
            
            // Clamp total speed reduction so heavy gear cannot drag them below a 90% penalty (keeps mobility functional)
            totalWeightPenalty = Math.min(0.90D, totalWeightPenalty);
            double targetBoost = maxBoost * (1.0D - totalWeightPenalty) - 1;
            
            AttributeModifier existing = instance.getModifier(SWIMMING_MODIFIER_ID);
            
            if (existing != null && existing.amount() == targetBoost) {
                return;
            }
            
            if (existing != null) {
                instance.removeModifier(SWIMMING_MODIFIER_ID);
            }
            
            AttributeModifier modifier = new AttributeModifier(SWIMMING_MODIFIER_ID, targetBoost, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            instance.addPermanentModifier(modifier);
        }
        
        AttributeInstance miningInstance = player.getAttribute(Attributes.SUBMERGED_MINING_SPEED);
        
        if (miningInstance != null) {
            AttributeModifier existingMining = miningInstance.getModifier(MINING_MODIFIER_ID);
            double targetMiningBoost = 8.0D;
            
            if (existingMining == null || existingMining.amount() != targetMiningBoost) {
                if (existingMining != null) miningInstance.removeModifier(MINING_MODIFIER_ID);
                
                miningInstance.removeModifier(MINING_MODIFIER_ID);
                miningInstance.addTransientModifier(
                        new AttributeModifier(
                                MINING_MODIFIER_ID,
                                targetMiningBoost,
                                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )
                );
            }
            
        }
    }
    
    @Override
    public void clear(Player player) {
        AttributeInstance swimSpeed = player.getAttribute(NeoForgeMod.SWIM_SPEED);
        AttributeInstance miningSpeed = player.getAttribute(Attributes.SUBMERGED_MINING_SPEED);
        
        swimSpeed.removeModifier(SWIMMING_MODIFIER_ID);
        miningSpeed.removeModifier(MINING_MODIFIER_ID);
    }
    
    @Override
    public Object getClientEventListener() {
        return new ClientListener();
    }
    
    @SubscribeEvent
    public void onLivingBreathe(LivingBreatheEvent event) {
        Entity entity = event.getEntity();
        
        if (entity instanceof Player player) {
            int level = getMutationLevel(player, name);
            if (level > 0) {
                event.setRefillAirAmount((int) (maxAir(level) / (TIME_TO_REFILL * 20)));
            }
        }
    }
    
    public int maxAir(int lvl) {
        if (lvl <= 0) return -1;
        return (int) ((1200 * BASE_MINUTES_UNDERWATER) + ((1200 * MINUTES_PER_LVL) * (lvl - 1)));
    }
    
    @SubscribeEvent
    public void onMaxAirSupplyEntity(MaxAirSupplyEntityEvent event) {
        if (event.getEntity() instanceof Player player) {
            int level = getMutationLevel(player, name);
            
            if (level > 0) {
                event.setNewOxygen(maxAir(level));
            }
        }
    }
    
    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!isMutated(player, name)) return;
        if (player.level().isClientSide) return;
        apply(player.level(), player, getMutationLevel(player, name));
    }
    
    @SubscribeEvent
    public void onLivingEntityUseItem(LivingEntityUseItemEvent.Finish event) {
        ItemStack item = event.getItem();
        LivingEntity entity = event.getEntity();
        
        if (entity.level().isClientSide) return;
        if (!item.has(DataComponents.FOOD)) return;
        
        if (entity instanceof Player player) {
            if (getMutationLevel(player, name) == 0) return;
            FoodData stomach = player.getFoodData();
            
            if (item.is(RAW_FISH)) {
                float saturation = Math.min(
                        stomach.getFoodLevel(),
                        stomach.getSaturationLevel() + 4
                );
                
                stomach.setSaturation(saturation);
                
            } else if (item.is(COOKED_FISH)) {
                float saturation = Math.min(
                        stomach.getFoodLevel(),
                        stomach.getSaturationLevel() + 2
                );
                
                stomach.setSaturation(saturation);
            } else {
                stomach.addExhaustion(3.0F);
                
                var foodProps = item.get(DataComponents.FOOD);
                if (foodProps != null) {
                    
                    int correctedFood = Math.max(0, stomach.getFoodLevel() - foodProps.nutrition());
                    stomach.setFoodLevel(correctedFood);
                    
                    float saturationGained = foodProps.nutrition() * foodProps.saturation() * 2.0F;
                    float correctedSat = Math.max(0.0F, stomach.getSaturationLevel() - saturationGained);
                    stomach.setSaturation(correctedSat);
                }
            }
        }
    }
    
    @SubscribeEvent
    public void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) || event.getSource().typeHolder().is(DamageTypes.GENERIC_KILL) || event.getSource().typeHolder().is(DamageTypes.GENERIC)) {
            return;
        }
        
        Entity source = event.getSource().getEntity();
        Entity target = event.getEntity();
        float damage = event.getAmount();
        
        // Leviathan getting hit
        if (target instanceof Player player) {
            int level = getMutationLevel(player, name);
            if (level > 0) {
                if (!player.isEyeInFluidType(NeoForgeMod.WATER_TYPE.value())) {
                    double penalty = LAND_PENALTY_MULTIPLIER + (LAND_PENALTY_PER_LEVEL * (level - 1));
                    
                    // Leviathan taking fall/fire damage
                    if (event.getSource().is(DamageTypeTags.IS_FALL)) {
                        penalty += FALL_DAMAGE_PENALTY + (DAMAGE_PENALTY_PER_LEVEL * (level - 1));
                    } else if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
                        penalty += FIRE_DAMAGE_PENALTY + (DAMAGE_PENALTY_PER_LEVEL * (level - 1));
                    }
                    
                    
                    if (Float.isFinite(damage) && damage < 1_000_000F) {
                        event.setAmount(damage * (float) penalty);
                    }
                }
                
            }
        }
        
        // Leviathan hits an entity
        if (source instanceof Player player) {
            int level = getMutationLevel(player, name);
            if (level > 0) {
                if (!target.isInWaterOrBubble()) return;
                
                double waterBonus = WATER_DAMAGE_MULTIPLIER + (WATER_DAMAGE_PER_LEVEL * (level - 1));
                if (Float.isFinite(damage) && damage < 1_000_000F) {
                    event.setAmount(damage * (float) waterBonus);
                }
            }
        }
    }
    
    public static class ClientListener {
        
        @SubscribeEvent
        public void onRenderFog(ViewportEvent.RenderFog event) {
            Player player = Minecraft.getInstance().player;
            if (player == null) return;
            int level = getMutationLevel(player, "leviathan");
            if (level <= 0) return;
            
            if (event.getCamera().getFluidInCamera() == FogType.WATER) {
                
                // Vanilla water fog usually starts around 0.05F and ends at ~15.0F.
                // Setting the end distance to 120+ gives them pure, unobstructed ocean clarity.
                event.setNearPlaneDistance(1);
                event.setFarPlaneDistance(Math.min(Minecraft.getInstance().gameRenderer.getRenderDistance(), 40 + (level * 30.0F)));
                
                event.setCanceled(true);
            }
        }
    }
}