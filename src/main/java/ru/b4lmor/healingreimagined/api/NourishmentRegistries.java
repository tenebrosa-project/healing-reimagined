package ru.b4lmor.healingreimagined.api;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegistryBuilder;
import ru.b4lmor.healingreimagined.HealingReimagined;
import ru.b4lmor.healingreimagined.api.effect.HealthEffect;

/** Registries added by Healing Reimagined. */
public final class NourishmentRegistries {
    /** Key to use with {@code DeferredRegister.create(NourishmentRegistries.EFFECT_TYPE_KEY, modId)}. */
    public static final ResourceKey<Registry<NourishmentEffectType<?>>> EFFECT_TYPE_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(HealingReimagined.MODID, "nourishment_effect_type"));

    /** All known effect types (synced to clients). */
    public static final Registry<NourishmentEffectType<?>> EFFECT_TYPE =
            new RegistryBuilder<>(EFFECT_TYPE_KEY).sync(true).create();

    public static final DeferredRegister<NourishmentEffectType<?>> EFFECT_TYPES =
            DeferredRegister.create(EFFECT_TYPE_KEY, HealingReimagined.MODID);

    /** {@code healingreimagined:health} - restore or drain HP (flat or % of max HP). */
    public static final DeferredHolder<NourishmentEffectType<?>, NourishmentEffectType<HealthEffect>> HEALTH =
            EFFECT_TYPES.register("health", () -> new NourishmentEffectType<>(HealthEffect.CODEC));

    private NourishmentRegistries() {
    }
}
