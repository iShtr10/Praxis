package com.shatter.praxis.mixin;

import com.shatter.praxis.buff.BrewingSpeed;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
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

    // Color rojo y tamaño de la particula
    @Unique
    private static final DustParticleOptions praxis$BUFF_PARTICLE = new DustParticleOptions(0xFF0000, 1.0F);

    @Unique
    private static final int praxis$PARTICLE_INTERVAL = 5;

    @Shadow private int brewTime;

    @Unique
    private double praxis$extraProgress;

    @Inject(method = "serverTick", at = @At("HEAD"))
    private static void praxis$speedUpBrewing(ServerLevel level, BlockPos pos, BlockState state,
                                              BrewingStandBlockEntity entity, CallbackInfo ci) {
        ((BrewingStandBlockEntityMixin) (Object) entity).praxis$advance(level, pos);
    }

    @Unique
    private void praxis$advance(ServerLevel level, BlockPos pos) {
        if (brewTime <= 1) {
            praxis$extraProgress = 0.0;
            return;
        }

        double bonus = BrewingSpeed.bonusAt(level, pos);
        if (bonus <= 0.0) return;

        if (level.getGameTime() % praxis$PARTICLE_INTERVAL == 0) {
            level.sendParticles(praxis$BUFF_PARTICLE,
                    pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5,
                    2, 0.25, 0.15, 0.25, 0.0);
        }

        praxis$extraProgress += bonus;
        int extra = (int) praxis$extraProgress;

        if (extra > 0) {
            praxis$extraProgress -= extra;
            brewTime = Math.max(1, brewTime - extra);
        }
    }
}