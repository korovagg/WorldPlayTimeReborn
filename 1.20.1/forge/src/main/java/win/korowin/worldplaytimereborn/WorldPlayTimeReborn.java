package win.korowin.worldplaytimereborn;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.GameShuttingDownEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import win.korowin.worldplaytimereborn.client.config.cloth.ClothConfigCheck;
import win.korowin.worldplaytimereborn.client.config.cloth.ClothConfigScreenMaker;
import win.korowin.worldplaytimereborn.client.handler.EventHandlerCommon;
import win.korowin.worldplaytimereborn.config.ServerPlayTimeManager;
import win.korowin.worldplaytimereborn.config.WptConfig;

@Mod(WorldPlayTimeReborn.MOD_ID)
public class WorldPlayTimeReborn {
    public static final String MOD_ID = "worldplaytimereborn";
    public static final Logger LOGGER = LogUtils.getLogger();

    public WorldPlayTimeReborn() {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            init();

            MinecraftForge.EVENT_BUS.addListener(WorldPlayTimeReborn::onClientTick);
            MinecraftForge.EVENT_BUS.addListener(WorldPlayTimeReborn::onShutDown);
            MinecraftForge.EVENT_BUS.addListener(WorldPlayTimeReborn::onLoggedOut);

            if (ClothConfigCheck.isInstalled()) {
                ModLoadingContext.get().registerExtensionPoint(
                        ConfigScreenHandler.ConfigScreenFactory.class,
                        () -> new ConfigScreenHandler.ConfigScreenFactory((mc, screen) -> ClothConfigScreenMaker.create(screen))
                );
            }
        });
    }

    public static void init() {
        WptConfig.init();
        ServerPlayTimeManager.load();
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    private static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase == TickEvent.Phase.END) {
            EventHandlerCommon.onClientTick();
        }
    }

    private static void onShutDown(GameShuttingDownEvent e) {
        EventHandlerCommon.onLeavingGame();
    }

    private static void onLoggedOut(ClientPlayerNetworkEvent.LoggingOut e) {
        EventHandlerCommon.onLeaveServer();
    }
}
