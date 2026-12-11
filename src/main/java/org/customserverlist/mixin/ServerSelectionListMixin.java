package org.customserverlist.mixin;

import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import org.customserverlist.client.CustomEntryRow;
import org.customserverlist.config.EntryManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ServerSelectionList.class)
abstract class ServerSelectionListMixin {
    @Shadow @Final private JoinMultiplayerScreen screen;
    @Shadow @Final private ServerSelectionList.Entry lanHeader;
    @Unique private List<CustomEntryRow.Server> customserverlist$rows;
    @Unique private ServerSelectionList.Entry customserverlist$previousSelection;

    @Unique
    private ServerSelectionList customserverlist$list() {
        return (ServerSelectionList) (Object) this;
    }

    @Inject(method = "refreshEntries", at = @At("HEAD"))
    private void customserverlist$rememberSelection(CallbackInfo ci) {
        customserverlist$previousSelection = customserverlist$list().getSelected();
    }

    @Inject(method = "refreshEntries", at = @At("TAIL"))
    private void customserverlist$addEntries(CallbackInfo ci) {
        var previousSelection = customserverlist$previousSelection;
        customserverlist$previousSelection = null;
        if (customserverlist$rows == null) {
            EntryManager.reloadForList();
            customserverlist$rows = EntryManager.forScreen("multiplayer").stream()
                    .map(entry -> new CustomEntryRow.Server(entry, screen))
                    .toList();
        }
        if (customserverlist$rows.isEmpty()) {
            return;
        }

        ServerSelectionList list = customserverlist$list();
        int pinnedIndex = 0;
        int lanIndex = list.children().indexOf(lanHeader);
        for (CustomEntryRow.Server row : customserverlist$rows) {
            list.children().add(row.pinned() ? pinnedIndex++ : lanIndex, row);
            lanIndex++;
        }
        list.setScrollAmount(list.getScrollAmount());
        if (previousSelection instanceof CustomEntryRow.Server) {
            list.setSelected(previousSelection);
        }
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void customserverlist$releaseIcons(CallbackInfo ci) {
        if (customserverlist$rows != null) {
            customserverlist$rows.forEach(CustomEntryRow.Server::close);
        }
    }
}
