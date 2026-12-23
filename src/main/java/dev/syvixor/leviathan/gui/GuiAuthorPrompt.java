package dev.syvixor.leviathan.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.Sys;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;

/**
 * Small confirmation screen shown when the Author button is clicked.
 * Asks whether to open the author's GitHub profile in the browser.
 */
public class GuiAuthorPrompt extends GuiScreen {
    public static final String AUTHOR_URL = "https://github.com/syvixor";

    private static final int BUTTON_OPEN = 0;
    private static final int BUTTON_CANCEL = 1;

    private final GuiScreen parentScreen;

    public GuiAuthorPrompt(GuiScreen parentScreen) {
        this.parentScreen = parentScreen;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        int center = this.width / 2;
        int buttonY = this.height / 2 + 12;
        this.buttonList.add(new GuiButton(BUTTON_OPEN, center - 125, buttonY, 120, 20, "Open Link"));
        this.buttonList.add(new GuiButton(BUTTON_CANCEL, center + 5, buttonY, 120, 20, "Cancel"));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        int centerX = this.width / 2;
        this.drawCenteredString(this.fontRendererObj, "Author @syvixor", centerX, this.height / 2 - 48, 0xFFFFFF);
        this.drawCenteredString(this.fontRendererObj, "Do you want to visit:", centerX, this.height / 2 - 28, 0xFFFFFF);
        this.drawCenteredString(this.fontRendererObj, AUTHOR_URL, centerX, this.height / 2 - 14, 0xFFFF55);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == BUTTON_OPEN) {
            openAuthorLink();
        }
        this.mc.displayGuiScreen(this.parentScreen);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1) {
            this.mc.displayGuiScreen(this.parentScreen);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    private static void openAuthorLink() {
        try {
            if (!Sys.openURL(AUTHOR_URL) && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(AUTHOR_URL));
            }
        } catch (Exception e) {
            System.err.println("[Leviathan] Failed to open " + AUTHOR_URL + ": " + e.getMessage());
        }
    }
}
