package ru.b4lmor.healingreimagined.api.item;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import ru.b4lmor.healingreimagined.api.Nourishment;
import ru.b4lmor.healingreimagined.api.NourishmentProvider;

/**
 * Ready-made eatable item: eating it applies the given {@link Nourishment}. It can be eaten any time, even at full HP.
 * For drinks use {@link NourishmentDrinkItem}.
 * <pre>{@code
 * ITEMS.register("health_bar", () -> new NourishmentItem(new Item.Properties(),
 *         Nourishment.of(HealthEffect.flat(6, 120), new ManaEffect(10, 120))));
 * }</pre>
 * Under the hood it carries a hunger-less {@code minecraft:food} component, so the vanilla eating animation,
 * sounds and particles work. The nourishment can still be overridden per stack with the data component.
 */
public class NourishmentItem extends Item implements NourishmentProvider {
    public static final float DEFAULT_CONSUME_SECONDS = 1.6F;

    private final Nourishment nourishment;

    public NourishmentItem(Properties properties, Nourishment nourishment) {
        this(properties, nourishment, DEFAULT_CONSUME_SECONDS, null);
    }

    /**
     * @param consumeSeconds how long eating/drinking takes (vanilla: 1.6 s food, 0.8 s dried kelp)
     * @param remainder      item left in the hand afterwards (e.g. a glass bottle), or null
     */
    public NourishmentItem(Properties properties, Nourishment nourishment, float consumeSeconds, @Nullable ItemLike remainder) {
        super(properties.food(new FoodProperties(0, 0.0F, true, consumeSeconds,
                Optional.ofNullable(remainder).map(item -> new ItemStack(item)), List.of())));
        this.nourishment = nourishment;
    }

    @Override
    public Nourishment getNourishment(ItemStack stack) {
        return nourishment;
    }
}
