package dev.syvixor.leviathan;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;

import java.util.List;

/**
 * Draws and positions the HUD boxes, e.g. {@code [FPS] 143}, an armor row
 * with the item's icon, or an effect row with the effect icon beside the
 * name and duration. Shared by the in-game overlay and the configuration
 * preview so both always look and behave the same.
 */
public final class HudBox {
    public static final int MARGIN = 4;
    public static final int PADDING_X = 3;
    public static final int PADDING_Y = 2;
    private static final int STACK_GAP = 2;
    private static final int LINE_GAP = 2;
    private static final int ICON_GAP = 3;
    private static final int ITEM_ICON_SIZE = 16;
    private static final int EFFECT_ICON_SIZE = 18;
    private static final float TEXTURE_SIZE = 256.0F;
    private static final ResourceLocation INVENTORY_TEXTURE =
            new ResourceLocation("textures/gui/container/inventory.png");

    /** 50% black background, used when a box's background is enabled. */
    public static final int BACKGROUND_COLOR = 0x80000000;
    /** Minecraft yellow, used for labels such as [FPS] / [CPS] and effect names. */
    public static final int LABEL_COLOR = 0xFFFF55;
    public static final int VALUE_COLOR = 0xFFFFFF;

    private HudBox() {
    }

    /**
     * One row inside a HUD box. A plain row shows a yellow label and a white
     * value on one line. An item row shows an armor icon followed by its
     * durability value. An effect row shows the effect icon on the left with
     * the effect name above its duration on the right.
     */
    public static final class Line {
        public final String label;
        public final String value;
        private final ItemStack itemIcon;
        private final PotionEffect effectIcon;
        private final boolean stacked;
        private final int durabilityCurrent;
        private final int durabilityMax;

        private Line(String label, String value, ItemStack itemIcon, PotionEffect effectIcon,
                     boolean stacked, int durabilityCurrent, int durabilityMax) {
            this.label = label;
            this.value = value;
            this.itemIcon = itemIcon;
            this.effectIcon = effectIcon;
            this.stacked = stacked;
            this.durabilityCurrent = durabilityCurrent;
            this.durabilityMax = durabilityMax;
        }

        /** A plain text-only row. */
        public Line(String label, String value) {
            this(label, value, null, null, false, -1, -1);
        }

        /** A row with an armor / item icon on the left and a single value beside it. */
        public static Line withItem(String value, ItemStack itemIcon) {
            return new Line("", value, itemIcon, null, false, -1, -1);
        }

        /** A row with an armor icon and colored current durability / max durability. */
        public static Line withDurability(int current, int max, ItemStack itemIcon) {
            return new Line("", current + "/" + max, itemIcon, null, false, current, max);
        }

        /** A row with the effect icon on the left, name on top, duration below. */
        public static Line withEffect(String name, String duration, PotionEffect effectIcon) {
            return new Line(name, duration, null, effectIcon, true, -1, -1);
        }

        boolean hasLabel() {
            return !this.label.isEmpty();
        }

        boolean hasDurability() {
            return this.durabilityMax > 0;
        }

        int iconSize() {
            if (this.itemIcon != null) {
                return ITEM_ICON_SIZE;
            }
            if (this.effectIcon != null) {
                Potion potion = potionFor(this.effectIcon);
                if (potion != null && potion.hasStatusIcon()) {
                    return EFFECT_ICON_SIZE;
                }
            }
            return 0;
        }
    }

    public static int width(FontRenderer font, String label, String value) {
        return font.getStringWidth(label + " " + value) + PADDING_X * 2;
    }

    public static int width(FontRenderer font, List<Line> lines) {
        int contentWidth = 0;
        for (Line line : lines) {
            int icon = line.iconSize();
            int textWidth;
            if (line.stacked) {
                textWidth = Math.max(font.getStringWidth(line.label), font.getStringWidth(line.value));
            } else if (line.hasLabel()) {
                textWidth = font.getStringWidth(line.label + " " + line.value);
            } else {
                textWidth = font.getStringWidth(line.value);
            }
            int rowWidth = textWidth + (icon > 0 ? icon + ICON_GAP : 0);
            contentWidth = Math.max(contentWidth, rowWidth);
        }
        return contentWidth + PADDING_X * 2;
    }

    /** Height of a single-line text box. */
    public static int height(FontRenderer font) {
        return font.FONT_HEIGHT + PADDING_Y * 2;
    }

    public static int height(FontRenderer font, List<Line> lines) {
        int contentHeight = 0;
        for (int i = 0; i < lines.size(); i++) {
            contentHeight += rowHeight(font, lines.get(i));
            if (i + 1 < lines.size()) {
                contentHeight += LINE_GAP;
            }
        }
        return contentHeight + PADDING_Y * 2;
    }

    private static int rowHeight(FontRenderer font, Line line) {
        int textHeight = line.stacked ? font.FONT_HEIGHT * 2 : font.FONT_HEIGHT;
        return Math.max(textHeight, line.iconSize());
    }

    /** Default Y position for the CPS box, directly below the FPS box. */
    public static int defaultCpsY(FontRenderer font) {
        return MARGIN + height(font) + STACK_GAP;
    }

    /** Default Y position for the Ping box, directly below the CPS box. */
    public static int defaultPingY(FontRenderer font) {
        return MARGIN + 2 * (height(font) + STACK_GAP);
    }

    public static int scaledWidth(int width, float scale) {
        return Math.max(1, Math.round(width * scale));
    }

    public static int scaledHeight(int height, float scale) {
        return Math.max(1, Math.round(height * scale));
    }

    public static void draw(FontRenderer font, String label, String value, int x, int y, boolean backgroundEnabled) {
        draw(font, label, value, x, y, backgroundEnabled, 1.0F);
    }

    public static void draw(FontRenderer font, List<Line> lines, int x, int y, boolean backgroundEnabled) {
        draw(font, lines, x, y, backgroundEnabled, 1.0F);
    }

    public static void draw(FontRenderer font, String label, String value, int x, int y,
                            boolean backgroundEnabled, float scale) {
        int w = width(font, label, value);
        int h = height(font);
        boolean scaled = Math.abs(scale - 1.0F) >= 0.001F;
        if (scaled) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y, 0.0F);
            GlStateManager.scale(scale, scale, 1.0F);
            GlStateManager.translate(-x, -y, 0.0F);
        }
        drawBackground(x, y, w, h, backgroundEnabled);
        drawLine(font, label, value, x + PADDING_X, y + PADDING_Y);
        if (scaled) {
            GlStateManager.popMatrix();
        }
    }

    public static void draw(FontRenderer font, List<Line> lines, int x, int y,
                            boolean backgroundEnabled, float scale) {
        int w = width(font, lines);
        int h = height(font, lines);
        boolean scaled = Math.abs(scale - 1.0F) >= 0.001F;
        if (scaled) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y, 0.0F);
            GlStateManager.scale(scale, scale, 1.0F);
            GlStateManager.translate(-x, -y, 0.0F);
        }
        drawBackground(x, y, w, h, backgroundEnabled);

        int leftX = x + PADDING_X;
        int rowY = y + PADDING_Y;
        for (Line line : lines) {
            int icon = line.iconSize();
            int rowHeight = rowHeight(font, line);

            if (icon > 0) {
                int iconY = rowY + (rowHeight - icon) / 2;
                if (line.itemIcon != null) {
                    // Keep 16px icon at top, durability bar sits below it.
                    drawItemIcon(line.itemIcon, leftX, iconY);
                } else {
                    drawEffectIcon(line.effectIcon, leftX, iconY);
                }
            }

            int textX = leftX + (icon > 0 ? icon + ICON_GAP : 0);
            if (line.stacked) {
                int textHeight = font.FONT_HEIGHT * 2;
                int textY = rowY + (rowHeight - textHeight) / 2;
                font.drawStringWithShadow(line.label, textX, textY, LABEL_COLOR);
                font.drawStringWithShadow(line.value, textX, textY + font.FONT_HEIGHT, VALUE_COLOR);
            } else if (line.hasLabel()) {
                int textY = rowY + (rowHeight - font.FONT_HEIGHT + 1) / 2;
                drawLine(font, line.label, line.value, textX, textY);
            } else if (line.hasDurability()) {
                int textY = rowY + (rowHeight - font.FONT_HEIGHT + 1) / 2;
                drawDurabilityValue(font, line.durabilityCurrent, line.durabilityMax, textX, textY);
            } else {
                int textY = rowY + (rowHeight - font.FONT_HEIGHT + 1) / 2;
                font.drawStringWithShadow(line.value, textX, textY, VALUE_COLOR);
            }
            rowY += rowHeight + LINE_GAP;
        }
        if (scaled) {
            GlStateManager.popMatrix();
        }
    }

    private static void drawBackground(int x, int y, int width, int height, boolean enabled) {
        if (enabled) {
            Gui.drawRect(x, y, x + width, y + height, BACKGROUND_COLOR);
        }
    }

    private static void drawLine(FontRenderer font, String label, String value, int x, int y) {
        font.drawStringWithShadow(label, x, y, LABEL_COLOR);
        font.drawStringWithShadow(value, x + font.getStringWidth(label + " "), y, VALUE_COLOR);
    }

    private static void drawDurabilityValue(FontRenderer font, int current, int max, int x, int y) {
        String currentText = String.valueOf(current);
        String maxText = "/" + max;
        font.drawStringWithShadow(currentText, x, y, durabilityColor(current, max));
        font.drawStringWithShadow(maxText, x + font.getStringWidth(currentText), y, VALUE_COLOR);
    }

    private static int durabilityColor(int current, int max) {
        if (max <= 0) {
            return VALUE_COLOR;
        }
        double ratio = current / (double) max;
        if (ratio < 0.10D) {
            return 0xFF5555; // red
        }
        if (ratio < 0.50D) {
            return 0xFFAA00; // orange
        }
        return 0x55FF55; // green
    }

    private static void drawItemIcon(ItemStack stack, int x, int y) {
        Minecraft mc = Minecraft.getMinecraft();
        RenderItem renderItem = mc.getRenderItem();
        float previousZLevel = renderItem.zLevel;
        renderItem.zLevel = 0.0F;

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        RenderHelper.enableGUIStandardItemLighting();
        renderItem.renderItemAndEffectIntoGUI(stack, x, y);
        RenderHelper.disableStandardItemLighting();

        renderItem.zLevel = previousZLevel;
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static int getDurabilityColor(double health) {
        // Green -> red like vanilla.
        float h = (float) Math.max(0.0D, Math.min(1.0D, health));
        int r = (int) (255.0F * (1.0F - h));
        int g = (int) (255.0F * h);
        return 0xFF000000 | (r << 16) | (g << 8);
    }

    private static void drawEffectIcon(PotionEffect effect, int x, int y) {
        Potion potion = potionFor(effect);
        if (potion == null || !potion.hasStatusIcon()) {
            return;
        }

        int index = potion.getStatusIconIndex();
        int u = (index % 8) * EFFECT_ICON_SIZE;
        int v = 198 + (index / 8) * EFFECT_ICON_SIZE;

        Minecraft mc = Minecraft.getMinecraft();
        TextureManager textureManager = mc.getTextureManager();
        textureManager.bindTexture(INVENTORY_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        Gui.drawModalRectWithCustomSizedTexture(x, y, (float) u, (float) v,
                EFFECT_ICON_SIZE, EFFECT_ICON_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static Potion potionFor(PotionEffect effect) {
        int id = effect.getPotionID();
        if (id < 0 || id >= Potion.potionTypes.length) {
            return null;
        }
        return Potion.potionTypes[id];
    }

    public static int resolveX(Double normalized, int screenWidth, int boxWidth, int defaultX) {
        if (normalized == null) {
            return clampX(defaultX, screenWidth, boxWidth);
        }
        int min = MARGIN;
        int max = Math.max(min, screenWidth - boxWidth - MARGIN);
        double t = Math.max(0.0D, Math.min(1.0D, normalized));
        return min + (int) Math.round(t * (max - min));
    }

    public static int resolveY(Double normalized, int screenHeight, int boxHeight, int defaultY) {
        if (normalized == null) {
            return clampY(defaultY, screenHeight, boxHeight);
        }
        int min = MARGIN;
        int max = Math.max(min, screenHeight - boxHeight - MARGIN);
        double t = Math.max(0.0D, Math.min(1.0D, normalized));
        return min + (int) Math.round(t * (max - min));
    }

    public static int clampX(int x, int screenWidth, int boxWidth) {
        int min = MARGIN;
        int max = Math.max(min, screenWidth - boxWidth - MARGIN);
        return Math.max(min, Math.min(x, max));
    }

    public static int clampY(int y, int screenHeight, int boxHeight) {
        int min = MARGIN;
        int max = Math.max(min, screenHeight - boxHeight - MARGIN);
        return Math.max(min, Math.min(y, max));
    }

    public static double normalizeX(int pixelX, int screenWidth, int boxWidth) {
        int min = MARGIN;
        int max = Math.max(min, screenWidth - boxWidth - MARGIN);
        if (max == min) {
            return 0.0D;
        }
        double t = (pixelX - min) / (double) (max - min);
        return Math.max(0.0D, Math.min(1.0D, t));
    }

    public static double normalizeY(int pixelY, int screenHeight, int boxHeight) {
        int min = MARGIN;
        int max = Math.max(min, screenHeight - boxHeight - MARGIN);
        if (max == min) {
            return 0.0D;
        }
        double t = (pixelY - min) / (double) (max - min);
        return Math.max(0.0D, Math.min(1.0D, t));
    }
}
