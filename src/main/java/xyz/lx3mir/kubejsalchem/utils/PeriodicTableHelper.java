package xyz.lx3mir.kubejsalchem.utils;

import com.smashingmods.chemlib.common.items.ElementItem;
import com.smashingmods.chemlib.registry.ItemRegistry;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.typings.Param;

import java.util.List;

@SuppressWarnings("unused")
@Info("Utility class for querying global information about chemical elements in the periodic table")
public class PeriodicTableHelper {

    @Info(value = "Returns the element with the given atomic number, or null if it doesn't exist",
            params = {@Param(name = "z", value = "Atomic number of the element")})
    public ElementItem getElementByAtomicNumber(int z) {
        return ItemRegistry.getElementByAtomicNumber(z).orElse(null);
    }

    @Info(value = "Returns the element with the specified abbreviation/symbol (e.g., 'H', 'Fe'), or null if not found",
            params = {@Param(name = "symbol", value = "Abbreviation of the element")})
    public ElementItem getElementByAbbreviation(String symbol) {
        return ItemRegistry.getElements().stream().filter(elementItem -> elementItem.getAbbreviation().equals(symbol)).findFirst().orElse(null);
    }

    @Info(value = "Returns the element by its full name, or null if not found",
            params = {@Param(name = "name", value = "Full name of the element")})
    public ElementItem getElementByName(String name) {
        return ItemRegistry.getElementByName(name).orElse(null);
    }

    @Info("Returns a list of all elements")
    public List<ElementItem> getAllElements() {
        return ItemRegistry.getElements();
    }

    @Info("Returns a list of all naturally occurring elements")
    public List<ElementItem> getNaturalElements() {
        return ItemRegistry.getElements().stream().filter(elementItem -> !elementItem.isArtificial()).toList();
    }

    @Info("Returns a list of all synthetic/artificial elements")
    public List<ElementItem> getArtificialElements() {
        return ItemRegistry.getElements().stream().filter(ElementItem::isArtificial).toList();
    }

    @Info(value = "Returns a list of elements that belong to the specified group (column in the periodic table)",
            params = {@Param(name = "group", value = "Group number")})
    public List<ElementItem> getGroupElements(int group) {
        return ItemRegistry.getElements().stream().filter(elementItem -> elementItem.getGroup() == group).toList();
    }

    @Info(value = "Returns a list of elements that belong to the specified period (row in the periodic table)",
            params = {@Param(name = "period", value = "Period number")})
    public List<ElementItem> getPeriodElements(int period) {
        return ItemRegistry.getElements().stream().filter(elementItem -> elementItem.getPeriod() == period).toList();
    }
}
