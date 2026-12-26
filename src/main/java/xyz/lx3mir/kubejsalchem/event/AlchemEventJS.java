package xyz.lx3mir.kubejsalchem.event;

import com.smashingmods.chemlib.ChemLib;
import com.smashingmods.chemlib.api.ChemicalItemType;
import com.smashingmods.chemlib.registry.TabsRegistry;
import dev.latvian.mods.kubejs.fluid.FluidBucketItemBuilder;
import dev.latvian.mods.kubejs.registry.RegistryObjectStorage;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import java.util.ArrayList;
import java.util.List;

import static xyz.lx3mir.kubejsalchem.KubeJSAlchem.*;

@EventBusSubscriber(modid = MODID)
public class AlchemEventJS {

    @SubscribeEvent
    public static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == TabsRegistry.ELEMENT_TAB.getKey()) {
            ELEMENTS.keySet().forEach(item -> addIfMissing(event, item));
        }

        if (event.getTabKey() == TabsRegistry.COMPOUND_TAB.getKey()) {
            COMPOUNDS.forEach(item -> addIfMissing(event, item));
            CHEMICAL_ITEMS.keySet().stream()
                    .filter(item -> item.getItemType() == ChemicalItemType.COMPOUND)
                    .forEach(item -> addIfMissing(event, item));
        }

        if (event.getTabKey() == TabsRegistry.METALS_TAB.getKey()) {
            CHEMICAL_ITEMS.keySet().stream()
                    .filter(item -> item.getItemType() != ChemicalItemType.COMPOUND)
                    .forEach(item -> addIfMissing(event, item));
        }

        if (event.getTabKey() == TabsRegistry.MISC_TAB.getKey()) {
            chemicalBuckets().forEach(item -> addIfMissing(event, item));
        }

        if (event.getTabKey().location().equals(ResourceLocation.fromNamespaceAndPath("kubejs", "tab"))) {
            ELEMENTS.keySet().forEach(item -> hide(event, item));
            COMPOUNDS.forEach(item -> hide(event, item));
            CHEMICAL_ITEMS.keySet().forEach(item -> hide(event, item));
            chemicalBuckets().forEach(item -> hide(event, item));
        }
    }

    private static List<Item> chemicalBuckets() {
        List<Item> buckets = new ArrayList<>();
        for (var builder : RegistryObjectStorage.ITEM) {
            if (builder instanceof FluidBucketItemBuilder && builder.id.getNamespace().equals(ChemLib.MODID)) {
                buckets.add(builder.get());
            }
        }
        return buckets;
    }

    private static void addIfMissing(BuildCreativeModeTabContentsEvent event, ItemLike item) {
        ItemStack stack = new ItemStack(item);
        if (!event.getParentEntries().contains(stack) && !event.getSearchEntries().contains(stack)) {
            event.accept(stack);
        }
    }

    private static void hide(BuildCreativeModeTabContentsEvent event, ItemLike item) {
        event.remove(new ItemStack(item), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
    }
}