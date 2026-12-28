package com.lx862.jcm.mod.gui.screen;

import com.lx862.amberui.gui.screen.BlockConfigListScreen;
import com.lx862.amberui.gui.widget.ListViewWidget;
import com.lx862.jcm.mod.registry.Blocks;
import org.mtr.mapping.holder.BlockPos;
import org.mtr.mapping.holder.MutableText;

public class DepartureTimerScreen extends BlockConfigListScreen {
    private final PlatformPicker platformPicker;

    public DepartureTimerScreen(BlockPos blockPos) {
        super(blockPos);
        this.platformPicker = new PlatformPicker(blockPos, this);
    }

    @Override
    public MutableText getScreenTitle() {
        return Blocks.DEPARTURE_TIMER.get().getName();
    }

    @Override
    public void addConfigEntries(ListViewWidget listViewWidget) {
        platformPicker.addTo(listViewWidget, this::addChild);
    }

    @Override
    public void onSave() {
        platformPicker.save();
    }
}
