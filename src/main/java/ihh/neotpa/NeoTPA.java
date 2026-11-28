package ihh.neotpa;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = NeoTPA.MODID)
public class NeoTPA {
    public static final String MODID = "neotpa";

    public NeoTPA(ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, NeoTPAConfig.SPEC);
        NeoForge.EVENT_BUS.addListener(TPACommands::registerCommands);
        NeoForge.EVENT_BUS.addListener(TPAManager::tick);
        NeoForge.EVENT_BUS.addListener(TPAManager::playerLoggedOut);
        NeoForge.EVENT_BUS.addListener(TPAManager::playerCloned);
        NeoForge.EVENT_BUS.addListener(TPAManager::serverStopped);
    }
}
