package xyz.lx3mir.kubejsalchem;

import com.smashingmods.chemlib.ChemLib;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.registry.BuilderTypeRegistry;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import xyz.lx3mir.kubejsalchem.custom.ChemicalFluidBuilder;
import xyz.lx3mir.kubejsalchem.custom.CompoundItemBuilder;
import xyz.lx3mir.kubejsalchem.custom.ElementItemBuilder;
import xyz.lx3mir.kubejsalchem.custom.IsotopeItemBuilder;
import xyz.lx3mir.kubejsalchem.recipe.*;
import xyz.lx3mir.kubejsalchem.utils.*;

public class KubeJSAlchemPlugin implements KubeJSPlugin {

    @Override
    public void registerBuilderTypes(BuilderTypeRegistry registry) {
        KubeJSPlugin.super.registerBuilderTypes(registry);
        registry.of(Registries.ITEM, itemCallback -> {
            itemCallback.add(ResourceLocation.fromNamespaceAndPath(ChemLib.MODID, "element"), ElementItemBuilder.class, ElementItemBuilder::new);
            itemCallback.add(ResourceLocation.fromNamespaceAndPath(ChemLib.MODID, "compound"), CompoundItemBuilder.class, CompoundItemBuilder::new);
            itemCallback.add(ResourceLocation.fromNamespaceAndPath(ChemLib.MODID, "isotope"), IsotopeItemBuilder.class, IsotopeItemBuilder::new);
        });

        registry.of(Registries.FLUID, fluidCallback -> fluidCallback.add(ResourceLocation.fromNamespaceAndPath(ChemLib.MODID, "fluid"), ChemicalFluidBuilder.class, ChemicalFluidBuilder::new));
    }

    public void registerBindings(BindingRegistry event) {
        event.add("ElementHelper", new ElementHelper());
        event.add("CompoundHelper", new CompoundHelper());
        event.add("PeriodicTableHelper", new PeriodicTableHelper());
        event.add("ChemicalBlock", new ChemicalBlock());
        event.add("MatterState", new MatterState());
        event.add("MetalType", new MetalType());
    }

    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        AlchemistrySchemas.registerComponents(registry);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        AlchemistrySchemas.registerSchemas(registry);
    }
}
