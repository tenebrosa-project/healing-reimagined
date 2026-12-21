package ru.b4lmor.healingreimagined.api;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Everything consuming an item does, as a list of {@link NourishmentEffect}s.
 * <p>
 * Can be attached to an item in four ways (first match wins, see {@link NourishmentApi#resolve}):
 * the {@code healingreimagined:nourishment} data component of the stack, {@link NourishmentProvider} on the item class,
 * the {@code healingreimagined:nourishment} item data map (datapack JSON), or an automatic conversion of vanilla
 * {@code minecraft:food} (configurable).
 */
public record Nourishment(List<NourishmentEffect> effects) {
    public static final Codec<Nourishment> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            NourishmentEffect.CODEC.listOf().fieldOf("effects").forGetter(Nourishment::effects)
    ).apply(instance, Nourishment::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Nourishment> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public Nourishment {
        effects = List.copyOf(effects);
    }

    public static Nourishment of(NourishmentEffect... effects) {
        return new Nourishment(List.of(effects));
    }
}
