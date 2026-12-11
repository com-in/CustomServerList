package org.customserverlist;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import org.customserverlist.client.ConfigScreenRegistration;

import java.nio.file.Path;

@Mod(CustomServerList.MODID)
public final class ModEntrypoint {
    public ModEntrypoint(ModContainer container) {
        ConfigScreenRegistration.register(container);
    }

    public static Path configDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }
}
