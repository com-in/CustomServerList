package org.customserverlist.client;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public final class ConfigScreenRegistration {
    private ConfigScreenRegistration() {}

    public static void register(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (mod, parent) -> new EntryListScreen(parent));
    }
}
