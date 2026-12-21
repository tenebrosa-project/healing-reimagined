package ru.b4lmor.healingreimagined.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import ru.b4lmor.healingreimagined.Config;

/**
 * Switches the hunger system off (config {@code disableHunger}, on by default):
 * <ul>
 *     <li>food level is pinned to full, so sprinting always works and nothing ever starves,</li>
 *     <li>eating does not touch the food bar, exhaustion is ignored,</li>
 *     <li>vanilla natural regeneration (which lived in {@code FoodData.tick}) is gone,</li>
 *     <li>{@code needsFood()} is always true, so any food can be eaten at any time.</li>
 * </ul>
 */
@Mixin(FoodData.class)
public abstract class FoodDataMixin {
    @Shadow
    private int foodLevel;
    @Shadow
    private float saturationLevel;
    @Shadow
    private float exhaustionLevel;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void healingreimagined$tick(Player player, CallbackInfo ci) {
        if (Config.hungerDisabled()) {
            this.foodLevel = 20;
            this.saturationLevel = 5.0F;
            this.exhaustionLevel = 0.0F;
            ci.cancel();
        }
    }

    @Inject(method = "eat(IF)V", at = @At("HEAD"), cancellable = true)
    private void healingreimagined$eat(int nutrition, float saturationModifier, CallbackInfo ci) {
        if (Config.hungerDisabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "addExhaustion", at = @At("HEAD"), cancellable = true)
    private void healingreimagined$addExhaustion(float exhaustion, CallbackInfo ci) {
        if (Config.hungerDisabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "needsFood", at = @At("HEAD"), cancellable = true)
    private void healingreimagined$needsFood(CallbackInfoReturnable<Boolean> cir) {
        if (Config.hungerDisabled()) {
            cir.setReturnValue(true);
        }
    }
}
