package xyz.lx3mir.kubejsalchem.mixin;

import com.smashingmods.chemlib.api.ChemicalItemType;
import com.smashingmods.chemlib.common.items.ChemicalItem;
import com.smashingmods.chemlib.common.items.CompoundItem;
import com.smashingmods.chemlib.common.items.ElementItem;
import com.smashingmods.chemlib.registry.ItemRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.Stream;

import static xyz.lx3mir.kubejsalchem.KubeJSAlchem.*;

@Mixin(value = ItemRegistry.class, remap = false)
public class ItemRegistryMixin {
    @Inject(method = "getElements", at = @At("RETURN"), cancellable = true)
    private static void kjsalchem$getElements(CallbackInfoReturnable<List<ElementItem>> cir) {
        List<ElementItem> original = cir.getReturnValue();
        original.addAll(ELEMENTS.keySet());
        cir.setReturnValue(original);
    }

    @Inject(method = "getAllCompounds", at = @At("RETURN"), cancellable = true)
    private static void kjsalchem$getAllCompounds(CallbackInfoReturnable<List<CompoundItem>> cir) {
        List<CompoundItem> original = cir.getReturnValue();
        original.addAll(COMPOUNDS);
        cir.setReturnValue(original);
    }

    @Inject(method = "getCompounds", at = @At("RETURN"), cancellable = true)
    private static void kjsalchem$getCompounds(CallbackInfoReturnable<List<CompoundItem>> cir) {
        List<CompoundItem> original = cir.getReturnValue();
        original.addAll(COMPOUNDS);
        cir.setReturnValue(original);
    }

    @Inject(method = "getChemicalItems", at = @At("RETURN"), cancellable = true)
    private static void kjsalchem$getChemicalItems(CallbackInfoReturnable<Stream<ChemicalItem>> cir) {
        Stream<ChemicalItem> combined = Stream.concat(cir.getReturnValue(), CHEMICAL_ITEMS.keySet().stream());
        cir.setReturnValue(combined);
    }

    @Inject(method = "getChemicalItemsByType", at = @At("RETURN"), cancellable = true)
    private static void kjsalchem$getChemicalItemsByType(ChemicalItemType pChemicalItemType, CallbackInfoReturnable<List<ChemicalItem>> cir) {
        List<ChemicalItem> original = cir.getReturnValue();
        original.addAll(CHEMICAL_ITEMS.keySet());
        cir.setReturnValue(original);
    }
}
