package ru.b4lmor.healingreimagined.api;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.item.ItemStack;

/** Implement on your own {@code Item} subclass to define its nourishment in code, without a data component. */
public interface NourishmentProvider {
    /** @return what consuming {@code stack} does, or {@code null} for "nothing" (falls back to data maps / auto conversion) */
    @Nullable
    Nourishment getNourishment(ItemStack stack);
}
