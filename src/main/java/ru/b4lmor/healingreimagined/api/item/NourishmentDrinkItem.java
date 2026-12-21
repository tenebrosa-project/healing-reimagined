package ru.b4lmor.healingreimagined.api.item;

import org.jetbrains.annotations.Nullable;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ItemLike;
import ru.b4lmor.healingreimagined.api.Nourishment;

/** Same as {@link NourishmentItem}, but with the drinking animation and sounds. */
public class NourishmentDrinkItem extends NourishmentItem {
    public NourishmentDrinkItem(Properties properties, Nourishment nourishment) {
        super(properties, nourishment);
    }

    public NourishmentDrinkItem(Properties properties, Nourishment nourishment, float consumeSeconds, @Nullable ItemLike remainder) {
        super(properties, nourishment, consumeSeconds, remainder);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public SoundEvent getDrinkingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public SoundEvent getEatingSound() {
        return SoundEvents.GENERIC_DRINK;
    }
}
