package ru.b4lmor.healingreimagined.api;

import com.mojang.serialization.Codec;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

/**
 * One thing that eating/drinking an item does to the consumer: restore HP, drain HP, restore mana, ...
 * <p>
 * Implementations are usually immutable records. To add your own effect:
 * <ol>
 *     <li>implement this interface (a record with a {@code MapCodec} is the easiest way),</li>
 *     <li>wrap the codec in a {@link NourishmentEffectType} and register it in
 *     {@link NourishmentRegistries#EFFECT_TYPE_KEY} with a {@code DeferredRegister},</li>
 *     <li>use it from code ({@link Nourishment#of}) or from JSON
 *     ({@code "type": "yourmod:your_effect"}).</li>
 * </ol>
 * The engine takes care of spreading the effect over time, saving it with the entity and
 * showing the popup / tooltip, so an effect only has to know how to apply a <i>portion</i> of itself.
 */
public interface NourishmentEffect {
    /** Codec for any registered effect, dispatched on the {@code "type"} field. */
    Codec<NourishmentEffect> CODEC = NourishmentRegistries.EFFECT_TYPE.byNameCodec()
            .dispatch(NourishmentEffect::type, NourishmentEffectType::codec);

    /** The registered type of this effect. Must return the same type the effect is registered under. */
    NourishmentEffectType<?> type();

    /** Total length in ticks the effect is spread over. {@code 0} means "apply everything instantly". */
    int duration();

    /** How often (in ticks) a part of the effect is applied while it is spread over {@link #duration()}. */
    default int interval() {
        return 5;
    }

    /**
     * Applies a share of the effect. Called on the logical server only.
     * <p>
     * {@code portion} is in {@code (0, 1]}; the sum of all portions given to one effect instance is exactly {@code 1}.
     * For an instant effect it is called once with {@code 1}. So "restore 10 mana over 100 ticks" is simply
     * {@code addMana(entity, 10 * portion)}.
     */
    void apply(LivingEntity entity, float portion);

    /**
     * Short coloured text shown as a popup above the hotbar and in the item tooltip, e.g. {@code "+5 HP"}.
     * Put the colour in the component's style. May be evaluated on the client (tooltips), so don't touch the world.
     */
    Component describe();
}
