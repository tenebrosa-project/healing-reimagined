package ru.b4lmor.healingreimagined.core;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;

import net.minecraft.world.entity.LivingEntity;

/** Attachment holding every effect that is still running on an entity. */
public final class ActiveNourishments {
    /** Safety cap: when exceeded, the oldest effect is applied instantly instead of being spread. */
    private static final int MAX_ACTIVE = 128;

    static final Codec<ActiveNourishments> CODEC = ActiveNourishment.CODEC.listOf()
            .xmap(ActiveNourishments::new, ActiveNourishments::snapshot);

    private final List<ActiveNourishment> active;

    public ActiveNourishments() {
        this.active = new ArrayList<>();
    }

    private ActiveNourishments(List<ActiveNourishment> list) {
        this.active = new ArrayList<>(list);
    }

    private List<ActiveNourishment> snapshot() {
        return List.copyOf(active);
    }

    boolean isEmpty() {
        return active.isEmpty();
    }

    void add(LivingEntity entity, ActiveNourishment nourishment) {
        if (active.size() >= MAX_ACTIVE) {
            active.remove(0).flush(entity);
        }
        active.add(nourishment);
    }

    void tick(LivingEntity entity) {
        // iterate over a copy: applying an effect may start new nourishments
        for (ActiveNourishment nourishment : new ArrayList<>(active)) {
            if (nourishment.tick(entity)) {
                active.remove(nourishment);
            }
        }
    }
}
