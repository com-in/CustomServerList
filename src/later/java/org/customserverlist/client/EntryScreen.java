package org.customserverlist.client;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class EntryScreen extends Screen {
    protected EntryScreen(Component title) {
        super(title);
    }
}
