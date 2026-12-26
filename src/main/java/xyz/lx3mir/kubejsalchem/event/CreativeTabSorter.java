package xyz.lx3mir.kubejsalchem.event;

import com.smashingmods.chemlib.common.items.ChemicalBlockItem;
import com.smashingmods.chemlib.common.items.ChemicalItem;
import com.smashingmods.chemlib.common.items.ElementItem;
import com.smashingmods.chemlib.registry.TabsRegistry;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static xyz.lx3mir.kubejsalchem.KubeJSAlchem.ELEMENTS;
import static xyz.lx3mir.kubejsalchem.KubeJSAlchem.MODID;

@EventBusSubscriber(modid = MODID)
public class CreativeTabSorter {

    private static final Comparator<ItemStack> BY_NAME = Comparator.comparing(stack -> stack.getHoverName().getString(), String.CASE_INSENSITIVE_ORDER);

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void sortTab(BuildCreativeModeTabContentsEvent event) {
        Comparator<ItemStack> order;

        if (event.getTabKey() == TabsRegistry.ELEMENT_TAB.getKey()) {
            // Atomic number, with each element ahead of its isotopes
            order = Comparator.comparingInt(CreativeTabSorter::atomicNumber)
                    .thenComparing(stack -> stack.getItem() instanceof ElementItem element && "Isotopes".equals(ELEMENTS.get(element)))
                    .thenComparing(BY_NAME);
        } else if (event.getTabKey() == TabsRegistry.COMPOUND_TAB.getKey()) {
            order = Comparator.<ItemStack, Boolean>comparing(stack -> stack.getItem() instanceof ChemicalItem)
                    .thenComparing(BY_NAME);
        } else if (event.getTabKey() == TabsRegistry.METALS_TAB.getKey()) {
            order = Comparator.comparingInt(CreativeTabSorter::metalGroup).thenComparing(BY_NAME);
        } else if (event.getTabKey() == TabsRegistry.MISC_TAB.getKey()) {
            order = (a, b) -> {
                boolean bucketA = a.getItem() instanceof BucketItem;
                boolean bucketB = b.getItem() instanceof BucketItem;
                return bucketA && bucketB ? BY_NAME.compare(a, b) : Boolean.compare(bucketA, bucketB);
            };
        } else {
            return;
        }

        List<ItemStack> sorted = new ArrayList<>(event.getParentEntries());
        sorted.sort(order);
        sorted.forEach(stack -> event.remove(stack, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY));
        sorted.forEach(stack -> event.accept(stack, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY));
    }

    private static int atomicNumber(ItemStack stack) {
        return stack.getItem() instanceof ElementItem element ? element.getAtomicNumber() : Integer.MAX_VALUE;
    }

    private static int metalGroup(ItemStack stack) {
        if (stack.getItem() instanceof ChemicalBlockItem) return 1;
        if (!(stack.getItem() instanceof ChemicalItem item)) return 5;
        return switch (item.getItemType()) {
            case INGOT -> 0;
            case NUGGET -> 2;
            case DUST -> 3;
            case PLATE -> 4;
            default -> 5;
        };
    }
}