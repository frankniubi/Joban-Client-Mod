package com.lx862.jcm.mod.gui.screen;

import com.lx862.amberui.gui.widget.ListViewWidget;
import com.lx862.amberui.gui.widget.MappedWidget;
import com.lx862.jcm.mod.block.entity.PlatformBoundBlockEntity;
import com.lx862.jcm.mod.network.block.PlatformBoundUpdatePacket;
import com.lx862.jcm.mod.registry.Networking;
import com.lx862.jcm.mod.util.TextCategory;
import com.lx862.jcm.mod.util.TextUtil;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Position;
import org.mtr.core.data.Station;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.ButtonWidgetExtension;
import org.mtr.mapping.mapper.ScreenExtension;
import org.mtr.mod.Init;
import org.mtr.mod.InitClient;
import org.mtr.mod.client.MinecraftClientData;
import org.mtr.mod.screen.DashboardListSelectorScreen;
import org.mtr.mod.screen.PIDSConfigScreen;

import java.util.function.Consumer;

/**
 * The entry to choose the platform of a {@link PlatformBoundBlockEntity}.
 */
public class PlatformPicker {
    /* Platforms of other stations can be on the other side of a wall */
    private static final int NEARBY_RADIUS = 32;

    private final BlockPos blockPos;
    private final LongAVLTreeSet platformIds = new LongAVLTreeSet();
    private final ButtonWidgetExtension changeButton;

    public PlatformPicker(BlockPos blockPos, ScreenExtension screen) {
        this.blockPos = blockPos;
        ClientWorld world = MinecraftClient.getInstance().getWorldMapped();
        BlockEntity be = world == null ? null : world.getBlockEntity(blockPos);
        if(be != null && be.data instanceof PlatformBoundBlockEntity && ((PlatformBoundBlockEntity)be.data).getPlatformId() != 0) {
            platformIds.add(((PlatformBoundBlockEntity)be.data).getPlatformId());
        }
        changeButton = new ButtonWidgetExtension(0, 0, 100, 20, getText(), btn -> MinecraftClient.getInstance().openScreen(new Screen(new DashboardListSelectorScreen(this::updateText, PIDSConfigScreen.getPlatformsForList(getPlatforms()), platformIds, true, false, screen))));
    }

    public void addTo(ListViewWidget listViewWidget, Consumer<ClickableWidget> addChild) {
        updateText();
        addChild.accept(new ClickableWidget(changeButton));
        listViewWidget.add(TextUtil.translatable(TextCategory.GUI, "platform_bound.platform"), new MappedWidget(changeButton));
    }

    public void save() {
        Networking.sendPacketToServer(new PlatformBoundUpdatePacket(blockPos, platformIds.isEmpty() ? 0 : platformIds.firstLong()));
    }

    private void updateText() {
        changeButton.setMessage2(Text.cast(getText()));
    }

    private MutableText getText() {
        if(platformIds.isEmpty()) return TextUtil.translatable(TextCategory.GUI, "platform_bound.nearest");
        Platform platform = MinecraftClientData.getInstance().platformIdMap.get(platformIds.firstLong());
        return TextUtil.translatable(TextCategory.GUI, "platform_bound.chosen", platform == null ? "?" : platform.getName());
    }

    private ObjectArrayList<Platform> getPlatforms() {
        Station station = InitClient.findStation(blockPos);
        ObjectArrayList<Platform> platforms = station == null ? new ObjectArrayList<>() : new ObjectArrayList<>(station.savedRails);
        Position position = Init.blockPosToPosition(blockPos);
        for(Platform platform : MinecraftClientData.getInstance().platforms) {
            if(!platforms.contains(platform) && platform.closeTo(position, NEARBY_RADIUS)) platforms.add(platform);
        }
        return platforms;
    }
}
