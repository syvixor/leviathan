package dev.syvixor.leviathan;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(
        modid = Leviathan.MODID,
        name = Leviathan.NAME,
        version = Leviathan.VERSION,
        clientSideOnly = true,
        acceptedMinecraftVersions = "[1.8.9]"
)
public class Leviathan {
    public static final String MODID = "leviathan";
    public static final String NAME = "Leviathan";
    public static final String VERSION = "1.1.1";

    public static LeviathanConfig config;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        config = LeviathanConfig.load(event.getModConfigurationDirectory());
        MinecraftForge.EVENT_BUS.register(new HudOverlay());
        MinecraftForge.EVENT_BUS.register(new PauseMenuIntegration());
        ClientRegistry.registerKeyBinding(HudOverlay.OPEN_CONFIG);
        ClientRegistry.registerKeyBinding(HudOverlay.TOGGLE_HUD);

        if (config.updateCheckerEnabled) {
            UpdateChecker updateChecker = new UpdateChecker();
            MinecraftForge.EVENT_BUS.register(updateChecker);
            updateChecker.checkAsync();
        }
    }
}
