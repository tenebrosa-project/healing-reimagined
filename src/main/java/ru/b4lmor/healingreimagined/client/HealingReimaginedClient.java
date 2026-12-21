package ru.b4lmor.healingreimagined.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import ru.b4lmor.healingreimagined.HealingReimagined;

/** Client-only entrypoint: HUD popups, tooltips, hunger bar hiding, config screen. */
@Mod(value = HealingReimagined.MODID, dist = Dist.CLIENT)
public class HealingReimaginedClient {
    public HealingReimaginedClient(IEventBus modEventBus, ModContainer container) {
        modEventBus.addListener(ClientEvents::onRegisterLayers);

        NeoForge.EVENT_BUS.addListener(ClientEvents::onClientTick);
        NeoForge.EVENT_BUS.addListener(ClientEvents::onLoggingOut);
        NeoForge.EVENT_BUS.addListener(ClientEvents::onRenderLayer);
        NeoForge.EVENT_BUS.addListener(ClientEvents::onTooltip);

        container.registerExtensionPoint(IConfigScreenFactory.class, (modContainer, parent) -> new ConfigurationScreen(modContainer, parent));
    }
}
