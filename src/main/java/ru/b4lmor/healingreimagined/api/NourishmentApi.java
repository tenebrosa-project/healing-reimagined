package ru.b4lmor.healingreimagined.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import ru.b4lmor.healingreimagined.Config;
import ru.b4lmor.healingreimagined.api.effect.HealthEffect;
import ru.b4lmor.healingreimagined.core.ModContent;
import ru.b4lmor.healingreimagined.core.NourishmentEngine;
import ru.b4lmor.healingreimagined.network.NourishmentFeedbackPayload;

/** Entry point of the API for other mods. */
public final class NourishmentApi {
    private NourishmentApi() {
    }

    /**
     * What consuming this stack does. Lookup order:
     * <ol>
     *     <li>{@code healingreimagined:nourishment} data component on the stack</li>
     *     <li>{@link NourishmentProvider} implemented by the item</li>
     *     <li>the {@code healingreimagined:nourishment} item data map (datapacks)</li>
     *     <li>automatic conversion of the vanilla food component (see server config)</li>
     * </ol>
     */
    public static Optional<Nourishment> resolve(ItemStack stack) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        Nourishment fromComponent = stack.get(ModContent.NOURISHMENT.get());
        if (fromComponent != null) {
            return Optional.of(fromComponent);
        }
        if (stack.getItem() instanceof NourishmentProvider provider) {
            Nourishment fromItem = provider.getNourishment(stack);
            if (fromItem != null) {
                return Optional.of(fromItem);
            }
        }
        Nourishment fromMap = stack.getItemHolder().getData(ModContent.NOURISHMENT_MAP);
        if (fromMap != null) {
            return Optional.of(fromMap);
        }
        return convertFood(stack);
    }

    private static Optional<Nourishment> convertFood(ItemStack stack) {
        if (!Config.SERVER_SPEC.isLoaded() || !Config.SERVER.convertFoodComponents.get()) {
            return Optional.empty();
        }
        FoodProperties food = stack.getFoodProperties(null);
        if (food == null || food.nutrition() <= 0) {
            return Optional.empty();
        }
        float hp = (float) (food.nutrition() * Config.SERVER.hpPerNutrition.get());
        int ticks = food.nutrition() * Config.SERVER.ticksPerNutrition.get();
        return Optional.of(Nourishment.of(HealthEffect.flat(hp, ticks)));
    }

    /** Applies the nourishment of a consumed stack. Does nothing on the client or if the stack has none. */
    public static void consume(LivingEntity entity, ItemStack stack) {
        if (entity.level().isClientSide()) {
            return;
        }
        resolve(stack).ifPresent(nourishment -> apply(entity, nourishment));
    }

    /**
     * Applies a nourishment to an entity right now (instant parts immediately, timed parts over time) and
     * shows the popup to players. Server side only; fires {@link NourishmentConsumeEvent}.
     */
    public static void apply(LivingEntity entity, Nourishment nourishment) {
        if (entity.level().isClientSide()) {
            return;
        }
        NourishmentConsumeEvent event = NeoForge.EVENT_BUS.post(new NourishmentConsumeEvent(entity, new ArrayList<>(nourishment.effects())));
        if (event.isCanceled()) {
            return;
        }
        List<Component> popups = new ArrayList<>();
        for (NourishmentEffect effect : event.getEffects()) {
            NourishmentEngine.start(entity, effect);
            popups.add(effect.describe());
        }
        if (entity instanceof ServerPlayer player && !popups.isEmpty()) {
            PacketDistributor.sendToPlayer(player, new NourishmentFeedbackPayload(popups));
        }
    }

    /** Tooltip line of an effect: its coloured text plus "over N s" in grey when it is spread over time. */
    public static Component tooltipLine(NourishmentEffect effect) {
        Component text = effect.describe();
        if (effect.duration() <= 0) {
            return text;
        }
        String seconds = String.format(Locale.ROOT, "%.1f", effect.duration() / 20.0F).replace(".0", "");
        return text.copy().append(Component.translatable("tooltip.healingreimagined.duration", seconds).withStyle(ChatFormatting.GRAY));
    }
}
