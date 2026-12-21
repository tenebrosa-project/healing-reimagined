package ru.b4lmor.healingreimagined;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import ru.b4lmor.healingreimagined.api.NourishmentRegistries;
import ru.b4lmor.healingreimagined.core.ModContent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(HealingReimagined.MODID)
public class HealingReimagined {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "healingreimagined";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    public HealingReimagined(IEventBus modEventBus, ModContainer modContainer) {
        // registries & content
        NourishmentRegistries.EFFECT_TYPES.register(modEventBus);
        ModContent.DATA_COMPONENTS.register(modEventBus);
        ModContent.ATTACHMENTS.register(modEventBus);

        // mod bus
        modEventBus.addListener(CommonEvents::onNewRegistry);
        modEventBus.addListener(CommonEvents::onRegisterDataMaps);
        modEventBus.addListener(CommonEvents::onRegisterPayloads);

        // game bus
        NeoForge.EVENT_BUS.addListener(CommonEvents::onUseFinish);
        NeoForge.EVENT_BUS.addListener(CommonEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(CommonEvents::onEntityTick);
        NeoForge.EVENT_BUS.addListener(CommonEvents::onRegisterCommands);

        // configs: SERVER is synced to clients, CLIENT only affects visuals
        modContainer.registerConfig(ModConfig.Type.SERVER, Config.SERVER_SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, Config.CLIENT_SPEC);
    }
}
