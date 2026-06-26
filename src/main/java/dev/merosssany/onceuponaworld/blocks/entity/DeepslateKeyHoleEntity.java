package dev.merosssany.onceuponaworld.blocks.entity;

import dev.merosssany.onceuponaworld.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class DeepslateKeyHoleEntity extends BlockEntity {
    protected String blockId = "minecraft:deepslate";
    protected String key = "minecraft:diamond";
    private boolean unlocked;
    
    public DeepslateKeyHoleEntity(BlockPos pos, BlockState blockState) {
        super(ModBlocks.DEEPSLATE_KEY_HOLE_ENTITY.get(), pos, blockState);
    }
    
    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        
        tag.putString("BlockId", blockId);
        tag.putString("Key", key);
        tag.putBoolean("Unlocked", unlocked);
    }
    
    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        
        blockId = tag.getString("BlockId");
        key = tag.getString("Key");
        unlocked = tag.getBoolean("unlocked");
    }
    
    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putString("BlockId", blockId);
        tag.putString("Key", key);
        tag.putBoolean("Unlocked", unlocked);
        return tag;
    }
    
    @Override
    public void handleUpdateTag(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.handleUpdateTag(tag, registries);
        blockId = tag.getString("BlockId");
        key = tag.getString("Key");
        unlocked = tag.getBoolean("Unlocked");
    }
    
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    public String getKey() {
        return key;
    }
    
    public void setKey(String key) {
        this.key = key;
        setChanged();
    }
    
    public String getBlockId() {
        return blockId;
    }
    
    public void setBlockId(String blockId) {
        this.blockId = blockId;
        setChanged();
    }
    
    public boolean isUnlocked() {
        return unlocked;
    }
    
    public void setUnlocked(boolean unlocked) {
        this.unlocked = unlocked;
        setChanged();
    }
}
