package com.sam.fafpmcompat.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * EMF CEM parts can bypass First Person Model's vanilla ModelPart hiding.
 * While FPM is rendering the local player in first person, suppress the
 * CEM head and torso layers that otherwise intersect the camera.
 */
@Mixin(targets = "traben.entity_model_features.models.parts.EMFModelPartVanilla", remap = false)
public abstract class EmfPlayerHeadMixin {
    @Shadow(remap = false) @Final String name;

    @Inject(
        method = "method_22699(Lnet/minecraft/class_4587;Lnet/minecraft/class_4588;IIFFFF)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void faFpmCompat$hideCemPartsInFirstPerson(CallbackInfo ci) {
        if (faFpmCompat$isRenderingPlayer() && faFpmCompat$shouldHide(this.name)) {
            ci.cancel();
        }
    }

    private static boolean faFpmCompat$shouldHide(String partName) {
        if (partName == null) return false;
        return switch (partName) {
            case "head", "headwear", "body", "jacket" -> true;
            default -> false;
        };
    }

    private static boolean faFpmCompat$isRenderingPlayer() {
        try {
            Class<?> core = Class.forName("dev.tr7zw.firstperson.FirstPersonModelCore");
            return core.getField("isRenderingPlayer").getBoolean(null);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }
}
