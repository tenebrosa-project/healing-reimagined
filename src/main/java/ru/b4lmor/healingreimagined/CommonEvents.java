package ru.b4lmor.healingreimagined;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import ru.b4lmor.healingreimagined.api.NourishmentApi;
import ru.b4lmor.healingreimagined.api.NourishmentRegistries;
import ru.b4lmor.healingreimagined.client.ClientPayloadHandler;
import ru.b4lmor.healingreimagined.command.SetHealthCommand;
import ru.b4lmor.healingreimagined.core.ModContent;
import ru.b4lmor.healingreimagined.core.NourishmentEngine;
import ru.b4lmor.healingreimagined.network.NourishmentFeedbackPayload;

/** Mod-bus and game-bus listeners shared by both sides. Registered manually in {@link HealingReimagined}. */
final class CommonEvents {
    private CommonEvents() {
    }

    // ---- mod bus ----

    static void onNewRegistry(NewRegistryEvent event) {
        event.register(NourishmentRegistries.EFFECT_TYPE);
    }

    static void onRegisterDataMaps(RegisterDataMapTypesEvent event) {
        event.register(ModContent.NOURISHMENT_MAP);
    }

    static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(NourishmentFeedbackPayload.TYPE, NourishmentFeedbackPayload.STREAM_CODEC, ClientPayloadHandler::handle);
    }

    static void onRegisterCommands(RegisterCommandsEvent event) {
        SetHealthCommand.register(event.getDispatcher());
    }

    // ---- game bus ----

    /** Every finished eating/drinking: apply the nourishment of the consumed item (the event carries a copy of the full stack). */
    static void onUseFinish(LivingEntityUseItemEvent.Finish event) {
        NourishmentApi.consume(event.getEntity(), event.getItem());
    }

    static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide()) {
            NourishmentEngine.tick(player);
        }
    }

    static void onEntityTick(EntityTickEvent.Post event) {
        // players are handled by onPlayerTick
        if (event.getEntity() instanceof LivingEntity living && !(living instanceof Player) && !living.level().isClientSide()) {
            NourishmentEngine.tick(living);
        }
    }
}
