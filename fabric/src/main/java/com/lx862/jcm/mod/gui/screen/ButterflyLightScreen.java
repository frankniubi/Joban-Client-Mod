package com.lx862.jcm.mod.gui.screen;

import com.lx862.jcm.mod.network.block.ButterflyLightUpdatePacket;
import com.lx862.jcm.mod.registry.Blocks;
import com.lx862.jcm.mod.registry.Networking;
import com.lx862.amberui.gui.screen.BlockConfigListScreen;
import com.lx862.amberui.gui.widget.IntegerTextField;
import com.lx862.amberui.gui.widget.ListViewWidget;
import com.lx862.amberui.gui.widget.MappedWidget;
import com.lx862.jcm.mod.util.TextCategory;
import com.lx862.jcm.mod.util.TextUtil;
import org.mtr.mapping.holder.BlockPos;
import org.mtr.mapping.holder.ClickableWidget;
import org.mtr.mapping.holder.MutableText;

public class ButterflyLightScreen extends BlockConfigListScreen {
    private final PlatformPicker platformPicker;
    private long value;

    public ButterflyLightScreen(BlockPos blockPos, int startBlinkingSeconds) {
        super(blockPos);
        this.value = startBlinkingSeconds;
        this.platformPicker = new PlatformPicker(blockPos, this);
    }

    @Override
    public MutableText getScreenTitle() {
        return Blocks.BUTTERFLY_LIGHT.get().getName();
    }

    @Override
    public void addConfigEntries(ListViewWidget listViewWidget) {
        IntegerTextField startBlinkingSecTextField = new IntegerTextField(0, 0, 60, 20, 0, 100000, 10);
        startBlinkingSecTextField.onChange(newValue -> this.value = newValue);
        startBlinkingSecTextField.setValue(value);

        addChild(new ClickableWidget(startBlinkingSecTextField));
        listViewWidget.add(TextUtil.translatable(TextCategory.GUI, "butterfly_light.countdown"), new MappedWidget(startBlinkingSecTextField));
        platformPicker.addTo(listViewWidget, this::addChild);
    }

    @Override
    public void onSave() {
        Networking.sendPacketToServer(new ButterflyLightUpdatePacket(blockPos, (int) this.value));
        platformPicker.save();
    }
}
