package io.github.tsuicam.minecraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.tsuicam.minecraft.client.SelfHider;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * In Visor's third-person pass, hide your own body (skin, armor, cape, ...) but keep
 * the items in your hands, so they line up with the avatar's hands.
 */
@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {

    /** After the vanilla state is filled: mark our own player as invisible for this pass. */
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"), require = 0)
    private void tsuicam$markSelf(LivingEntity entity, LivingEntityRenderState state, float partialTick,
                                        CallbackInfo ci) {
        if (SelfHider.shouldHide(entity)) {
            // isInvisible: the body model is skipped. isInvisibleToPlayer: not even drawn translucent.
            state.isInvisible = true;
            state.isInvisibleToPlayer = true;
            SelfHider.mark(state);
        } else {
            SelfHider.unmark(state);
        }
    }

    /** Layers (armor, cape, head, held items ...): for the marked state keep only held items. */
    @WrapOperation(method = "submit",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/layers/RenderLayer;submit"),
            require = 0)
    private void tsuicam$onlyHeldItems(@SuppressWarnings("rawtypes") RenderLayer layer, PoseStack poseStack,
                                              SubmitNodeCollector collector, int light,
                                              EntityRenderState state, float yRot, float xRot,
                                              @SuppressWarnings("rawtypes") Operation original) {
        if (SelfHider.isMarked(state) && !(layer instanceof ItemInHandLayer)) {
            return;
        }
        original.call(layer, poseStack, collector, light, state, yRot, xRot);
    }
}
