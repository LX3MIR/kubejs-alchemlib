package xyz.lx3mir.kubejsalchem.mixin;

import com.smashingmods.chemlib.common.items.ElementItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static xyz.lx3mir.kubejsalchem.KubeJSAlchem.ELEMENTS;

@Mixin(value = ElementItem.class, remap = false)
public abstract class ElementItemMixin {

    @Inject(method = "getGroupName", at = @At("HEAD"), cancellable = true)
    private void kubejs$customGroupName(CallbackInfoReturnable<String> cir) {
        ElementItem self = (ElementItem)(Object)this;

        // check if this element has a custom group in the map
        if (ELEMENTS.containsKey(self)) {
            String customGroup = ELEMENTS.get(self);
            if (customGroup != null && !customGroup.isEmpty()) {
                cir.setReturnValue(customGroup);
                return;
            }
        }

        // fallback: vanilla ChemLib logic
        int atomic = self.getAtomicNumber();
        String groupName = switch (atomic) {
            case 1, 6, 7, 8, 15, 16, 34 -> "Reactive Non-Metals";
            case 2, 10, 18, 36, 54, 86 -> "Noble Gasses";
            case 3, 11, 19, 37, 55, 87 -> "Alkali Metals";
            case 4, 12, 20, 38, 56, 88 -> "Alkaline Earth Metals";
            case 5, 14, 32, 33, 51, 52 -> "Metalloids";
            case 9, 17, 35, 53, 85 -> "Halogens";
            case 13, 31, 49, 50, 81, 82, 83, 84 -> "Post-Transition Metals";
            case 21, 22, 23, 24, 25, 26, 27, 28, 29, 30,
                 39, 40, 41, 42, 43, 44, 45, 46, 47, 48,
                 72, 73, 74, 75, 76, 77, 78, 79, 80,
                 104, 105, 106, 107, 108 -> "Transition Metals";
            case 57, 58, 59, 60, 61, 62, 63, 64, 65, 66,
                 67, 68, 69, 70, 71 -> "Lanthanides";
            case 89, 90, 91, 92, 93, 94, 95, 96, 97, 98,
                 99, 100, 101, 102, 103 -> "Actinides";
            case 109, 110, 111, 112, 113, 114, 115, 116, 117, 118 -> "Unknown Properties";
            default -> "";
        };

        cir.setReturnValue(groupName);
    }
}
