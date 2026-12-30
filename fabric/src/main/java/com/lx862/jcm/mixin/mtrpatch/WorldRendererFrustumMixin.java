package com.lx862.jcm.mixin.mtrpatch;

import com.lx862.jcm.mapping.LoaderImplClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Publishes {@link WorldRenderer}'s {@link Frustum} via a volatile snapshot strictly AFTER
 * {@code setupFrustum} calls {@code frustum.setPosition(x, y, z)}, preventing MTR's background
 * {@code WorkerThread} from reading an unpositioned {@code (0, 0, 0)} frustum or throwing NPE
 * during vehicle/lift frustum culling.
 */
@Mixin(WorldRenderer.class)
public abstract class WorldRendererFrustumMixin {

    @Shadow
    private Frustum frustum;

    @Shadow
    @Nullable
    private Frustum capturedFrustum;

    @Inject(method = "setupFrustum", at = @At("TAIL"))
    private void jsblock$publishPositionedFrustum(MatrixStack matrices, Vec3d pos, Matrix4f projectionMatrix, CallbackInfo ci) {
        LoaderImplClient.updatePublishedFrustum(capturedFrustum != null ? capturedFrustum : frustum);
    }

    @Inject(method = "setWorld", at = @At("HEAD"))
    private void jsblock$clearPublishedFrustum(@Nullable ClientWorld world, CallbackInfo ci) {
        LoaderImplClient.updatePublishedFrustum(null);
    }
}
