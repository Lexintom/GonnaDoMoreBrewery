package com.lex.mixin;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.brewery.core.block.BeverageBlock;
import net.satisfy.herbalbrews.core.blocks.TeaCupBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockMixin {

    @Shadow
    public abstract Block getBlock();

    @Inject(
            method = {
                    "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;"
                            + "Lnet/minecraft/core/BlockPos;)"
                            + "Lnet/minecraft/world/phys/shapes/VoxelShape;",
                    "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;"
                            + "Lnet/minecraft/core/BlockPos;"
                            + "Lnet/minecraft/world/phys/shapes/CollisionContext;)"
                            + "Lnet/minecraft/world/phys/shapes/VoxelShape;"
            },
            at = @At("HEAD"),
            cancellable = true
    )
    private void morebrewery$removeBeverageCollision(
            CallbackInfoReturnable<VoxelShape> cir
    ) {
        if (getBlock() instanceof BeverageBlock) {
            cir.setReturnValue(Shapes.empty());
        }
        if (getBlock() instanceof TeaCupBlock) {
            cir.setReturnValue(Shapes.empty());
        }
    }
}