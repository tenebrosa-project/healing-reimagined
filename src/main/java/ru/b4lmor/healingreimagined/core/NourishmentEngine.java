package ru.b4lmor.healingreimagined.core;

import net.minecraft.world.entity.LivingEntity;
import ru.b4lmor.healingreimagined.api.NourishmentEffect;

/** Internal: starts and ticks effects. Use {@link ru.b4lmor.healingreimagined.api.NourishmentApi} instead. */
public final class NourishmentEngine {
    private NourishmentEngine() {
    }

    /** Applies an instant effect at once, or schedules a timed one. Server side only. */
    public static void start(LivingEntity entity, NourishmentEffect effect) {
        if (effect.duration() <= 0) {
            effect.apply(entity, 1.0F);
        } else {
            entity.getData(ModContent.ACTIVE).add(entity, new ActiveNourishment(effect, 0, 0));
        }
    }

    /** Advances running effects by one tick. Server side only. */
    public static void tick(LivingEntity entity) {
        if (!entity.hasData(ModContent.ACTIVE)) {
            return;
        }
        ActiveNourishments data = entity.getData(ModContent.ACTIVE);
        if (entity.isAlive()) {
            data.tick(entity);
        }
        if (data.isEmpty()) {
            entity.removeData(ModContent.ACTIVE);
        }
    }
}
