package org.customserverlist.client;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.ConfigScreenHandler.ConfigScreenFactory;

public final class ConfigScreenRegistration {
    private ConfigScreenRegistration() {}

    public static void register(ModContainer container) {
        container.registerExtensionPoint(ConfigScreenFactory.class,
                () -> new ConfigScreenFactory((minecraft, parent) -> new EntryListScreen(parent)));
    }
}
