package dev.syvixor.leviathan;

import dev.syvixor.leviathan.gui.GuiLeviathanConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Tracks left clicks and renders the FPS / CPS / effects / armor boxes on the
 * in-game HUD.
 */
public class HudOverlay {
    public static final String FPS_LABEL = "[FPS]";
    public static final String CPS_LABEL = "[CPS]";
    public static final String PING_LABEL = "[Ping]";
    private static final long CPS_WINDOW_MS = 1000L;

    public static final KeyBinding OPEN_CONFIG = new KeyBinding(
            "key.leviathan.config", Keyboard.KEY_RSHIFT, "key.categories.leviathan"
    );
    public static final KeyBinding TOGGLE_HUD = new KeyBinding(
            "key.leviathan.toggle", Keyboard.KEY_F6, "key.categories.leviathan"
    );

    private static final Deque<Long> leftClicks = new ArrayDeque<Long>();

    public static int getLeftCps() {
        long now = System.currentTimeMillis();
        pruneOldClicks(leftClicks, now);
        return leftClicks.size();
    }

    /** Current connection latency in milliseconds (0 in singleplayer). */
    public static int getPing() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) {
            return 0;
        }
        if (mc.isSingleplayer()) {
            return 0;
        }

        NetHandlerPlayClient handler = mc.getNetHandler();
        if (handler != null) {
            NetworkPlayerInfo info = handler.getPlayerInfo(mc.thePlayer.getUniqueID());
            if (info != null) {
                int responseTime = info.getResponseTime();
                if (responseTime > 0) {
                    return responseTime;
                }
            }
        }

        ServerData serverData = mc.getCurrentServerData();
        if (serverData != null && serverData.pingToServer > 0) {
            return (int) serverData.pingToServer;
        }
        return 0;
    }

    @SubscribeEvent
    public void onMouseInput(MouseEvent event) {
        // Only count left button presses made in-game (not clicks inside GUIs).
        if (!event.buttonstate || event.button != 0) {
            return;
        }
        if (Minecraft.getMinecraft().currentScreen != null) {
            return;
        }
        long now = System.currentTimeMillis();
        leftClicks.addLast(now);
        pruneOldClicks(leftClicks, now);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (TOGGLE_HUD.isPressed()) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.currentScreen == null && Leviathan.config != null) {
                Leviathan.config.hudVisible = !Leviathan.config.hudVisible;
                Leviathan.config.save();
            }
        }
        if (OPEN_CONFIG.isPressed()) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.currentScreen == null) {
                mc.displayGuiScreen(new GuiLeviathanConfig());
            }
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        // Post(HOTBAR) fires once per frame, after the hotbar has been drawn.
        if (event.type != RenderGameOverlayEvent.ElementType.HOTBAR) {
            return;
        }

        LeviathanConfig config = Leviathan.config;
        if (config == null || !config.hudVisible) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer font = mc.fontRendererObj;
        int screenWidth = event.resolution.getScaledWidth();
        int screenHeight = event.resolution.getScaledHeight();
        int boxHeight = HudBox.height(font);

        if (config.fpsEnabled) {
            String value = Integer.toString(Minecraft.getDebugFPS());
            int boxWidth = HudBox.width(font, FPS_LABEL, value);
            int sw = HudBox.scaledWidth(boxWidth, config.fpsScale);
            int sh = HudBox.scaledHeight(boxHeight, config.fpsScale);
            int x = HudBox.resolveX(config.fpsX, screenWidth, sw, HudBox.MARGIN);
            int y = HudBox.resolveY(config.fpsY, screenHeight, sh, HudBox.MARGIN);
            HudBox.draw(font, FPS_LABEL, value, x, y, config.fpsBackgroundEnabled, config.fpsScale);
        }

        if (config.cpsEnabled) {
            String value = Integer.toString(getLeftCps());
            int boxWidth = HudBox.width(font, CPS_LABEL, value);
            int sw = HudBox.scaledWidth(boxWidth, config.cpsScale);
            int sh = HudBox.scaledHeight(boxHeight, config.cpsScale);
            int x = HudBox.resolveX(config.cpsX, screenWidth, sw, HudBox.MARGIN);
            int y = HudBox.resolveY(config.cpsY, screenHeight, sh, HudBox.defaultCpsY(font));
            HudBox.draw(font, CPS_LABEL, value, x, y, config.cpsBackgroundEnabled, config.cpsScale);
        }

        if (config.pingEnabled) {
            String value = getPing() + "ms";
            int boxWidth = HudBox.width(font, PING_LABEL, value);
            int sw = HudBox.scaledWidth(boxWidth, config.pingScale);
            int sh = HudBox.scaledHeight(boxHeight, config.pingScale);
            int x = HudBox.resolveX(config.pingX, screenWidth, sw, HudBox.MARGIN);
            int y = HudBox.resolveY(config.pingY, screenHeight, sh, HudBox.defaultPingY(font));
            HudBox.draw(font, PING_LABEL, value, x, y, config.pingBackgroundEnabled, config.pingScale);
        }

        if (config.effectsEnabled) {
            List<HudBox.Line> lines = HudContent.effectLines(mc);
            if (!lines.isEmpty()) {
                int boxWidth = HudBox.width(font, lines);
                int boxHeightWithLines = HudBox.height(font, lines);
                int sw = HudBox.scaledWidth(boxWidth, config.effectsScale);
                int sh = HudBox.scaledHeight(boxHeightWithLines, config.effectsScale);
                int defaultX = screenWidth - sw - HudBox.MARGIN;
                int x = HudBox.resolveX(config.effectsX, screenWidth, sw, defaultX);
                int y = HudBox.resolveY(config.effectsY, screenHeight, sh, HudBox.MARGIN);
                HudBox.draw(font, lines, x, y, config.effectsBackgroundEnabled, config.effectsScale);
            }
        }

        if (config.armorEnabled) {
            List<HudBox.Line> lines = HudContent.armorLines(mc);
            if (!lines.isEmpty()) {
                int boxWidth = HudBox.width(font, lines);
                int boxHeightWithLines = HudBox.height(font, lines);
                int sw = HudBox.scaledWidth(boxWidth, config.armorScale);
                int sh = HudBox.scaledHeight(boxHeightWithLines, config.armorScale);
                int defaultX = screenWidth - sw - HudBox.MARGIN;
                int defaultY = screenHeight - sh - HudBox.MARGIN;
                int x = HudBox.resolveX(config.armorX, screenWidth, sw, defaultX);
                int y = HudBox.resolveY(config.armorY, screenHeight, sh, defaultY);
                HudBox.draw(font, lines, x, y, config.armorBackgroundEnabled, config.armorScale);
            }
        }
    }

    private static void pruneOldClicks(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() >= CPS_WINDOW_MS) {
            clicks.removeFirst();
        }
    }
}
