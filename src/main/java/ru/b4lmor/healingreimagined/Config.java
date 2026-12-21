package ru.b4lmor.healingreimagined;

import org.apache.commons.lang3.tuple.Pair;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    public static final ModConfigSpec SERVER_SPEC;
    public static final Server SERVER;
    public static final ModConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        Pair<Server, ModConfigSpec> server = new ModConfigSpec.Builder().configure(Server::new);
        SERVER = server.getLeft();
        SERVER_SPEC = server.getRight();
        Pair<Client, ModConfigSpec> client = new ModConfigSpec.Builder().configure(Client::new);
        CLIENT = client.getLeft();
        CLIENT_SPEC = client.getRight();
    }

    private Config() {
    }

    /** True when the vanilla hunger system is switched off (default, and also while the config is not loaded yet). */
    public static boolean hungerDisabled() {
        return !SERVER_SPEC.isLoaded() || SERVER.disableHunger.get();
    }

    /** Gameplay settings. Server config: synced to every client that joins. */
    public static final class Server {
        public final ModConfigSpec.BooleanValue disableHunger;
        public final ModConfigSpec.BooleanValue convertFoodComponents;
        public final ModConfigSpec.DoubleValue hpPerNutrition;
        public final ModConfigSpec.IntValue ticksPerNutrition;

        Server(ModConfigSpec.Builder builder) {
            disableHunger = builder
                    .comment("Remove the hunger system: the food bar stays full, no starvation, no natural regeneration,",
                            "any food can be eaten at any time. Healing comes only from nourishment (food/drinks).")
                    .translation("healingreimagined.configuration.disableHunger")
                    .define("disableHunger", true);
            convertFoodComponents = builder
                    .comment("Items that have the vanilla 'minecraft:food' component but no nourishment of their own",
                            "(modded foods, for example) heal 'nutrition * hpPerNutrition' HP over 'nutrition * ticksPerNutrition' ticks.")
                    .translation("healingreimagined.configuration.convertFoodComponents")
                    .define("convertFoodComponents", true);
            hpPerNutrition = builder
                    .comment("HP restored per point of vanilla nutrition by the automatic conversion (2.0 = one heart).")
                    .translation("healingreimagined.configuration.hpPerNutrition")
                    .defineInRange("hpPerNutrition", 1.0D, 0.0D, 1000.0D);
            ticksPerNutrition = builder
                    .comment("Ticks per point of vanilla nutrition the automatic conversion spreads the healing over (20 ticks = 1 second).")
                    .translation("healingreimagined.configuration.ticksPerNutrition")
                    .defineInRange("ticksPerNutrition", 20, 0, 24000);
        }
    }

    /** Visual settings of this player only. */
    public static final class Client {
        public final ModConfigSpec.BooleanValue hideHungerBar;
        public final ModConfigSpec.BooleanValue showPopups;
        public final ModConfigSpec.IntValue popupLifetimeTicks;
        public final ModConfigSpec.IntValue popupMaxLines;
        public final ModConfigSpec.IntValue popupYOffset;
        public final ModConfigSpec.BooleanValue showTooltips;

        Client(ModConfigSpec.Builder builder) {
            hideHungerBar = builder
                    .translation("healingreimagined.configuration.hideHungerBar")
                    .comment("Hide the food bar while hunger is disabled.")
                    .define("hideHungerBar", true);
            showPopups = builder
                    .translation("healingreimagined.configuration.showPopups")
                    .comment("Show floating '+5 HP' style texts above the hotbar when you eat or drink.")
                    .define("showPopups", true);
            popupLifetimeTicks = builder
                    .translation("healingreimagined.configuration.popupLifetimeTicks")
                    .comment("How long a popup stays on screen, in ticks.")
                    .defineInRange("popupLifetimeTicks", 50, 10, 400);
            popupMaxLines = builder
                    .translation("healingreimagined.configuration.popupMaxLines")
                    .comment("Maximum number of popups shown at once.")
                    .defineInRange("popupMaxLines", 6, 1, 20);
            popupYOffset = builder
                    .translation("healingreimagined.configuration.popupYOffset")
                    .comment("Vertical offset of the popups in pixels (negative = higher).")
                    .defineInRange("popupYOffset", 0, -300, 300);
            showTooltips = builder
                    .translation("healingreimagined.configuration.showTooltips")
                    .comment("Add the coloured nourishment lines to item tooltips.")
                    .define("showTooltips", true);
        }
    }
}
