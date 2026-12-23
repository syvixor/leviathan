package dev.syvixor.leviathan;

import dev.syvixor.leviathan.gui.GuiLeviathanConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Adds a Leviathan button to the vanilla in-game pause menu (Esc) directly
 * above "Save and Quit to Title". To make room, the vanilla Save and Quit
 * button is shifted down by one row. Clicking Leviathan opens the config.
 */
public class PauseMenuIntegration {
    private static final int LEVIATHAN_BUTTON_ID = 19001;
    private static final int VANILLA_SAVE_AND_QUIT_ID = 1;

    @SubscribeEvent
    public void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!(event.gui instanceof GuiIngameMenu)) {
            return;
        }
        int center = event.gui.width / 2;
        int leviathanY = event.gui.height / 4 + 104;
        int saveAndQuitY = event.gui.height / 4 + 128;

        for (GuiButton button : event.buttonList) {
            if (button.id == VANILLA_SAVE_AND_QUIT_ID) {
                button.yPosition = saveAndQuitY;
            }
        }

        event.buttonList.add(new GuiButton(LEVIATHAN_BUTTON_ID, center - 100, leviathanY, 200, 20, "Leviathan"));
    }

    @SubscribeEvent
    public void onActionPerformed(GuiScreenEvent.ActionPerformedEvent.Post event) {
        if (event.gui instanceof GuiIngameMenu && event.button.id == LEVIATHAN_BUTTON_ID) {
            Minecraft.getMinecraft().displayGuiScreen(new GuiLeviathanConfig(event.gui));
        }
    }
}
