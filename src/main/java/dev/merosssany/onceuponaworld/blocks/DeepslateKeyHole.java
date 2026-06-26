package dev.merosssany.onceuponaworld.blocks;

import com.mojang.serialization.MapCodec;
import dev.merosssany.onceuponaworld.blocks.entity.DeepslateKeyHoleEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

public class DeepslateKeyHole extends BaseEntityBlock {
    public static final MapCodec<DeepslateKeyHole> CODEC = simpleCodec(DeepslateKeyHole::new);
    
    public DeepslateKeyHole(Properties properties) {
        super(properties);
    }
    
    public static DeepslateKeyHole create() {
        return new DeepslateKeyHole(Properties.ofFullCopy(Blocks.DEEPSLATE_BRICKS));
    }
    
    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }
    
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
    
    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new DeepslateKeyHoleEntity(pos, state);
    }
    
    @Override
    protected @NotNull ItemInteractionResult useItemOn(@NotNull ItemStack item, @NotNull BlockState state, Level level, @NotNull BlockPos pos, @NotNull Player plr, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        BlockEntity entity = level.getBlockEntity(pos);
        
        if (entity instanceof DeepslateKeyHoleEntity keyhole) {
            if (keyhole.getKey().equals(BuiltInRegistries.ITEM.getKey(item.getItem()).toString()) && !keyhole.isUnlocked()) {
                
                if (!level.isClientSide()) {
                    Set<BlockPos> visited = new HashSet<>();
                    unlock(level, pos, keyhole.getBlockId(), 0, visited);
                    keyhole.setUnlocked(true);
                    visited.clear();
                    
                    if (!plr.getAbilities().instabuild) {
                        item.shrink(1);
                    }
                }
                
                return ItemInteractionResult.SUCCESS;
            }
        }
        
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    
    private void unlock(Level level, BlockPos pos, String blockId, int iter, Set<BlockPos> visited) {
        if (iter >= 100) return;
        if (visited.contains(pos)) return;
        visited.add(pos);
        
        ResourceLocation location = ResourceLocation.parse(blockId);
        Block targetBlock = BuiltInRegistries.BLOCK.get(location);
        
        if (targetBlock != Blocks.AIR) {
            for (Direction direction : Direction.values()) {
                BlockPos search = pos.relative(direction);
                if (visited.contains(search)) continue;
                
                BlockState currentNeighborState = level.getBlockState(search);
                if (currentNeighborState.is(targetBlock)) {
                    unlock(level, search, blockId, iter + 1, visited);
                    level.destroyBlock(search, false, null);
                }
            }
        }
    }
}
