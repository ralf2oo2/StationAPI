package net.modificationstation.stationapi.impl.client.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.render.Tessellator;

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
}
