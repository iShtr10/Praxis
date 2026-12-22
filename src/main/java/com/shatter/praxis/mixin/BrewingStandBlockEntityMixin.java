package com.shatter.praxis.mixin;

import com.shatter.praxis.buff.BrewingSpeed;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BrewingStandBlockEntity.class)
public class BrewingStandBlockEntityMixin {

    @Shadow private int brewTime;

    @Unique
    private double praxis$extraProgress;

    @Inject(method = "serverTick", at = @At("HEAD"))
    private static void praxis$speedUpBrewing(ServerLevel level, BlockPos pos, BlockState state, BrewingStandBlockEntity entity, CallbackInfo ci) {
        ((BrewingStandBlockEntityMixin) (Object) entity).praxis$advance(level, pos);
    }

    @Unique
    private void praxis$advance(Level level, BlockPos pos) {
        if (brewTime <= 1) {
            praxis$extraProgress = 0.0;
            return;
        }

        praxis$extraProgress += BrewingSpeed.bonusAt(level, pos);
        int extra = (int) praxis$extraProgress;

        if (extra > 0) {
            praxis$extraProgress -= extra;
            brewTime = Math.max(1, brewTime - extra);
        }
    }
}