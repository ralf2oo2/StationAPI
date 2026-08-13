package net.modificationstation.stationapi.impl.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.render.Tessellator;
import net.modificationstation.stationapi.impl.client.gui.pack.ResourcePackOrganizer;

public class PackListWidget extends EntryListWidget {
    public PackListWidget(Minecraft minecraft, int width, int height) {
        super(minecraft, width, height, 32, height - 55 + 4, 36);
    }

    @Override
    protected int getEntryCount() {
        return 0;
    }

    @Override
    protected void entryClicked(int index, boolean doubleClick) {

    }

    @Override
    protected boolean isSelectedEntry(int index) {
        return false;
    }

    @Override
    protected void renderBackground() {

    }

    @Override
    protected void renderEntry(int index, int x, int y, int i, Tessellator tessellator) {

    }

    @Environment(EnvType.CLIENT)
    public static class ResourcePackEntry {
        private PackListWidget widget;
        private final Minecraft minecraft;
        private final Screen screen;
        private final ResourcePackOrganizer.Pack pack;
        private final String displayName;
        private final String description;
        private final String incompatibleText;
        private final String compatibilityNotificationText;

        public ResourcePackEntry(Minecraft minecraft, PackListWidget widget, Screen screen, ResourcePackOrganizer.Pack pack) {
            this.minecraft = minecraft;
            this.screen = screen;
            this.pack = pack;
            this.widget = widget;
        }
    }
}
