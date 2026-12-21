package ru.b4lmor.healingreimagined.api.effect;

import java.util.Locale;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import ru.b4lmor.healingreimagined.api.NourishmentEffect;
import ru.b4lmor.healingreimagined.api.NourishmentEffectType;
import ru.b4lmor.healingreimagined.api.NourishmentRegistries;

/**
 * Restores (positive {@code amount}) or drains (negative {@code amount}) health, optionally spread over time.
 *
 * <pre>{@code
 * { "type": "healingreimagined:health", "amount": 8, "duration": 160 }
 * { "type": "healingreimagined:health", "amount": 25, "mode": "percent_max_health", "duration": 100 }
 * { "type": "healingreimagined:health", "amount": -2, "duration": 60, "lethal": false, "color": "#AA00AA" }
 * }</pre>
 *
 * @param amount     HP (1.0 = half a heart) or percent of max HP, depending on {@code mode}; negative = damage
 * @param mode       flat HP or percent of max HP
 * @param duration   ticks to spread the effect over, 0 = instant
 * @param interval   ticks between applications while spreading
 * @param lethal     if false, draining never takes the entity below 1 HP
 * @param damageType damage type used when draining (default {@code minecraft:magic})
 * @param color      colour override for popup/tooltip, {@code "#RRGGBB"}
 */
public record HealthEffect(float amount, Mode mode, int duration, int interval, boolean lethal,
                           ResourceKey<DamageType> damageType, Optional<Integer> color) implements NourishmentEffect {

    public static final int DEFAULT_GAIN_COLOR = 0x55FF55;
    public static final int DEFAULT_LOSS_COLOR = 0xFF5555;

    private static final Codec<Integer> COLOR_CODEC = Codec.withAlternative(
            Codec.STRING.comapFlatMap(HealthEffect::parseColor, rgb -> String.format(Locale.ROOT, "#%06X", rgb & 0xFFFFFF)),
            Codec.INT);

    public static final MapCodec<HealthEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.FLOAT.fieldOf("amount").forGetter(HealthEffect::amount),
            Mode.CODEC.optionalFieldOf("mode", Mode.FLAT).forGetter(HealthEffect::mode),
            Codec.intRange(0, 1_000_000).optionalFieldOf("duration", 0).forGetter(HealthEffect::duration),
            Codec.intRange(1, 1_000_000).optionalFieldOf("interval", 5).forGetter(HealthEffect::interval),
            Codec.BOOL.optionalFieldOf("lethal", false).forGetter(HealthEffect::lethal),
            ResourceKey.codec(Registries.DAMAGE_TYPE).optionalFieldOf("damage_type", DamageTypes.MAGIC).forGetter(HealthEffect::damageType),
            COLOR_CODEC.optionalFieldOf("color").forGetter(HealthEffect::color)
    ).apply(instance, HealthEffect::new));

    /** Restore {@code hp} health points over {@code durationTicks} (0 = instantly). Negative drains. */
    public static HealthEffect flat(float hp, int durationTicks) {
        return new HealthEffect(hp, Mode.FLAT, durationTicks, 5, false, DamageTypes.MAGIC, Optional.empty());
    }

    /** Restore {@code percent} % of max HP over {@code durationTicks} (0 = instantly). Negative drains. */
    public static HealthEffect percent(float percent, int durationTicks) {
        return new HealthEffect(percent, Mode.PERCENT_MAX_HEALTH, durationTicks, 5, false, DamageTypes.MAGIC, Optional.empty());
    }

    public HealthEffect withColor(int rgb) {
        return new HealthEffect(amount, mode, duration, interval, lethal, damageType, Optional.of(rgb));
    }

    public HealthEffect withDamage(ResourceKey<DamageType> type, boolean lethal) {
        return new HealthEffect(amount, mode, duration, interval, lethal, type, color);
    }

    @Override
    public NourishmentEffectType<?> type() {
        return NourishmentRegistries.HEALTH.get();
    }

    @Override
    public void apply(LivingEntity entity, float portion) {
        if (!entity.isAlive()) {
            return;
        }
        float total = mode == Mode.FLAT ? amount : entity.getMaxHealth() * amount / 100.0F;
        float delta = total * portion;
        if (delta > 0.0F) {
            entity.heal(delta);
        } else if (delta < 0.0F) {
            float damage = -delta;
            if (!lethal) {
                damage = Math.min(damage, entity.getHealth() - 1.0F);
            }
            if (damage > 0.0F) {
                DamageSource source = entity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolder(damageType)
                        .map(holder -> new DamageSource(holder))
                        .orElseGet(() -> entity.damageSources().magic());
                // small ticks of damage must not be swallowed by the 10-tick invulnerability window
                entity.invulnerableTime = 0;
                entity.hurt(source, damage);
            }
        }
    }

    @Override
    public Component describe() {
        boolean gain = amount >= 0.0F;
        String key = "nourishment.healingreimagined.health." + (gain ? "gain" : "loss") + (mode == Mode.PERCENT_MAX_HEALTH ? "_percent" : "");
        int rgb = color.orElse(gain ? DEFAULT_GAIN_COLOR : DEFAULT_LOSS_COLOR);
        return Component.translatable(key, formatNumber(Math.abs(amount))).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)));
    }

    private static String formatNumber(float value) {
        return value == Math.rint(value) ? Integer.toString((int) value) : String.format(Locale.ROOT, "%.1f", value);
    }

    private static DataResult<Integer> parseColor(String text) {
        String hex = text.startsWith("#") ? text.substring(1) : text;
        try {
            return DataResult.success(Integer.parseInt(hex, 16) & 0xFFFFFF);
        } catch (NumberFormatException e) {
            return DataResult.error(() -> "Not a #RRGGBB colour: " + text);
        }
    }

    public enum Mode implements StringRepresentable {
        FLAT("flat"),
        PERCENT_MAX_HEALTH("percent_max_health");

        public static final Codec<Mode> CODEC = StringRepresentable.fromEnum(Mode::values);

        private final String name;

        Mode(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
