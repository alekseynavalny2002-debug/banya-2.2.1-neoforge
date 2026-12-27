package ru.banya;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.component.DyedItemColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/** Client-only temperature HUD and item tint registration. */
@EventBusSubscriber(modid = Banya.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientHeat {
    private static int temperature;
    private static boolean danger;
    private static long visibleUntil;

    private ClientHeat() {}

    static void update(int newTemperature, boolean newDanger) {
        temperature = newTemperature;
        danger = newDanger;
        visibleUntil = System.currentTimeMillis() + 1500;
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 0
                ? DyedItemColor.getOrDefault(stack, 0xFFFFFF) : -1, Banya.HAT.get());
    }

    @SubscribeEvent
    public static void registerHud(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(Banya.MODID, "heat"), (graphics, deltaTracker) -> {
            if (System.currentTimeMillis() > visibleUntil) return;

            Minecraft minecraft = Minecraft.getInstance();
            int width = minecraft.getWindow().getGuiScaledWidth();
            int height = minecraft.getWindow().getGuiScaledHeight();
            int alpha = (int) (Mth.clamp((temperature - 30) / 90F, 0F, 1F) * 150);
            graphics.fill(0, 0, width, height, (alpha << 24) | 0xC00000);

            Font font = minecraft.font;
            int color = danger ? 0xFF5555 : temperature >= 70 ? 0xFFAA00 : 0xFFFFFF;
            graphics.drawCenteredString(font,
                    Component.translatable("hud.banya.temperature", temperature), width / 2, 8, color);
            if (danger) {
                graphics.drawCenteredString(font,
                        Component.translatable("hud.banya.danger"), width / 2, 20, 0xFF5555);
            }
        });
    }
}
