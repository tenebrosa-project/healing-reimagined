package ru.b4lmor.healingreimagined.client;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.minecraft.resources.ResourceLocation;
import ru.b4lmor.healingreimagined.Config;
import ru.b4lmor.healingreimagined.HealingReimagined;
import ru.b4lmor.healingreimagined.api.NourishmentApi;
import ru.b4lmor.healingreimagined.api.NourishmentEffect;

final class ClientEvents {
    private static final ResourceLocation POPUP_LAYER = ResourceLocation.fromNamespaceAndPath(HealingReimagined.MODID, "nourishment_popups");

    private ClientEvents() {
    }

    // ---- mod bus ----

    static void onRegisterLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, POPUP_LAYER, PopupOverlay::render);
    }

    // ---- game bus ----

    static void onClientTick(ClientTickEvent.Post event) {
        PopupOverlay.tick();
    }

    static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        PopupOverlay.clear();
    }

    /** No food bar when hunger is off. */
    static void onRenderLayer(RenderGuiLayerEvent.Pre event) {
        if (event.getName().equals(VanillaGuiLayers.FOOD_LEVEL) && Config.hungerDisabled() && Config.CLIENT.hideHungerBar.get()) {
            event.setCanceled(true);
        }
    }

    /** Coloured "+5 HP over 4s" lines under the item name. */
    static void onTooltip(ItemTooltipEvent event) {
        if (!Config.CLIENT.showTooltips.get()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        NourishmentApi.resolve(stack).ifPresent(nourishment -> {
            for (NourishmentEffect effect : nourishment.effects()) {
                event.getToolTip().add(NourishmentApi.tooltipLine(effect));
            }
        });
    }
}
