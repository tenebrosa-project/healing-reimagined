package ru.b4lmor.healingreimagined.core;

import java.util.function.Supplier;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import ru.b4lmor.healingreimagined.HealingReimagined;
import ru.b4lmor.healingreimagined.api.Nourishment;

/** Data component, data map and attachment of the mod. */
public final class ModContent {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, HealingReimagined.MODID);

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, HealingReimagined.MODID);

    /** Put on an item stack (or an item's default components) to define its nourishment. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Nourishment>> NOURISHMENT =
            DATA_COMPONENTS.registerComponentType("nourishment",
                    builder -> builder.persistent(Nourishment.CODEC).networkSynchronized(Nourishment.STREAM_CODEC));

    /**
     * Datapack-driven nourishment: {@code data/<namespace>/data_maps/item/nourishment.json}.
     * Synced to clients so tooltips work.
     */
    public static final DataMapType<Item, Nourishment> NOURISHMENT_MAP = DataMapType
            .builder(ResourceLocation.fromNamespaceAndPath(HealingReimagined.MODID, "nourishment"), Registries.ITEM, Nourishment.CODEC)
            .synced(Nourishment.CODEC, false)
            .build();

    /** Effects of consumed items that are still being spread over time; saved with the entity. */
    public static final Supplier<AttachmentType<ActiveNourishments>> ACTIVE =
            ATTACHMENTS.register("active_nourishments",
                    () -> AttachmentType.builder(() -> new ActiveNourishments()).serialize(ActiveNourishments.CODEC).build());

    private ModContent() {
    }
}
