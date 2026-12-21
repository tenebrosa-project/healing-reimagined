package ru.b4lmor.healingreimagined.network;

import java.util.List;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import ru.b4lmor.healingreimagined.HealingReimagined;

/** Server -> client: coloured lines to show as popups above the hotbar. */
public record NourishmentFeedbackPayload(List<Component> lines) implements CustomPacketPayload {
    public static final Type<NourishmentFeedbackPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HealingReimagined.MODID, "nourishment_feedback"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NourishmentFeedbackPayload> STREAM_CODEC =
            ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list())
                    .map(NourishmentFeedbackPayload::new, NourishmentFeedbackPayload::lines);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
