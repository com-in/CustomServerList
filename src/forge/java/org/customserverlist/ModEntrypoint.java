package org.customserverlist;

import net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import org.customserverlist.client.EntryListScreen;

import java.nio.file.Path;

@Mod(CustomServerList.MODID)
public final class ModEntrypoint {
    public ModEntrypoint() {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenFactory.class,
                () -> new ConfigScreenFactory((minecraft, parent) -> new EntryListScreen(parent)));
    }

    public static Path configDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }
}
