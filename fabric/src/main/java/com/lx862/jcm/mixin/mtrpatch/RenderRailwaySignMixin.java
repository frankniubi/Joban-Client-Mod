package com.lx862.jcm.mixin.mtrpatch;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.lx862.jcm.mod.extra.SignExtraAccessor;
import org.mtr.mod.render.RenderRailwaySign;
import org.mtr.mod.resource.SignResource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/* On priority: Tianjin Metro addon overwrites the entire drawSign method, we'll let it go first... */
@Mixin(value = RenderRailwaySign.class, remap = false, priority = 1100)
public class RenderRailwaySignMixin {
    @Unique private static int jsblock$curSignTextColor = -1;

    @ModifyExpressionValue(method = "drawSign", at = @At(value = "INVOKE", target = "Lorg/mtr/mod/render/RenderRailwaySign;getSign(Ljava/lang/String;)Lorg/mtr/mod/resource/SignResource;"))
    private static SignResource jsblock$captureTextColor(SignResource sign) {
        jsblock$curSignTextColor = sign == null ? -1 : ((SignExtraAccessor)(Object)sign).jsblock$getSignTextColor();
        return sign;
    }

    @ModifyArg(method = "renderCustomText", at = @At(value = "INVOKE", target = "Lorg/mtr/mod/client/DynamicTextureCache;getSignText(Ljava/lang/String;Lorg/mtr/mod/data/IGui$HorizontalAlignment;FII)Lorg/mtr/mod/client/DynamicTextureCache$DynamicResource;"), index = 4)
    private static int jsblock$transformTextColor(int backgroundColor) {
        return jsblock$curSignTextColor;
    }

}
