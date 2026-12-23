package dev.syvixor.leviathan.gui;

import dev.syvixor.leviathan.HudBox;
import dev.syvixor.leviathan.HudContent;
import dev.syvixor.leviathan.HudOverlay;
import dev.syvixor.leviathan.Leviathan;
import dev.syvixor.leviathan.LeviathanConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;
import java.util.List;

/**
 * Vanilla-styled configuration screen. Buttons toggle the HUD elements and
 * their backgrounds, an Author button shows the author prompt, and the
 * preview boxes can be dragged anywhere on the screen to reposition them.
 */
public class GuiLeviathanConfig extends GuiScreen {
    private static final int BUTTON_FPS = 0;
    private static final int BUTTON_CPS = 1;
    private static final int BUTTON_EFFECTS = 2;
    private static final int BUTTON_ARMOR = 3;
    private static final int BUTTON_RESET = 4;
    private static final int BUTTON_DONE = 5;
    private static final int BUTTON_FPS_BG = 6;
    private static final int BUTTON_CPS_BG = 7;
    private static final int BUTTON_EFFECTS_BG = 8;
    private static final int BUTTON_ARMOR_BG = 9;
    private static final int BUTTON_AUTHOR = 10;
    private static final int BUTTON_PING = 11;
    private static final int BUTTON_PING_BG = 12;

    private static final int OUTLINE_IDLE = 0x66FFFFFF;
    private static final int OUTLINE_ACTIVE = 0xFFFFFF00;

    private enum DragTarget {
        NONE, FPS, CPS, PING, EFFECTS, ARMOR
    }

    private final GuiScreen parentScreen;
    private GuiButton fpsButton;
    private GuiButton cpsButton;
    private GuiButton pingButton;
    private GuiButton effectsButton;
    private GuiButton armorButton;
    private GuiButton fpsBackgroundButton;
    private GuiButton cpsBackgroundButton;
    private GuiButton pingBackgroundButton;
    private GuiButton effectsBackgroundButton;
    private GuiButton armorBackgroundButton;
    private DragTarget dragging = DragTarget.NONE;
    private int dragOffsetX;
    private int dragOffsetY;

    public GuiLeviathanConfig() {
        this(null);
    }

    /** @param parentScreen screen to return to (e.g. the pause menu), or null for the game */
    public GuiLeviathanConfig(GuiScreen parentScreen) {
        this.parentScreen = parentScreen;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        this.dragging = DragTarget.NONE;
        int center = this.width / 2;

        this.fpsButton = new GuiButton(BUTTON_FPS, center - 155, 20, 150, 20, fpsButtonText());
        this.cpsButton = new GuiButton(BUTTON_CPS, center + 5, 20, 150, 20, cpsButtonText());
        this.effectsButton = new GuiButton(BUTTON_EFFECTS, center - 155, 66, 150, 20, effectsButtonText());
        this.armorButton = new GuiButton(BUTTON_ARMOR, center + 5, 66, 150, 20, armorButtonText());
        this.pingButton = new GuiButton(BUTTON_PING, center - 75, 112, 150, 20, pingButtonText());

        this.fpsBackgroundButton = new GuiButton(BUTTON_FPS_BG, center - 155, 41, 150, 20,
                backgroundButtonText(Leviathan.config.fpsBackgroundEnabled));
        this.cpsBackgroundButton = new GuiButton(BUTTON_CPS_BG, center + 5, 41, 150, 20,
                backgroundButtonText(Leviathan.config.cpsBackgroundEnabled));
        this.effectsBackgroundButton = new GuiButton(BUTTON_EFFECTS_BG, center - 155, 87, 150, 20,
                backgroundButtonText(Leviathan.config.effectsBackgroundEnabled));
        this.armorBackgroundButton = new GuiButton(BUTTON_ARMOR_BG, center + 5, 87, 150, 20,
                backgroundButtonText(Leviathan.config.armorBackgroundEnabled));
        this.pingBackgroundButton = new GuiButton(BUTTON_PING_BG, center - 75, 133, 150, 20,
                backgroundButtonText(Leviathan.config.pingBackgroundEnabled));

        this.buttonList.add(this.fpsButton);
        this.buttonList.add(this.cpsButton);
        this.buttonList.add(this.fpsBackgroundButton);
        this.buttonList.add(this.cpsBackgroundButton);
        this.buttonList.add(this.effectsButton);
        this.buttonList.add(this.armorButton);
        this.buttonList.add(this.effectsBackgroundButton);
        this.buttonList.add(this.armorBackgroundButton);
        this.buttonList.add(this.pingButton);
        this.buttonList.add(this.pingBackgroundButton);
        this.buttonList.add(new GuiButton(BUTTON_RESET, center - 155, 160, 150, 20, "Reset Positions"));
        this.buttonList.add(new GuiButton(BUTTON_AUTHOR, center + 5, 160, 150, 20, "Author"));
        this.buttonList.add(new GuiButton(BUTTON_DONE, center - 100, this.height - 28, 200, 20, "Done"));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRendererObj, "Leviathan Settings", this.width / 2, 10, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.drawPreview(mouseX, mouseY);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1 && this.parentScreen != null) {
            this.mc.displayGuiScreen(this.parentScreen);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    private void drawPreview(int mouseX, int mouseY) {
        FontRenderer font = this.fontRendererObj;
        LeviathanConfig config = Leviathan.config;

        if (config.fpsEnabled) {
            Rect fps = this.fpsRect();
            HudBox.draw(font, HudOverlay.FPS_LABEL, Integer.toString(Minecraft.getDebugFPS()),
                    fps.x, fps.y, config.fpsBackgroundEnabled);
            this.highlight(fps, DragTarget.FPS, mouseX, mouseY);
        }

        if (config.cpsEnabled) {
            Rect cps = this.cpsRect();
            HudBox.draw(font, HudOverlay.CPS_LABEL, Integer.toString(HudOverlay.getLeftCps()),
                    cps.x, cps.y, config.cpsBackgroundEnabled);
            this.highlight(cps, DragTarget.CPS, mouseX, mouseY);
        }

        if (config.pingEnabled) {
            Rect ping = this.pingRect();
            HudBox.draw(font, HudOverlay.PING_LABEL, HudOverlay.getPing() + "ms",
                    ping.x, ping.y, config.pingBackgroundEnabled);
            this.highlight(ping, DragTarget.PING, mouseX, mouseY);
        }

        if (config.effectsEnabled) {
            List<HudBox.Line> effects = this.previewEffects();
            Rect effectsRect = this.effectsRect(effects);
            HudBox.draw(font, effects, effectsRect.x, effectsRect.y, config.effectsBackgroundEnabled);
            this.highlight(effectsRect, DragTarget.EFFECTS, mouseX, mouseY);
        }

        if (config.armorEnabled) {
            List<HudBox.Line> armor = this.previewArmor();
            Rect armorRect = this.armorRect(armor);
            HudBox.draw(font, armor, armorRect.x, armorRect.y, config.armorBackgroundEnabled);
            this.highlight(armorRect, DragTarget.ARMOR, mouseX, mouseY);
        }
    }

    private void highlight(Rect rect, DragTarget target, int mouseX, int mouseY) {
        boolean active = this.dragging == target || rect.contains(mouseX, mouseY);
        drawOutline(rect, active ? OUTLINE_ACTIVE : OUTLINE_IDLE);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0 && Leviathan.config != null) {
            if (Leviathan.config.fpsEnabled && this.startDrag(DragTarget.FPS, this.fpsRect(), mouseX, mouseY)) {
                return;
            }
            if (Leviathan.config.cpsEnabled && this.startDrag(DragTarget.CPS, this.cpsRect(), mouseX, mouseY)) {
                return;
            }
            if (Leviathan.config.pingEnabled && this.startDrag(DragTarget.PING, this.pingRect(), mouseX, mouseY)) {
                return;
            }
            if (Leviathan.config.effectsEnabled
                    && this.startDrag(DragTarget.EFFECTS, this.effectsRect(this.previewEffects()), mouseX, mouseY)) {
                return;
            }
            if (Leviathan.config.armorEnabled
                    && this.startDrag(DragTarget.ARMOR, this.armorRect(this.previewArmor()), mouseX, mouseY)) {
                return;
            }
        }

        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    private boolean startDrag(DragTarget target, Rect rect, int mouseX, int mouseY) {
        if (!rect.contains(mouseX, mouseY)) {
            return false;
        }
        this.dragging = target;
        this.dragOffsetX = mouseX - rect.x;
        this.dragOffsetY = mouseY - rect.y;
        return true;
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (this.dragging != DragTarget.NONE && clickedMouseButton == 0) {
            this.applyDrag(mouseX, mouseY);
            return;
        }
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (this.dragging != DragTarget.NONE) {
            if (state == 0) {
                this.applyDrag(mouseX, mouseY);
            }
            this.dragging = DragTarget.NONE;
            if (Leviathan.config != null) {
                Leviathan.config.save();
            }
        }
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        LeviathanConfig config = Leviathan.config;

        if (button == this.fpsButton) {
            config.fpsEnabled = !config.fpsEnabled;
            this.fpsButton.displayString = fpsButtonText();
            config.save();
        } else if (button == this.cpsButton) {
            config.cpsEnabled = !config.cpsEnabled;
            this.cpsButton.displayString = cpsButtonText();
            config.save();
        } else if (button == this.effectsButton) {
            config.effectsEnabled = !config.effectsEnabled;
            this.effectsButton.displayString = effectsButtonText();
            config.save();
        } else if (button == this.armorButton) {
            config.armorEnabled = !config.armorEnabled;
            this.armorButton.displayString = armorButtonText();
            config.save();
        } else if (button == this.pingButton) {
            config.pingEnabled = !config.pingEnabled;
            this.pingButton.displayString = pingButtonText();
            config.save();
        } else if (button == this.fpsBackgroundButton) {
            config.fpsBackgroundEnabled = !config.fpsBackgroundEnabled;
            this.fpsBackgroundButton.displayString = backgroundButtonText(config.fpsBackgroundEnabled);
            config.save();
        } else if (button == this.cpsBackgroundButton) {
            config.cpsBackgroundEnabled = !config.cpsBackgroundEnabled;
            this.cpsBackgroundButton.displayString = backgroundButtonText(config.cpsBackgroundEnabled);
            config.save();
        } else if (button == this.effectsBackgroundButton) {
            config.effectsBackgroundEnabled = !config.effectsBackgroundEnabled;
            this.effectsBackgroundButton.displayString = backgroundButtonText(config.effectsBackgroundEnabled);
            config.save();
        } else if (button == this.armorBackgroundButton) {
            config.armorBackgroundEnabled = !config.armorBackgroundEnabled;
            this.armorBackgroundButton.displayString = backgroundButtonText(config.armorBackgroundEnabled);
            config.save();
        } else if (button == this.pingBackgroundButton) {
            config.pingBackgroundEnabled = !config.pingBackgroundEnabled;
            this.pingBackgroundButton.displayString = backgroundButtonText(config.pingBackgroundEnabled);
            config.save();
        } else if (button.id == BUTTON_RESET) {
            config.resetPositions();
        } else if (button.id == BUTTON_AUTHOR) {
            config.save();
            this.mc.displayGuiScreen(new GuiAuthorPrompt(this));
        } else if (button.id == BUTTON_DONE) {
            config.save();
            if (this.parentScreen != null) {
                this.mc.displayGuiScreen(this.parentScreen);
            } else {
                this.mc.displayGuiScreen(null);
                if (this.mc.currentScreen == null) {
                    this.mc.setIngameFocus();
                }
            }
        }
    }

    @Override
    public void onGuiClosed() {
        if (Leviathan.config != null) {
            Leviathan.config.save();
        }
        super.onGuiClosed();
    }

    private void applyDrag(int mouseX, int mouseY) {
        Rect rect = this.currentDragRect();
        if (rect == null) {
            return;
        }

        int x = HudBox.clampX(mouseX - this.dragOffsetX, this.width, rect.w);
        int y = HudBox.clampY(mouseY - this.dragOffsetY, this.height, rect.h);
        double normalizedX = HudBox.normalizeX(x, this.width, rect.w);
        double normalizedY = HudBox.normalizeY(y, this.height, rect.h);

        LeviathanConfig config = Leviathan.config;
        switch (this.dragging) {
            case FPS:
                config.fpsX = normalizedX;
                config.fpsY = normalizedY;
                break;
            case CPS:
                config.cpsX = normalizedX;
                config.cpsY = normalizedY;
                break;
            case PING:
                config.pingX = normalizedX;
                config.pingY = normalizedY;
                break;
            case EFFECTS:
                config.effectsX = normalizedX;
                config.effectsY = normalizedY;
                break;
            case ARMOR:
                config.armorX = normalizedX;
                config.armorY = normalizedY;
                break;
            default:
                break;
        }
    }

    private Rect currentDragRect() {
        switch (this.dragging) {
            case FPS:
                return this.fpsRect();
            case CPS:
                return this.cpsRect();
            case PING:
                return this.pingRect();
            case EFFECTS:
                return this.effectsRect(this.previewEffects());
            case ARMOR:
                return this.armorRect(this.previewArmor());
            default:
                return null;
        }
    }

    private List<HudBox.Line> previewEffects() {
        List<HudBox.Line> lines = HudContent.effectLines(this.mc);
        return lines.isEmpty() ? HudContent.sampleEffectLines() : lines;
    }

    private List<HudBox.Line> previewArmor() {
        List<HudBox.Line> lines = HudContent.armorLines(this.mc);
        return lines.isEmpty() ? HudContent.sampleArmorLines() : lines;
    }

    private Rect fpsRect() {
        String value = Integer.toString(Minecraft.getDebugFPS());
        int boxWidth = HudBox.width(this.fontRendererObj, HudOverlay.FPS_LABEL, value);
        int boxHeight = HudBox.height(this.fontRendererObj);
        int x = HudBox.resolveX(Leviathan.config.fpsX, this.width, boxWidth, HudBox.MARGIN);
        int y = HudBox.resolveY(Leviathan.config.fpsY, this.height, boxHeight, HudBox.MARGIN);
        return new Rect(x, y, boxWidth, boxHeight);
    }

    private Rect cpsRect() {
        String value = Integer.toString(HudOverlay.getLeftCps());
        int boxWidth = HudBox.width(this.fontRendererObj, HudOverlay.CPS_LABEL, value);
        int boxHeight = HudBox.height(this.fontRendererObj);
        int x = HudBox.resolveX(Leviathan.config.cpsX, this.width, boxWidth, HudBox.MARGIN);
        int y = HudBox.resolveY(Leviathan.config.cpsY, this.height, boxHeight, HudBox.defaultCpsY(this.fontRendererObj));
        return new Rect(x, y, boxWidth, boxHeight);
    }

    private Rect pingRect() {
        String value = HudOverlay.getPing() + "ms";
        int boxWidth = HudBox.width(this.fontRendererObj, HudOverlay.PING_LABEL, value);
        int boxHeight = HudBox.height(this.fontRendererObj);
        int x = HudBox.resolveX(Leviathan.config.pingX, this.width, boxWidth, HudBox.MARGIN);
        int y = HudBox.resolveY(Leviathan.config.pingY, this.height, boxHeight, HudBox.defaultPingY(this.fontRendererObj));
        return new Rect(x, y, boxWidth, boxHeight);
    }

    private Rect effectsRect(List<HudBox.Line> lines) {
        int boxWidth = HudBox.width(this.fontRendererObj, lines);
        int boxHeight = HudBox.height(this.fontRendererObj, lines);
        int defaultX = this.width - boxWidth - HudBox.MARGIN;
        int x = HudBox.resolveX(Leviathan.config.effectsX, this.width, boxWidth, defaultX);
        int y = HudBox.resolveY(Leviathan.config.effectsY, this.height, boxHeight, HudBox.MARGIN);
        return new Rect(x, y, boxWidth, boxHeight);
    }

    private Rect armorRect(List<HudBox.Line> lines) {
        int boxWidth = HudBox.width(this.fontRendererObj, lines);
        int boxHeight = HudBox.height(this.fontRendererObj, lines);
        int defaultX = this.width - boxWidth - HudBox.MARGIN;
        int defaultY = this.height - boxHeight - HudBox.MARGIN;
        int x = HudBox.resolveX(Leviathan.config.armorX, this.width, boxWidth, defaultX);
        int y = HudBox.resolveY(Leviathan.config.armorY, this.height, boxHeight, defaultY);
        return new Rect(x, y, boxWidth, boxHeight);
    }

    private String fpsButtonText() {
        return "FPS " + onOff(Leviathan.config.fpsEnabled);
    }

    private String cpsButtonText() {
        return "CPS " + onOff(Leviathan.config.cpsEnabled);
    }

    private String effectsButtonText() {
        return "Effects " + onOff(Leviathan.config.effectsEnabled);
    }

    private String armorButtonText() {
        return "Armor " + onOff(Leviathan.config.armorEnabled);
    }

    private String pingButtonText() {
        return "Ping " + onOff(Leviathan.config.pingEnabled);
    }

    private static String backgroundButtonText(boolean enabled) {
        return "Background " + onOff(enabled);
    }

    private static String onOff(boolean enabled) {
        return enabled ? "\u00a7aON" : "\u00a7cOFF";
    }

    private static void drawOutline(Rect rect, int color) {
        Gui.drawRect(rect.x - 1, rect.y - 1, rect.x + rect.w + 1, rect.y, color);
        Gui.drawRect(rect.x - 1, rect.y + rect.h, rect.x + rect.w + 1, rect.y + rect.h + 1, color);
        Gui.drawRect(rect.x - 1, rect.y, rect.x, rect.y + rect.h, color);
        Gui.drawRect(rect.x + rect.w, rect.y, rect.x + rect.w + 1, rect.y + rect.h, color);
    }

    private static final class Rect {
        final int x;
        final int y;
        final int w;
        final int h;

        Rect(int x, int y, int w, int h) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }

        boolean contains(int mouseX, int mouseY) {
            return mouseX >= this.x && mouseX < this.x + this.w
                    && mouseY >= this.y && mouseY < this.y + this.h;
        }
    }
}
