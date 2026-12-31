package dev.ftb.packcompanion.mixin.features.stitcher;

import java.util.List;
import net.minecraft.client.renderer.texture.Stitcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Stitcher.Region.class)
public abstract class StitcherRegionMixin {
    @Shadow @Final private int width;
    @Shadow @Final private int height;
    @Shadow private List<Object> subSlots;
    @Shadow private Stitcher.Holder<?> holder;

    @Unique private int ftbpc$freeWidth = Integer.MAX_VALUE;
    @Unique private int ftbpc$freeHeight = Integer.MAX_VALUE;

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void ftbpc$skipFull(Stitcher.Holder<?> texture, CallbackInfoReturnable<Boolean> cir) {
        if (texture.width() > this.ftbpc$freeWidth || texture.height() > this.ftbpc$freeHeight) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "add", at = @At("RETURN"))
    private void ftbpc$remember(Stitcher.Holder<?> texture, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()) {
            return;
        }
        int freeWidth = 0;
        int freeHeight = 0;
        if (this.holder == null && this.subSlots != null) {
            for (Object slot : this.subSlots) {
                StitcherRegionMixin child = (StitcherRegionMixin) slot;
                freeWidth = Math.max(freeWidth, Math.min(child.width, child.ftbpc$freeWidth));
                freeHeight = Math.max(freeHeight, Math.min(child.height, child.ftbpc$freeHeight));
            }
        }
        this.ftbpc$freeWidth = freeWidth;
        this.ftbpc$freeHeight = freeHeight;
    }
}
