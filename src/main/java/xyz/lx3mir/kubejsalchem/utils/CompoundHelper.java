package xyz.lx3mir.kubejsalchem.utils;

import com.smashingmods.chemlib.common.items.CompoundItem;
import com.smashingmods.chemlib.registry.ItemRegistry;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.typings.Param;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Map;

@SuppressWarnings("unused")
@Info(value = "Utility class for querying properties of chemical compounds from ItemStacks.")
public class CompoundHelper {

    @Info(value = "Checks if the given ItemStack is a CompoundItem.",
            params = {@Param(name = "itemStack", value = "ItemStack to check")})
    public boolean isCompound(ItemStack itemStack) {
        return itemStack != null && itemStack.getItem() instanceof CompoundItem;
    }

    @Info(value = "Returns the description of the compound.",
            params = {@Param(name = "itemStack", value = "ItemStack containing a CompoundItem")})
    public String getDescription(ItemStack itemStack) {
        if (itemStack == null) return null;
        if (itemStack.getItem() instanceof CompoundItem) {
            return ((CompoundItem) itemStack.getItem()).getChemicalDescription();
        }
        return null;
    }

    @Info(value = "Returns the matter state of the compound.",
            params = {@Param(name = "itemStack", value = "ItemStack containing a CompoundItem")})
    public com.smashingmods.chemlib.api.MatterState getMatterState(ItemStack itemStack) {
        if (itemStack == null) return null;
        if (itemStack.getItem() instanceof CompoundItem) {
            return ((CompoundItem) itemStack.getItem()).getMatterState();
        }
        return null;
    }

    @Info(value = "Returns the color of the compound.",
            params = {@Param(name = "itemStack", value = "ItemStack containing a CompoundItem")})
    public int getColor(ItemStack itemStack) {
        if (itemStack == null) return 0;
        if (itemStack.getItem() instanceof CompoundItem) {
            return ((CompoundItem) itemStack.getItem()).getColor();
        }
        return 0;
    }

    @Info(value = "Returns a map of components and their counts in the compound.",
            params = {@Param(name = "itemStack", value = "ItemStack containing a CompoundItem")})
    public Map<String, Integer> getComponents(ItemStack itemStack) {
        if (itemStack == null) return null;
        if (itemStack.getItem() instanceof CompoundItem) {
            return ((CompoundItem) itemStack.getItem()).getComponents();
        }
        return null;
    }

    @Info(value = "Returns a list of MobEffectInstances applied to the compound.",
            params = {@Param(name = "itemStack", value = "ItemStack containing a CompoundItem")})
    public List<MobEffectInstance> getEffects(ItemStack itemStack) {
        if (itemStack == null) return null;
        if (itemStack.getItem() instanceof CompoundItem) {
            return ((CompoundItem) itemStack.getItem()).getEffects();
        }
        return null;
    }

    @Info(value = "Returns a list of all registered compounds (including custom ones).")
    public List<CompoundItem> getAllCompounds() {
        return ItemRegistry.getAllCompounds();
    }

    @Info(value = "Returns the compound by its name, or null if not found.",
            params = {@Param(name = "name", value = "Name of the compound")})
    public CompoundItem getCompoundByName(String name) {
        for (CompoundItem compound : ItemRegistry.getAllCompounds()) {
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(compound);
            if (key.getPath().equals(name)) {
                return compound;
            }
        }
        return null;
    }
}
