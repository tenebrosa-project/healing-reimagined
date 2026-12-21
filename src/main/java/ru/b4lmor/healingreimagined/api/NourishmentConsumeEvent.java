package ru.b4lmor.healingreimagined.api;

import java.util.List;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;

/**
 * Posted on {@code NeoForge.EVENT_BUS} (server side) right before a {@link Nourishment} is applied to an entity.
 * Cancel it to stop the whole nourishment, or edit {@link #getEffects()} to add / remove / replace effects.
 */
public class NourishmentConsumeEvent extends LivingEvent implements ICancellableEvent {
    private final List<NourishmentEffect> effects;

    public NourishmentConsumeEvent(LivingEntity entity, List<NourishmentEffect> effects) {
        super(entity);
        this.effects = effects;
    }

    /** Mutable list of the effects that are about to be applied. */
    public List<NourishmentEffect> getEffects() {
        return effects;
    }
}
