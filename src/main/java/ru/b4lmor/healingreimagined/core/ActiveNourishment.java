package ru.b4lmor.healingreimagined.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.entity.LivingEntity;
import ru.b4lmor.healingreimagined.api.NourishmentEffect;

/** An effect that is currently being spread over time on some entity. */
final class ActiveNourishment {
    static final Codec<ActiveNourishment> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            NourishmentEffect.CODEC.fieldOf("effect").forGetter(a -> a.effect),
            Codec.INT.optionalFieldOf("elapsed", 0).forGetter(a -> a.elapsed),
            Codec.INT.optionalFieldOf("applied", 0).forGetter(a -> a.applied)
    ).apply(instance, ActiveNourishment::new));

    private final NourishmentEffect effect;
    private int elapsed;
    /** Tick up to which the effect has already been applied. */
    private int applied;

    ActiveNourishment(NourishmentEffect effect, int elapsed, int applied) {
        this.effect = effect;
        this.elapsed = elapsed;
        this.applied = applied;
    }

    /** @return true when the effect is finished */
    boolean tick(LivingEntity entity) {
        int duration = Math.max(1, effect.duration());
        elapsed++;
        boolean done = elapsed >= duration;
        if (done || elapsed % Math.max(1, effect.interval()) == 0) {
            float portion = (elapsed - applied) / (float) duration;
            applied = elapsed;
            if (portion > 0.0F) {
                effect.apply(entity, portion);
            }
        }
        return done;
    }

    /** Applies everything that is left right now. */
    void flush(LivingEntity entity) {
        int duration = Math.max(1, effect.duration());
        float portion = (duration - applied) / (float) duration;
        applied = duration;
        if (portion > 0.0F) {
            effect.apply(entity, portion);
        }
    }
}
