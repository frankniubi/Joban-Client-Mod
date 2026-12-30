package com.lx862.jcm.mapping;

import com.lx862.jcm.mixin.mtrpatch.WorldRendererAccessor;
import com.lx862.jcm.mixin.mtrscripting.NativeImageAccessor;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.WorldRenderer;
import org.mtr.mapping.holder.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Fabric implementation via Yarn mapping
 */
public class LoaderImplClient {
    private static volatile Frustum publishedFrustum;

    public static void updatePublishedFrustum(Frustum frustum) {
        publishedFrustum = frustum;
    }

    public static List<PlayerEntity> getWorldPlayers(ClientWorld world) {
        List<PlayerEntity> players = new ArrayList<>();
        for(AbstractClientPlayerEntity entity : world.data.getPlayers()) {
            players.add(new PlayerEntity(entity));
        }
        return players;
    }

    public static Vector3d getEntityVelocity(Entity entity) {
        return new Vector3d(entity.data.getVelocity());
    }

    public static long getNativeImagePointer(NativeImage nativeImage) {
        return ((NativeImageAccessor)(Object)nativeImage.data).getPointer();
    }

    public static void addPackOverride(Identifier id, String modid) {
        ResourceManagerHelper.registerBuiltinResourcePack(id.data, FabricLoader.getInstance().getModContainer(modid).orElseThrow(), ResourcePackActivationType.ALWAYS_ENABLED);
    }

    public static int getCameraMode() {
        Perspective perspective = MinecraftClient.getInstance().getOptionsMapped().data.getPerspective();
        return perspective == Perspective.FIRST_PERSON ? 1 : perspective == Perspective.THIRD_PERSON_BACK ? 2 : 3;
    }

    public static boolean isFrustumVisible(Box box) {
        Frustum frustum = publishedFrustum;
        if (frustum == null) {
            final MinecraftClient client = MinecraftClient.getInstance();
            final org.mtr.mapping.holder.WorldRenderer mapped = client == null ? null : client.getWorldRendererMapped();
            final WorldRenderer raw = mapped == null ? null : mapped.data;
            if (raw != null) {
                frustum = ((WorldRendererAccessor) raw).jsblock$getFrustum();
            }
        }
        // Fail open when frustum is not yet initialized so worker-thread culling never NPEs
        // or hides visible train carriages/lifts.
        return frustum == null || frustum.isVisible(box.data);
    }
}
