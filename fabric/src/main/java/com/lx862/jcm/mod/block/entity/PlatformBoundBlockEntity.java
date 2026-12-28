package com.lx862.jcm.mod.block.entity;

import org.mtr.mapping.holder.BlockEntityType;
import org.mtr.mapping.holder.BlockPos;
import org.mtr.mapping.holder.BlockState;
import org.mtr.mapping.holder.CompoundTag;

/**
 * A block that shows something about one platform: the one chosen with the brush, or the nearest if none is chosen.
 */
public abstract class PlatformBoundBlockEntity extends JCMBlockEntityBase {
    private long platformId;

    public PlatformBoundBlockEntity(BlockEntityType<?> type, BlockPos blockPos, BlockState blockState) {
        super(type, blockPos, blockState);
    }

    @Override
    public void readCompoundTag(CompoundTag compoundTag) {
        super.readCompoundTag(compoundTag);
        this.platformId = compoundTag.getLong("platform_id");
    }

    @Override
    public void writeCompoundTag(CompoundTag compoundTag) {
        super.writeCompoundTag(compoundTag);
        compoundTag.putLong("platform_id", platformId);
    }

    public void setPlatformId(long platformId) {
        this.platformId = platformId;
        this.markDirty2();
    }

    /**
     * @return 0 if no platform is chosen
     */
    public long getPlatformId() {
        return platformId;
    }
}
