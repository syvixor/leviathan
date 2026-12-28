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
 * Vanilla-styled configuration screen. Buttons toggle HUD elements,
 * backgrounds, and per-element size. Preview boxes can be dragged to
 * reposition them.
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
    private static final int BUTTON_UPDATE_CHECK = 13;
    private static final int BUTTON_FPS_SIZE = 14;
    private static final int BUTTON_CPS_SIZE = 15;
    private static final int BUTTON_EFFECTS_SIZE = 16;
    private static final int BUTTON_ARMOR_SIZE = 17;
    private static final int BUTTON_PING_SIZE = 18;
    private static final int BUTTON_FPS_MINUS = 19;
    private static final int BUTTON_FPS_PLUS = 20;
    private static final int BUTTON_CPS_MINUS = 21;
    private static final int BUTTON_CPS_PLUS = 22;
    private static final int BUTTON_PING_MINUS = 23;
    private static final int BUTTON_PING_PLUS = 24;
    private static final int BUTTON_EFFECTS_MINUS = 25;
    private static final int BUTTON_EFFECTS_PLUS = 26;
    private static final int BUTTON_ARMOR_MINUS = 27;
    private static final int BUTTON_ARMOR_PLUS = 28;

    private static final int OUTLINE_IDLE = 0x66FFFFFF;
    private static final int OUTLINE_ACTIVE = 0xFFFFFF00;
    private static final float[] SIZE_STEPS = {1.0F, 1.25F, 1.5F, 1.75F, 2.0F, 2.5F};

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
    private GuiButton fpsSizeButton;
    private GuiButton cpsSizeButton;
    private GuiButton pingSizeButton;
    private GuiButton effectsSizeButton;
    private GuiButton armorSizeButton;
    private GuiButton fpsMinusButton;
    private GuiButton fpsPlusButton;
    private GuiButton cpsMinusButton;
    private GuiButton cpsPlusButton;
    private GuiButton pingMinusButton;
    private GuiButton pingPlusButton;
    private GuiButton effectsMinusButton;
    private GuiButton effectsPlusButton;
    private GuiButton armorMinusButton;
    private GuiButton armorPlusButton;
    private GuiButton updateCheckerButton;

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
        int left = this.width / 2 - 155;
        int right = this.width / 2 + 5;
        int h = 20;
        int row = 22;
        int toggleW = 98;
        int bgW = 98;
        int smallW = 20;
        int sizeW = 66;
        int gap = 2;
        int b1 = left;
        int b2 = b1 + toggleW + gap;
        int bMinus = b2 + bgW + gap;
        int bSize = bMinus + smallW + gap;
        int bPlus = bSize + sizeW + gap;
        int y = 20;

        this.fpsButton = new GuiButton(BUTTON_FPS, b1, y, toggleW, h, fpsButtonText());
        this.fpsBackgroundButton = new GuiButton(BUTTON_FPS_BG, b2, y, bgW, h, backgroundButtonText(Leviathan.config.fpsBackgroundEnabled));
        this.fpsMinusButton = new GuiButton(BUTTON_FPS_MINUS, bMinus, y, smallW, h, "-");
        this.fpsSizeButton = new GuiButton(BUTTON_FPS_SIZE, bSize, y, sizeW, h, sizeButtonText(Leviathan.config.fpsScale));
        this.fpsPlusButton = new GuiButton(BUTTON_FPS_PLUS, bPlus, y, smallW, h, "+");
        y += row;

        this.cpsButton = new GuiButton(BUTTON_CPS, b1, y, toggleW, h, cpsButtonText());
        this.cpsBackgroundButton = new GuiButton(BUTTON_CPS_BG, b2, y, bgW, h, backgroundButtonText(Leviathan.config.cpsBackgroundEnabled));
        this.cpsMinusButton = new GuiButton(BUTTON_CPS_MINUS, bMinus, y, smallW, h, "-");
        this.cpsSizeButton = new GuiButton(BUTTON_CPS_SIZE, bSize, y, sizeW, h, sizeButtonText(Leviathan.config.cpsScale));
        this.cpsPlusButton = new GuiButton(BUTTON_CPS_PLUS, bPlus, y, smallW, h, "+");
        y += row;

        this.pingButton = new GuiButton(BUTTON_PING, b1, y, toggleW, h, pingButtonText());
        this.pingBackgroundButton = new GuiButton(BUTTON_PING_BG, b2, y, bgW, h, backgroundButtonText(Leviathan.config.pingBackgroundEnabled));
        this.pingMinusButton = new GuiButton(BUTTON_PING_MINUS, bMinus, y, smallW, h, "-");
        this.pingSizeButton = new GuiButton(BUTTON_PING_SIZE, bSize, y, sizeW, h, sizeButtonText(Leviathan.config.pingScale));
        this.pingPlusButton = new GuiButton(BUTTON_PING_PLUS, bPlus, y, smallW, h, "+");
        y += row;

        this.effectsButton = new GuiButton(BUTTON_EFFECTS, b1, y, toggleW, h, effectsButtonText());
        this.effectsBackgroundButton = new GuiButton(BUTTON_EFFECTS_BG, b2, y, bgW, h, backgroundButtonText(Leviathan.config.effectsBackgroundEnabled));
        this.effectsMinusButton = new GuiButton(BUTTON_EFFECTS_MINUS, bMinus, y, smallW, h, "-");
        this.effectsSizeButton = new GuiButton(BUTTON_EFFECTS_SIZE, bSize, y, sizeW, h, sizeButtonText(Leviathan.config.effectsScale));
        this.effectsPlusButton = new GuiButton(BUTTON_EFFECTS_PLUS, bPlus, y, smallW, h, "+");
        y += row;

        this.armorButton = new GuiButton(BUTTON_ARMOR, b1, y, toggleW, h, armorButtonText());
        this.armorBackgroundButton = new GuiButton(BUTTON_ARMOR_BG, b2, y, bgW, h, backgroundButtonText(Leviathan.config.armorBackgroundEnabled));
        this.armorMinusButton = new GuiButton(BUTTON_ARMOR_MINUS, bMinus, y, smallW, h, "-");
        this.armorSizeButton = new GuiButton(BUTTON_ARMOR_SIZE, bSize, y, sizeW, h, sizeButtonText(Leviathan.config.armorScale));
        this.armorPlusButton = new GuiButton(BUTTON_ARMOR_PLUS, bPlus, y, smallW, h, "+");
        y += row + 6;

        // One feature/control on a row = left; two = left/right.
        this.buttonList.add(this.fpsButton);
        this.buttonList.add(this.fpsBackgroundButton);
        this.buttonList.add(this.fpsMinusButton);
        this.buttonList.add(this.fpsSizeButton);
        this.buttonList.add(this.fpsPlusButton);

        this.buttonList.add(this.cpsButton);
        this.buttonList.add(this.cpsBackgroundButton);
        this.buttonList.add(this.cpsMinusButton);
        this.buttonList.add(this.cpsSizeButton);
        this.buttonList.add(this.cpsPlusButton);

        this.buttonList.add(this.pingButton);
        this.buttonList.add(this.pingBackgroundButton);
        this.buttonList.add(this.pingMinusButton);
        this.buttonList.add(this.pingSizeButton);
        this.buttonList.add(this.pingPlusButton);

        this.buttonList.add(this.effectsButton);
        this.buttonList.add(this.effectsBackgroundButton);
        this.buttonList.add(this.effectsMinusButton);
        this.buttonList.add(this.effectsSizeButton);
        this.buttonList.add(this.effectsPlusButton);

        this.buttonList.add(this.armorButton);
        this.buttonList.add(this.armorBackgroundButton);
        this.buttonList.add(this.armorMinusButton);
        this.buttonList.add(this.armorSizeButton);
        this.buttonList.add(this.armorPlusButton);

        this.buttonList.add(new GuiButton(BUTTON_RESET, left, y, 150, 20, "Reset Positions"));
        this.buttonList.add(new GuiButton(BUTTON_AUTHOR, right, y, 150, 20, "Author"));
        y += 24;

        this.updateCheckerButton = new GuiButton(BUTTON_UPDATE_CHECK, left, y, 150, 20, updateCheckerButtonText());
        this.buttonList.add(this.updateCheckerButton);

        this.buttonList.add(new GuiButton(BUTTON_DONE, this.width / 2 - 100, this.height - 28, 200, 20, "Done"));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRendererObj, "Leviathan Settings", this.width / 2, 8, 0xFFFFFF);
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
                    fps.x, fps.y, config.fpsBackgroundEnabled, config.fpsScale);
            this.highlight(fps, DragTarget.FPS, mouseX, mouseY);
        }

        if (config.cpsEnabled) {
            Rect cps = this.cpsRect();
            HudBox.draw(font, HudOverlay.CPS_LABEL, Integer.toString(HudOverlay.getLeftCps()),
                    cps.x, cps.y, config.cpsBackgroundEnabled, config.cpsScale);
            this.highlight(cps, DragTarget.CPS, mouseX, mouseY);
        }

        if (config.pingEnabled) {
            Rect ping = this.pingRect();
            HudBox.draw(font, HudOverlay.PING_LABEL, HudOverlay.getPing() + "ms",
                    ping.x, ping.y, config.pingBackgroundEnabled, config.pingScale);
            this.highlight(ping, DragTarget.PING, mouseX, mouseY);
        }

        if (config.effectsEnabled) {
            List<HudBox.Line> effects = this.previewEffects();
            Rect effectsRect = this.effectsRect(effects);
            HudBox.draw(font, effects, effectsRect.x, effectsRect.y, config.effectsBackgroundEnabled, config.effectsScale);
            this.highlight(effectsRect, DragTarget.EFFECTS, mouseX, mouseY);
        }

        if (config.armorEnabled) {
            List<HudBox.Line> armor = this.previewArmor();
            Rect armorRect = this.armorRect(armor);
            HudBox.draw(font, armor, armorRect.x, armorRect.y, config.armorBackgroundEnabled, config.armorScale);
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
            if (this.tryBeginDrag(DragTarget.FPS, this.fpsRect(), Leviathan.config.fpsEnabled, mouseX, mouseY)) return;
            if (this.tryBeginDrag(DragTarget.CPS, this.cpsRect(), Leviathan.config.cpsEnabled, mouseX, mouseY)) return;
            if (this.tryBeginDrag(DragTarget.PING, this.pingRect(), Leviathan.config.pingEnabled, mouseX, mouseY)) return;
            if (this.tryBeginDrag(DragTarget.EFFECTS, this.effectsRect(this.previewEffects()), Leviathan.config.effectsEnabled, mouseX, mouseY)) return;
            if (this.tryBeginDrag(DragTarget.ARMOR, this.armorRect(this.previewArmor()), Leviathan.config.armorEnabled, mouseX, mouseY)) return;
        }

        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    private boolean tryBeginDrag(DragTarget target, Rect rect, boolean enabled, int mouseX, int mouseY) {
        if (!enabled || !rect.contains(mouseX, mouseY)) {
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
        } else if (button == this.cpsButton) {
            config.cpsEnabled = !config.cpsEnabled;
            this.cpsButton.displayString = cpsButtonText();
        } else if (button == this.effectsButton) {
            config.effectsEnabled = !config.effectsEnabled;
            this.effectsButton.displayString = effectsButtonText();
        } else if (button == this.armorButton) {
            config.armorEnabled = !config.armorEnabled;
            this.armorButton.displayString = armorButtonText();
        } else if (button == this.pingButton) {
            config.pingEnabled = !config.pingEnabled;
            this.pingButton.displayString = pingButtonText();
        } else if (button == this.fpsBackgroundButton) {
            config.fpsBackgroundEnabled = !config.fpsBackgroundEnabled;
            this.fpsBackgroundButton.displayString = backgroundButtonText(config.fpsBackgroundEnabled);
        } else if (button == this.cpsBackgroundButton) {
            config.cpsBackgroundEnabled = !config.cpsBackgroundEnabled;
            this.cpsBackgroundButton.displayString = backgroundButtonText(config.cpsBackgroundEnabled);
        } else if (button == this.effectsBackgroundButton) {
            config.effectsBackgroundEnabled = !config.effectsBackgroundEnabled;
            this.effectsBackgroundButton.displayString = backgroundButtonText(config.effectsBackgroundEnabled);
        } else if (button == this.armorBackgroundButton) {
            config.armorBackgroundEnabled = !config.armorBackgroundEnabled;
            this.armorBackgroundButton.displayString = backgroundButtonText(config.armorBackgroundEnabled);
        } else if (button == this.pingBackgroundButton) {
            config.pingBackgroundEnabled = !config.pingBackgroundEnabled;
            this.pingBackgroundButton.displayString = backgroundButtonText(config.pingBackgroundEnabled);
        } else if (button == this.fpsMinusButton) {
            config.fpsScale = stepSize(config.fpsScale, -1);
            this.fpsSizeButton.displayString = sizeButtonText(config.fpsScale);
        } else if (button == this.fpsPlusButton) {
            config.fpsScale = stepSize(config.fpsScale, 1);
            this.fpsSizeButton.displayString = sizeButtonText(config.fpsScale);
        } else if (button == this.cpsMinusButton) {
            config.cpsScale = stepSize(config.cpsScale, -1);
            this.cpsSizeButton.displayString = sizeButtonText(config.cpsScale);
        } else if (button == this.cpsPlusButton) {
            config.cpsScale = stepSize(config.cpsScale, 1);
            this.cpsSizeButton.displayString = sizeButtonText(config.cpsScale);
        } else if (button == this.pingMinusButton) {
            config.pingScale = stepSize(config.pingScale, -1);
            this.pingSizeButton.displayString = sizeButtonText(config.pingScale);
        } else if (button == this.pingPlusButton) {
            config.pingScale = stepSize(config.pingScale, 1);
            this.pingSizeButton.displayString = sizeButtonText(config.pingScale);
        } else if (button == this.effectsMinusButton) {
            config.effectsScale = stepSize(config.effectsScale, -1);
            this.effectsSizeButton.displayString = sizeButtonText(config.effectsScale);
        } else if (button == this.effectsPlusButton) {
            config.effectsScale = stepSize(config.effectsScale, 1);
            this.effectsSizeButton.displayString = sizeButtonText(config.effectsScale);
        } else if (button == this.armorMinusButton) {
            config.armorScale = stepSize(config.armorScale, -1);
            this.armorSizeButton.displayString = sizeButtonText(config.armorScale);
        } else if (button == this.armorPlusButton) {
            config.armorScale = stepSize(config.armorScale, 1);
            this.armorSizeButton.displayString = sizeButtonText(config.armorScale);
        } else if (button == this.fpsSizeButton || button == this.cpsSizeButton || button == this.pingSizeButton
                || button == this.effectsSizeButton || button == this.armorSizeButton) {
            // Size is controlled by +/- buttons.
            return;
        } else if (button.id == BUTTON_RESET) {
            config.resetPositions();
            this.syncSizeButtons();
        } else if (button.id == BUTTON_AUTHOR) {
            config.save();
            this.mc.displayGuiScreen(new GuiAuthorPrompt(this));
            return;
        } else if (button == this.updateCheckerButton) {
            config.updateCheckerEnabled = !config.updateCheckerEnabled;
            this.updateCheckerButton.displayString = updateCheckerButtonText();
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
            return;
        } else {
            return;
        }

        config.save();
    }

    @Override
    public void onGuiClosed() {
        if (Leviathan.config != null) {
            Leviathan.config.save();
        }
        super.onGuiClosed();
    }

    private void syncSizeButtons() {
        LeviathanConfig config = Leviathan.config;
        this.fpsSizeButton.displayString = sizeButtonText(config.fpsScale);
        this.cpsSizeButton.displayString = sizeButtonText(config.cpsScale);
        this.pingSizeButton.displayString = sizeButtonText(config.pingScale);
        this.effectsSizeButton.displayString = sizeButtonText(config.effectsScale);
        this.armorSizeButton.displayString = sizeButtonText(config.armorScale);
    }

    private void applyDrag(int mouseX, int mouseY) {
        Rect rect = this.currentRect(this.dragging);
        if (rect == null) {
            return;
        }

        int x = HudBox.clampX(mouseX - this.dragOffsetX, this.width, rect.w);
        int y = HudBox.clampY(mouseY - this.dragOffsetY, this.height, rect.h);
        double normalizedX = HudBox.normalizeX(x, this.width, rect.w);
        double normalizedY = HudBox.normalizeY(y, this.height, rect.h);
        this.setPosition(this.dragging, normalizedX, normalizedY);
    }

    private Rect currentRect(DragTarget target) {
        switch (target) {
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

    private void setPosition(DragTarget target, double x, double y) {
        LeviathanConfig config = Leviathan.config;
        switch (target) {
            case FPS:
                config.fpsX = x;
                config.fpsY = y;
                break;
            case CPS:
                config.cpsX = x;
                config.cpsY = y;
                break;
            case PING:
                config.pingX = x;
                config.pingY = y;
                break;
            case EFFECTS:
                config.effectsX = x;
                config.effectsY = y;
                break;
            case ARMOR:
                config.armorX = x;
                config.armorY = y;
                break;
            default:
                break;
        }
    }

    private List<HudBox.Line> previewEffects() {
        List<HudBox.Line> lines = HudContent.effectLines(this.mc);
        return lines.isEmpty() ? HudContent.sampleEffectLines() : lines;
    }

    private List<HudBox.Line> previewArmor() {
        List<HudBox.Line> lines = HudContent.armorPreviewLines(this.mc);
        return lines.isEmpty() ? HudContent.sampleArmorLines() : lines;
    }

    private Rect fpsRect() {
        String value = Integer.toString(Minecraft.getDebugFPS());
        int baseWidth = HudBox.width(this.fontRendererObj, HudOverlay.FPS_LABEL, value);
        int baseHeight = HudBox.height(this.fontRendererObj);
        return this.rectFor(Leviathan.config.fpsScale, baseWidth, baseHeight,
                Leviathan.config.fpsX, Leviathan.config.fpsY, HudBox.MARGIN, HudBox.MARGIN);
    }

    private Rect cpsRect() {
        String value = Integer.toString(HudOverlay.getLeftCps());
        int baseWidth = HudBox.width(this.fontRendererObj, HudOverlay.CPS_LABEL, value);
        int baseHeight = HudBox.height(this.fontRendererObj);
        return this.rectFor(Leviathan.config.cpsScale, baseWidth, baseHeight,
                Leviathan.config.cpsX, Leviathan.config.cpsY, HudBox.MARGIN, HudBox.defaultCpsY(this.fontRendererObj));
    }

    private Rect pingRect() {
        String value = HudOverlay.getPing() + "ms";
        int baseWidth = HudBox.width(this.fontRendererObj, HudOverlay.PING_LABEL, value);
        int baseHeight = HudBox.height(this.fontRendererObj);
        return this.rectFor(Leviathan.config.pingScale, baseWidth, baseHeight,
                Leviathan.config.pingX, Leviathan.config.pingY, HudBox.MARGIN, HudBox.defaultPingY(this.fontRendererObj));
    }

    private Rect effectsRect(List<HudBox.Line> lines) {
        int baseWidth = HudBox.width(this.fontRendererObj, lines);
        int baseHeight = HudBox.height(this.fontRendererObj, lines);
        int defaultX = this.width - HudBox.scaledWidth(baseWidth, Leviathan.config.effectsScale) - HudBox.MARGIN;
        return this.rectFor(Leviathan.config.effectsScale, baseWidth, baseHeight,
                Leviathan.config.effectsX, Leviathan.config.effectsY, defaultX, HudBox.MARGIN);
    }

    private Rect armorRect(List<HudBox.Line> lines) {
        int baseWidth = HudBox.width(this.fontRendererObj, lines);
        int baseHeight = HudBox.height(this.fontRendererObj, lines);
        int sw = HudBox.scaledWidth(baseWidth, Leviathan.config.armorScale);
        int sh = HudBox.scaledHeight(baseHeight, Leviathan.config.armorScale);
        int defaultX = this.width - sw - HudBox.MARGIN;
        int defaultY = this.height - sh - HudBox.MARGIN;
        return this.rectFor(Leviathan.config.armorScale, baseWidth, baseHeight,
                Leviathan.config.armorX, Leviathan.config.armorY, defaultX, defaultY);
    }

    private Rect rectFor(float scale, int baseWidth, int baseHeight,
                         Double normalizedX, Double normalizedY, int defaultX, int defaultY) {
        int w = HudBox.scaledWidth(baseWidth, scale);
        int h = HudBox.scaledHeight(baseHeight, scale);
        int x = HudBox.resolveX(normalizedX, this.width, w, defaultX);
        int y = HudBox.resolveY(normalizedY, this.height, h, defaultY);
        return new Rect(x, y, w, h);
    }

    private static float stepSize(float current, int direction) {
        int index = closestSizeIndex(current);
        int next = Math.max(0, Math.min(SIZE_STEPS.length - 1, index + direction));
        return SIZE_STEPS[next];
    }

    private static int closestSizeIndex(float current) {
        int bestIndex = 0;
        float bestDistance = Float.MAX_VALUE;
        for (int i = 0; i < SIZE_STEPS.length; i++) {
            float distance = Math.abs(current - SIZE_STEPS[i]);
            if (distance < bestDistance) {
                bestDistance = distance;
                bestIndex = i;
            }
        }
        return bestIndex;
    }

    private static String sizeButtonText(float scale) {
        int percent = Math.round(scale * 100.0F);
        return percent + "%";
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

    private String updateCheckerButtonText() {
        return "Update Check " + onOff(Leviathan.config.updateCheckerEnabled);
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
