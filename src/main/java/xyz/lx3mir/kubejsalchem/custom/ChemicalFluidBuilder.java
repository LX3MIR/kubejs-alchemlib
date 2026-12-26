package xyz.lx3mir.kubejsalchem.custom;

import com.google.common.base.Suppliers;
import com.smashingmods.chemlib.common.items.CompoundItem;
import com.smashingmods.chemlib.common.items.ElementItem;
import com.smashingmods.chemlib.registry.ItemRegistry;
import dev.latvian.mods.kubejs.color.KubeColor;
import dev.latvian.mods.kubejs.fluid.FluidBuilder;
import dev.latvian.mods.kubejs.fluid.ThinFluidBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;
import java.util.function.Supplier;

import static xyz.lx3mir.kubejsalchem.KubeJSAlchem.LOGGER;

@SuppressWarnings("unused")
public class ChemicalFluidBuilder extends ThinFluidBuilder {

    @Override
    public FluidBuilder tint(KubeColor c) {
        return super.tint(c);
    }

    public FluidBuilder ofElement(String elementName) {
        return tintLater(elementName, () -> ItemRegistry.getElementByName(elementName).map(ElementItem::getColor));
    }

    public FluidBuilder ofCompound(String compoundName) {
        return tintLater(compoundName, () -> ItemRegistry.getCompoundByName(compoundName).map(CompoundItem::getColor));
    }

    private FluidBuilder tintLater(String name, Supplier<Optional<Integer>> lookup) {
        Supplier<Integer> color = Suppliers.memoize(() -> lookup.get().orElseGet(() -> {
            LOGGER.warn("Unknown chemical '{}' for fluid {}, using white", name, this.id);
            return 0xFFFFFFFF;
        }));
        return this.tint(color::get);
    }

    public ChemicalFluidBuilder(ResourceLocation i) {
        super(i);
    }
}