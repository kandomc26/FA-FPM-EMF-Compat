package com.sam.fafpmcompat.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents EMF's replacement player-head part from bypassing
 * First Person Model's first-person head hiding.
 *
 * The target and render descriptor were checked against EMF 3.3.12
 * for Minecraft 1.20.1. This is a narrow compatibility patch:
 * third-person rendering and all non-head parts remain untouched.
 */
@Mixin(targets = "traben.entity_model_features.models.parts.EMFModelPartVanilla", remap = false)
public abstract class EmfPlayerHeadMixin {
    @Shadow(remap = false)
    @Final
    String name;

    @Inject(
        method = "method_22699(Lnet/minecraft/class_4587;Lnet/minecraft/class_4588;IIFFFF)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void faFpmCompat$hideCemHeadInFirstPerson(CallbackInfo ci) {
        if ("head".equals(this.name) && faFpmCompat$isRenderingPlayer()) {
            ci.cancel();
        }
    }

    private static boolean faFpmCompat$isRenderingPlayer() {
        try {
            Class<?> coreClass = Class.forName("dev.tr7zw.firstperson.FirstPersonModelCore");
            Object core = coreClass.getField("instance").get(null);
            if (core == null) {
                return false;
            }
            return Boolean.TRUE.equals(coreClass.getMethod("isRenderingPlayer").invoke(core));
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }
}
