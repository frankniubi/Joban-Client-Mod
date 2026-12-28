package com.lx862.jcm.mod.network.gui;

import org.mtr.mapping.holder.BlockPos;
import org.mtr.mapping.registry.PacketHandler;
import org.mtr.mapping.tool.PacketBufferReceiver;
import org.mtr.mapping.tool.PacketBufferSender;

public class DepartureTimerGUIPacket extends PacketHandler {
    private final BlockPos blockPos;

    public DepartureTimerGUIPacket(PacketBufferReceiver packetBufferReceiver) {
        this.blockPos = BlockPos.fromLong(packetBufferReceiver.readLong());
    }

    public DepartureTimerGUIPacket(BlockPos blockPos) {
        this.blockPos = blockPos;
    }

    @Override
    public void write(PacketBufferSender packetBufferSender) {
        packetBufferSender.writeLong(blockPos.asLong());
    }

    @Override
    public void runClient() {
        ClientHelper.openDepartureTimerScreen(blockPos);
    }
}
