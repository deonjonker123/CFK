package com.misterd.fieldkit.mixin;

import com.misterd.fieldkit.client.BerryCompassHud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {

    @Inject(method = "renderItemHotbar", at = @At("TAIL"))
    private void fieldkit$drawBerryCompass(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        BerryCompassHud.draw(graphics);
    }
}