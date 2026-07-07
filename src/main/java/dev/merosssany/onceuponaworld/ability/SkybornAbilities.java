package dev.merosssany.onceuponaworld.ability;

import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.mutations.Skyborn;
import dev.merosssany.osmiumlib.util.CompositeAbilityHolder;
import dev.merosssany.osmiumlib.util.IAbility;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import static dev.merosssany.onceuponaworld.mutations.MutationStorage.isMutated;

public class SkybornAbilities  {
    public static CompositeAbilityHolder create(Skyborn skyborn) {
        return new CompositeAbilityHolder.Builder()
                .put(new Boost(skyborn))
                .build();
    }
    
    public static class Boost implements IAbility {
        private final Skyborn skyborn;
        
        public Boost(Skyborn skyborn) {
            this.skyborn = skyborn;
        }
        
        @Override
        public boolean canUse(LivingEntity livingEntity) {
            return canPlayerUse(livingEntity);
        }
        
        public static boolean canPlayerUse(LivingEntity livingEntity) {
            if (!(livingEntity instanceof Player player)) return false;
            if (isMutated(player, "skyborn")) {
                return player.getFoodData().getFoodLevel() > 10 && player.isFallFlying();
            }
            
            return false;
        }
        
        @Override
        public void use(LivingEntity livingEntity) {
            UponAWorld.LOGGER.info("Boost!");
            if (livingEntity instanceof Player player) skyborn.boost(player);
        }
        
        @Override
        public int getExecutionTicks(LivingEntity livingEntity) {
            return 1;
        }
        
        @Override
        public int getCooldownTicks(LivingEntity livingEntity) {
            return 20;
        }
        
        @Override
        public boolean canContinueUsing(LivingEntity livingEntity) {
            return canUse(livingEntity);
        }
    }
}
