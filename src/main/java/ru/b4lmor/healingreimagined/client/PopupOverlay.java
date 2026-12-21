package ru.b4lmor.healingreimagined.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import ru.b4lmor.healingreimagined.Config;

/**
 * Floating coloured texts ("+5 HP", "-2 HP", ...) above the hotbar. The colour comes from the style of
 * each component, so every {@code NourishmentEffect} decides its own colour.
 */
public final class PopupOverlay {
    private static final int LINE_HEIGHT = 11;
    /** Distance of the bottom popup from the bottom edge of the screen: above hotbar, status bars and the item name. */
    private static final int BOTTOM_MARGIN = 78;
    private static final int RISE_PIXELS = 14;
    private static final int FADE_IN_TICKS = 3;

    private static final List<Popup> POPUPS = new ArrayList<>();

    private PopupOverlay() {
    }

    private static final class Popup {
        final Component text;
        final int lifetime;
        int age;

        Popup(Component text, int lifetime) {
            this.text = text;
            this.lifetime = lifetime;
        }
    }

    public static void add(List<Component> lines) {
        if (!Config.CLIENT.showPopups.get()) {
            return;
        }
        int lifetime = Config.CLIENT.popupLifetimeTicks.get();
        for (Component line : lines) {
            POPUPS.add(new Popup(line, lifetime));
        }
        int max = Config.CLIENT.popupMaxLines.get();
        while (POPUPS.size() > max) {
            POPUPS.remove(0);
        }
    }

    public static void clear() {
        POPUPS.clear();
    }

    public static void tick() {
        if (POPUPS.isEmpty() || Minecraft.getInstance().isPaused()) {
            return;
        }
        POPUPS.removeIf(popup -> ++popup.age >= popup.lifetime);
    }

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (POPUPS.isEmpty() || minecraft.options.hideGui) {
            return;
        }
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        int centerX = graphics.guiWidth() / 2;
        int baseY = graphics.guiHeight() - BOTTOM_MARGIN + Config.CLIENT.popupYOffset.get();

        // newest popup at the bottom, older ones are pushed up
        for (int i = POPUPS.size() - 1, slot = 0; i >= 0; i--, slot++) {
            Popup popup = POPUPS.get(i);
            float age = popup.age + partialTick;
            float progress = Math.min(1.0F, age / popup.lifetime);

            float alpha = 1.0F;
            if (age < FADE_IN_TICKS) {
                alpha = age / FADE_IN_TICKS;
            } else if (progress > 0.7F) {
                alpha = (1.0F - progress) / 0.3F;
            }
            int alphaByte = (int) (Math.max(0.0F, Math.min(1.0F, alpha)) * 255.0F);
            if (alphaByte < 8) {
                continue; // vanilla treats very low alpha as opaque
            }

            int y = baseY - slot * LINE_HEIGHT - Math.round(progress * RISE_PIXELS);
            // the alpha of this argument is kept; the RGB comes from the component's own colour
            graphics.drawCenteredString(minecraft.font, popup.text, centerX, y, (alphaByte << 24) | 0xFFFFFF);
        }
    }
}
