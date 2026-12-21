package ru.b4lmor.healingreimagined.api;

import com.mojang.serialization.MapCodec;

/**
 * Registry entry describing how a {@link NourishmentEffect} is (de)serialized.
 *
 * @param codec map codec of the effect, WITHOUT the {@code "type"} field (it is added by {@link NourishmentEffect#CODEC})
 */
public record NourishmentEffectType<T extends NourishmentEffect>(MapCodec<T> codec) {
}
