package dev.merosssany.onceuponaworld.blocks.entity;

import dev.merosssany.onceuponaworld.UponAWorld;
import dev.merosssany.onceuponaworld.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CoreBlockEntity extends BlockEntity {
    public float tick = 0;
    private boolean active;
    private boolean prevActive;
    
    public CoreBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlocks.CORE_BLOCK_ENTITY.get(), pos, blockState);
    }
    
    public static void tick(Level level, BlockPos pos, BlockState state, CoreBlockEntity blockEntity) {
        if (level.isClientSide()) clientTick(level, pos, state, blockEntity);
        else serverTick(level, pos, state, blockEntity);
    }
    
    public static void clientTick(Level level, BlockPos pos, BlockState state, CoreBlockEntity blockEntity) {
        blockEntity.tick++;
    }
    
    public static void serverTick(Level level, BlockPos pos, BlockState state, CoreBlockEntity blockEntity) {
        if (blockEntity.prevActive != blockEntity.isActive()) {
            level.sendBlockUpdated(pos, state, state, 3);
            blockEntity.prevActive = blockEntity.isActive();
        }
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
        setChanged();
    }
    
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        
        tag.putBoolean("Active", active);
    }
    
    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        
        active = tag.getBoolean("Active");
    }
    
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putBoolean("Active", active);
        return tag;
    }
    
    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        super.handleUpdateTag(tag, registries);
        active = tag.getBoolean("Active");
    }
    
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    public ResourceLocation getCore() {
        return ResourceLocation.fromNamespaceAndPath(
                UponAWorld.MODID,
                "textures/entity/test.png"
        );
    }
}
