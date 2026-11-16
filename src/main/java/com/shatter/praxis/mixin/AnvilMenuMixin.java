package com.shatter.praxis.mixin;

import com.shatter.praxis.tier.TierMerge;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(AnvilMenu.class)
public class AnvilMenuMixin {

    @Shadow
    @Final
    private DataSlot cost;

    @Inject(method = "createResult", at = @At("RETURN"))
    private void praxis$mergeTiers(CallbackInfo ci) {
        AnvilMenu menu = (AnvilMenu) (Object) this;

        ItemStack left = menu.getSlot(0).getItem();
        ItemStack right = menu.getSlot(1).getItem();
        Slot resultSlot = menu.getSlot(2);
        ItemStack result = resultSlot.getItem();

        if (!result.isEmpty()) {
            TierMerge.apply(left, right, result);
            return;
        }

        ItemStack merged = TierMerge.createUnchanged(left, right);
        if (!merged.isEmpty()) {
            resultSlot.set(merged);
            this.cost.set(TierMerge.UNCHANGED_COST);
        }
    }
}