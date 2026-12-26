package xyz.lx3mir.kubejsalchem.custom;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.smashingmods.chemlib.ChemLib;
import com.smashingmods.chemlib.api.ChemicalItemType;
import com.smashingmods.chemlib.api.MatterState;
import com.smashingmods.chemlib.common.items.ChemicalItem;
import com.smashingmods.chemlib.common.items.CompoundItem;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.color.KubeColor;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import static xyz.lx3mir.kubejsalchem.KubeJSAlchem.*;

@SuppressWarnings("unused")
@Info(
        value = "Builder class for creating custom compounds in KubeJSAlchem. " +
                "Allows setting matter state, description, color, components, and effects. " +
                "Automatically generates assets and registers the compound."
)
public class CompoundItemBuilder extends ItemBuilder {

    private MatterState matter_state;
    private String description;
    private String color;
    private boolean hasDust;
    private boolean hasRecipes = true;
    private final HashMap<String, Integer> components = new LinkedHashMap<>();
    private final List<MobEffectInstance> effects = new ArrayList<>();

    public CompoundItemBuilder(ResourceLocation i) {
        super(i);
    }

    @Info(value = "Sets the matter state of the compound (SOLID, LIQUID, GAS). " +
            "This uses the MatterState wrapper from xyz.cryptix.kubejsalchem.utils.",
            params = {@Param(name = "matter_state", value = "The matter state enum (SOLID, LIQUID, GAS) from MatterState")})
    public CompoundItemBuilder matterState(MatterState matter_state) {
        this.matter_state = matter_state;
        return this;
    }

    @Info(value = "Sets a description for the compound.", params = {@Param(name = "description", value = "Compound Description")})
    public CompoundItemBuilder description(String description) {
        this.description = description;
        return this;
    }

    @Info(value = "Sets the display color of the compound in hexadecimal format.", params = {@Param(name = "color", value = "Hex color string")})
    public CompoundItemBuilder compoundColor(KubeColor color) {
        this.color = color.kjs$toHexString().replace("#", "");
        return this;
    }

    @Info(value = "Sets whether the compound has a Dust item", params = {@Param(name = "hasDust", value = "Boolean flag")})
    public CompoundItemBuilder hasDust(boolean hasDust) {
        this.hasDust = hasDust;
        return this;
    }

    @Info(value = "Marks whether the element has a Dust item (shorthand method).")
    public CompoundItemBuilder hasDust() {
        return hasDust(true);
    }

    @Info(value = "Generates combiner and dissolver recipes from the compound's components",
            params = {@Param(name = "hasRecipes", value = "Boolean flag")})
    public CompoundItemBuilder hasRecipes(boolean hasRecipes) {
        this.hasRecipes = hasRecipes;
        return this;
    }

    @Info(value = "Generates combiner and dissolver recipes from the compound's components (shorthand method).")
    public CompoundItemBuilder hasRecipes() {
        return hasRecipes(true);
    }

    @Info(value = "Adds a component with a specified count to the compound.",
            params = {@Param(name = "item", value = "The item ID to add"),
                    @Param(name = "count", value = "Quantity of the item")})
    public CompoundItemBuilder withComponent(String item, Integer count) {
        components.put(item, count);
        return this;
    }

    @Info(value = "Adds a component with a default count of 1.",
            params = {@Param(name = "item", value = "The item ID to add")})
    public CompoundItemBuilder withComponent(String item) {
        return withComponent(item,1);
    }

    @Info(value = "Adds a MobEffectInstance effect to the compound.",
            params = {@Param(name = "effect", value = "Effect ID (Minecraft registry name)"),
                    @Param(name = "duration", value = "Duration in ticks"),
                    @Param(name = "amplifier", value = "Effect strength")})
    public CompoundItemBuilder withEffect(String effect, int duration, int amplifier) {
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
        generator.itemModel(this.id, (m) -> m.parent(ResourceLocation.fromNamespaceAndPath(ChemLib.MODID, String.format("item/compound_%s_model", this.matter_state.getSerializedName()))));
    }

    @Override
    public void generateLang(LangKubeEvent lang) {
        if (description != null) lang.add(String.format("%s.jei.compound.%s.description", ChemLib.MODID, this.id.getPath()), description);
        super.generateLang(lang);
    }

    @Override
    public CompoundItem createObject() {
        CompoundItem item = new CompoundItem(this.id.getPath(), matter_state, components, description, color, effects);
        COMPOUNDS.add(item);
        LOGGER.info("Successfully registered Compound {}", this.id.getPath());
        return item;
    }

    // KubeJS registers the dust item for us, so nothing is added during RegisterEvent by hand
    @Override
    public void createAdditionalObjects(AdditionalObjectRegistry registry) {
        super.createAdditionalObjects(registry);
        if (hasDust && matter_state == MatterState.SOLID) {
            ResourceLocation dustId = ResourceLocation.fromNamespaceAndPath(ChemLib.MODID, this.id.getPath() + "_dust");
            registry.add(Registries.ITEM, new DustBuilder(dustId, this));
        }
    }

    @Override
    public void generateData(KubeDataGenerator generator) {
        super.generateData(generator);
        if (!hasRecipes || components.isEmpty()) return;

        // The combiner has 4 input slots
        if (components.size() <= 4) {
            JsonArray inputs = new JsonArray();
            components.forEach((name, count) -> {
                JsonObject input = new JsonObject();
                input.add("ingredient", stack(componentId(name), null));
                input.addProperty("count", count);
                inputs.add(input);
            });

            JsonObject combiner = recipe("combiner");
            combiner.add("input", inputs);
            combiner.add("result", stack(this.id.toString(), 1));
            write(generator, "combiner", combiner);
        } else {
            LOGGER.warn("{} has more than 4 components, so it gets no combiner recipe", this.id);
        }

        JsonArray results = new JsonArray();
        components.forEach((name, count) -> results.add(stack(componentId(name), count)));

        JsonObject group = new JsonObject();
        group.addProperty("probability", 100);
        group.add("results", results);
        JsonArray groups = new JsonArray();
        groups.add(group);

        JsonObject output = new JsonObject();
        output.addProperty("weighted", false);
        output.addProperty("rolls", 1);
        output.add("groups", groups);

        JsonObject input = new JsonObject();
        input.add("ingredient", stack(this.id.toString(), null));
        input.addProperty("count", 1);

        JsonObject dissolver = recipe("dissolver");
        dissolver.add("input", input);
        dissolver.add("output", output);
        write(generator, "dissolver", dissolver);
    }

    // "deuterium" means chemlib:deuterium, and a full id such as "minecraft:coal" is kept
    private static String componentId(String name) {
        return name.contains(":") ? name : ChemLib.MODID + ":" + name;
    }

    private static JsonObject stack(String item, Integer count) {
        JsonObject json = new JsonObject();
        json.addProperty("item", item);
        if (count != null) json.addProperty("count", count);
        return json;
    }

    private static JsonObject recipe(String machine) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "alchemistry:" + machine);
        json.addProperty("group", machine);
        return json;
    }

    // Ends up as data/kubejsalchem/recipe/<machine>/<compound>.json
    private void write(KubeDataGenerator generator, String machine, JsonObject json) {
        String path = "recipe/" + machine + "/" + this.id.getPath() + ".json";
        generator.json(ResourceLocation.fromNamespaceAndPath(MODID, path), json);
    }

    public static class DustBuilder extends ItemBuilder {
        private final CompoundItemBuilder compound;

        public DustBuilder(ResourceLocation id, CompoundItemBuilder compound) {
            super(id);
            this.compound = compound;
        }

        @Override
        public Item createObject() {
            // The compound is added to the registry first, so it already exists here
            ChemicalItem dust = new ChemicalItem((CompoundItem) compound.get(), ChemicalItemType.COMPOUND, new Item.Properties());
            CHEMICAL_ITEMS.put(dust, "");
            LOGGER.info("Successfully registered Dust Item for Compound {}", compound.id.getPath());
            return dust;
        }

        @Override
        public void generateAssets(KubeAssetGenerator generator) {
            generator.itemModel(this.id, m -> m.parent(ResourceLocation.fromNamespaceAndPath(ChemLib.MODID, "item/compound_dust_model")));
        }
    }
}