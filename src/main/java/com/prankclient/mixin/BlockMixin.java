package com.prankclient.mixin;

import com.prankclient.PrankClient;
import com.prankclient.module.XRay;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public class BlockMixin {

    /** XRay: рисуем грани только у руд, остальное скрываем. */
    @Inject(method = "shouldDrawSide(Lnet/minecraft/block/BlockState;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Direction;)Z",
            at = @At("RETURN"), cancellable = true, require = 0)
    private static void prankclient$xray(BlockState state, BlockState otherState, Direction side,
                                         CallbackInfoReturnable<Boolean> cir) {
        if (PrankClient.modules != null && PrankClient.modules.xray.isEnabled()) {
            cir.setReturnValue(XRay.isVisible(state));
        }
    }
}
