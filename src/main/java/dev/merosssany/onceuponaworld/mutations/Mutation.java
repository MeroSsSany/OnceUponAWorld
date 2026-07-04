package dev.merosssany.onceuponaworld.mutations;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;

public abstract class Mutation {
    public final String name;
    public final String displayName;
    
    public Mutation(String name, String displayName) {
        this.name = name;
        this.displayName = displayName;
    }
    
    public int maxAir(Player player, int lvl) {
        return -1;
    }
    
    public boolean naturalHealing(Player player) {
        return true;
    }
    
    public void register(IEventBus bus) {
        bus.register(this);
        if (FMLEnvironment.dist.isClient()) {
            var cls = getClientEventListener();
            if (cls != null) {
                bus.register(cls);
            }
        }
    }
    
    public Object getClientEventListener() {
        return null;
    }
    
    public boolean invertedHealAndHarm(Player player) {
        return false;
    }
    
    public boolean swimInLava() {
        return false;
    }
    
    public void registerAttachments(DeferredRegister<AttachmentType<?>> register) {}
    
    public abstract void apply(Level level, Player player, int lvl);
    public abstract void clear(Player player);
}
