package xyz.lx3mir.kubejsalchem.custom;

import com.smashingmods.chemlib.ChemLib;
import com.smashingmods.chemlib.api.ChemicalItemType;
import com.smashingmods.chemlib.api.MatterState;
import com.smashingmods.chemlib.api.MetalType;
import com.smashingmods.chemlib.common.items.ChemicalItem;
import com.smashingmods.chemlib.common.items.ElementItem;
import dev.latvian.mods.kubejs.color.KubeColor;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import dev.latvian.mods.kubejs.registry.AdditionalObjectRegistry;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.typings.Param;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;

import static xyz.lx3mir.kubejsalchem.KubeJSAlchem.*;

@SuppressWarnings("unused")
@Info(value = "Builder class for creating custom chemical elements in KubeJSAlchem. Allows setting atomic number, abbreviation, group, period, matter state, metal type, artificial flag, color, and effects.")
public class ElementItemBuilder extends ItemBuilder {

    protected int atomicNumber;
    protected String abbreviation;
    protected int group;
    protected String groupName;
    protected int period;
    protected MatterState matter_state;
    protected MetalType metal_type;
    protected boolean artificial;
    protected String color;
    protected final List<MobEffectInstance> effects = new ArrayList<>();
    protected boolean hasPlate;
    protected boolean hasDust;
    protected boolean hasIngot;

    public ElementItemBuilder(ResourceLocation i) {
        super(i);
    }

    @Info(value = "Sets the atomic number of the element.", params = {
            @Param(name = "atomicNumber", value = "Integer value of the element's atomic number")})
    public ElementItemBuilder atomicNumber(int atomicNumber) {
        this.atomicNumber = atomicNumber;
        return this;
    }

    @Info(value = "Sets the abbreviation (symbol) of the element.", params = {
            @Param(name = "symbol", value = "Element symbol: H, He...")})
    public ElementItemBuilder abbreviation(String symbol) {
        this.abbreviation = symbol;
        return this;
    }

    @Info(value = "Sets the chemical group of the element.", params = {
            @Param(name = "group", value = "Integer group number")})
    public ElementItemBuilder chemicalGroup(int group) {
        this.group = group;
        return this;
    }

    @Info(value = "Sets the name of the group the element belongs to.", params = {
            @Param(name = "groupName", value = "String group name")})
    public ElementItemBuilder groupName(String groupName) {
        this.groupName = groupName;
        return this;
    }

    @Info(value = "Sets the period of the element in the periodic table.", params = {
            @Param(name = "period", value = "Integer period number")})
    public ElementItemBuilder period(int period) {
        this.period = period;
        return this;
    }

    @Info(value = "Sets the matter state of the element (SOLID, LIQUID, GAS). Uses MatterState wrapper from xyz.cryptix.kubejsalchem.utils.", params = {
            @Param(name = "matter_state", value = "MatterState enum (SOLID, LIQUID, GAS)")})
    public ElementItemBuilder matterState(MatterState matter_state) {
        this.matter_state = matter_state;
        return this;
    }

    @Info(value = "Sets the metal type of the element (METAL, METALLOID, NONMETAL). Uses MetalType wrapper from xyz.cryptix.kubejsalchem.utils.", params = {
            @Param(name = "metal_type", value = "MetalType enum")})
    public ElementItemBuilder metalType(MetalType metal_type) {
        this.metal_type = metal_type;
        return this;
    }

    @Info(value = "Sets whether the element is artificial.", params = {
            @Param(name = "artificial", value = "Boolean flag")})
    public ElementItemBuilder artificial(boolean artificial) {
        this.artificial = artificial;
        return this;
    }

    @Info(value = "Marks the element as artificial (shorthand method).")
    public ElementItemBuilder artificial() {
        return artificial(true);
    }

    @Info(value = "Sets whether the element has a Plate item", params = {
            @Param(name = "hasPlate", value = "Boolean flag")})
    public ElementItemBuilder hasPlate(boolean hasPlate) {
        this.hasPlate = hasPlate;
        return this;
    }

    @Info(value = "Marks whether the element has a Plate item (shorthand method).")
    public ElementItemBuilder hasPlate() {
        return hasPlate(true);
    }

    @Info(value = "Sets whether the element has a Dust item", params = {
            @Param(name = "hasDust", value = "Boolean flag")})
    public ElementItemBuilder hasDust(boolean hasDust) {
        this.hasDust = hasDust;
        return this;
    }

    @Info(value = "Marks whether the element has a Dust item (shorthand method).")
    public ElementItemBuilder hasDust() {
        return hasDust(true);
    }

    @Info(value = "Sets whether the element has an Ingot item", params = {
            @Param(name = "hasIngot", value = "Boolean flag")})
    public ElementItemBuilder hasIngot(boolean hasIngot) {
        this.hasIngot = hasIngot;
        return this;
    }

    @Info(value = "Marks whether the element has an Ingot item (shorthand method).")
    public ElementItemBuilder hasIngot() {
        return hasIngot(true);
    }

    @Info(value = "Sets whether the element has all the Chemical items e.g plate, dust, etc...", params = {
            @Param(name = "hasItems", value = "Boolean flag")})
    public ElementItemBuilder hasItems(boolean hasItems) {
        return hasItems ? this.hasIngot(true).hasDust(true).hasPlate(true) : this;
    }

    @Info(value = "Marks whether the element has all Chemical items (shorthand method).")
    public ElementItemBuilder hasItems() {
        return hasItems(true);
    }

    @Info(value = "Sets the display color of the element")
    public ElementItemBuilder elementColor(KubeColor color) {
        this.color = color.kjs$toHexString().replace("#", "");
        return this;
    }

    @Info(value = "Adds a MobEffectInstance to the element.", params = {
            @Param(name = "effect", value = "Minecraft effect ID"),
            @Param(name = "duration", value = "Duration in ticks"),
            @Param(name = "amplifier", value = "Effect strength")
    })
    public ElementItemBuilder withEffect(String effect, int duration, int amplifier) {
        this.effects.add(new MobEffectInstance(
                BuiltInRegistries.MOB_EFFECT.getHolderOrThrow(ResourceKey.create(Registries.MOB_EFFECT, ResourceLocation.parse(effect))),
                duration,
                amplifier)
        );
        return this;
    }

    @Override
    public void generateAssets(KubeAssetGenerator generator) {
        generateItemModels(generator);
    }

    @Override
    protected void generateItemModels(KubeAssetGenerator generator) {
        ResourceLocation parent = ResourceLocation.fromNamespaceAndPath(ChemLib.MODID, "item/builtin_entity");
        generator.itemModel(this.id, m -> m.parent(parent));
    }

    // KubeJS calls this after the startup script has run, before anything is registered
    @Override
    public void createAdditionalObjects(AdditionalObjectRegistry registry) {
        super.createAdditionalObjects(registry);
        if (matter_state != MatterState.SOLID) return; // TODO: fluids for LIQUID and GAS

        if (hasPlate) addChemicalItem(registry, ChemicalItemType.PLATE);
        if (hasDust) addChemicalItem(registry, ChemicalItemType.DUST);
        if (hasIngot) {
            addChemicalItem(registry, ChemicalItemType.INGOT);
            addChemicalItem(registry, ChemicalItemType.NUGGET);
        }
    }

    private void addChemicalItem(AdditionalObjectRegistry registry, ChemicalItemType type) {
        ResourceLocation itemId = ResourceLocation.fromNamespaceAndPath(
                ChemLib.MODID, this.id.getPath() + "_" + type.getSerializedName());
        registry.add(Registries.ITEM, new ChemicalItemBuilder(itemId, this, type));
    }

    @Override
    public ElementItem createObject() {
        if (matter_state == null) {
            throw new IllegalStateException("Element " + this.id + " has no matter state: add .matterState(...) in your startup script");
        }
        ElementItem elementItem = new ElementItem(this.id.getPath(), atomicNumber, abbreviation, group, period, matter_state, metal_type, artificial, color, effects);
        ELEMENTS.put(elementItem, groupName);
        LOGGER.info("Successfully registered Element {}", this.id.getPath());
        return elementItem;
    }

    public static class ChemicalItemBuilder extends ItemBuilder {
        private final ElementItemBuilder element;
        private final ChemicalItemType type;

        public ChemicalItemBuilder(ResourceLocation id, ElementItemBuilder element, ChemicalItemType type) {
            super(id);
            this.element = element;
            this.type = type;
        }

        @Override
        public Item createObject() {
            // The element is added to the registry first, so it already exists here
            ElementItem elementItem = (ElementItem) element.get();
            ChemicalItem item = new ChemicalItem(elementItem, type, new Item.Properties());
            CHEMICAL_ITEMS.put(item, elementItem.getGroupName());
            LOGGER.info("Registered {} for {}", type.getSerializedName(), element.id.getPath());
            return item;
        }

        @Override
        public void generateAssets(KubeAssetGenerator generator) {
            ResourceLocation parent = ResourceLocation.fromNamespaceAndPath(ChemLib.MODID, "item/builtin_entity");
            generator.itemModel(this.id, m -> m.parent(parent));
        }
    }
}