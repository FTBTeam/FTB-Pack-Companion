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

/*
 * Vanilla tries every texture against every region, even full ones.
 * With lots of textures that gets really slow, so skip regions that can't fit it.
 */
@Mixin(Stitcher.Region.class)
public abstract class StitcherRegionMixin {
    @Shadow @Final private int width;
    @Shadow @Final private int height;
    @Shadow private List<Stitcher.Region<?>> subSlots;
    @Shadow private Stitcher.Holder<?> holder;

    // Biggest space left, starts at max so nothing is skipped early
    @Unique private int freeWidth = Integer.MAX_VALUE;
    @Unique private int freeHeight = Integer.MAX_VALUE;

    // Too big to fit, so don't bother searching
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void skipFull(Stitcher.Holder<?> texture, CallbackInfoReturnable<Boolean> cir) {
        if (texture.width() > this.freeWidth || texture.height() > this.freeHeight) {
            cir.setReturnValue(false);
        }
    }

    // Texture went in, work out what room is left
    @Inject(method = "add", at = @At("RETURN"))
    private void remember(Stitcher.Holder<?> texture, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()) {
            return;
        }
        int freeWidth = 0;
        int freeHeight = 0;
        // Used up = no room. Split into smaller regions = use the biggest free one
        if (this.holder == null && this.subSlots != null) {
            for (Stitcher.Region<?> slot : this.subSlots) {
                StitcherRegionMixin child = (StitcherRegionMixin) (Object) slot;
                freeWidth = Math.max(freeWidth, Math.min(child.width, child.freeWidth));
                freeHeight = Math.max(freeHeight, Math.min(child.height, child.freeHeight));
            }
        }
        this.freeWidth = freeWidth;
        this.freeHeight = freeHeight;
    }
}
