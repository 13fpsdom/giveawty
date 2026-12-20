/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.multiplayer.PlayerInfo
 *  net.minecraft.world.entity.player.PlayerSkin
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.donutpay.mixin;

import com.donutpay.EhxySkin;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={PlayerInfo.class})
public abstract class PlayerInfoMixin {
    @Inject(method={"getSkin"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void donutpay$ehxy(CallbackInfoReturnable<PlayerSkin> cir) {
        PlayerSkin s = EhxySkin.apply((PlayerSkin)cir.getReturnValue());
        if (s != null) {
            cir.setReturnValue(s);
        }
    }
}

