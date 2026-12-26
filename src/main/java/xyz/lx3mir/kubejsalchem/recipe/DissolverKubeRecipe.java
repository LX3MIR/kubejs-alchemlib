package xyz.lx3mir.kubejsalchem.recipe;

import com.smashingmods.alchemistry.common.recipe.dissolver.ProbabilityGroup;
import com.smashingmods.alchemistry.common.recipe.dissolver.ProbabilitySet;
import dev.latvian.mods.kubejs.plugin.builtin.wrapper.ItemWrapper;
import dev.latvian.mods.kubejs.recipe.KubeRecipe;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.BooleanComponent;
import dev.latvian.mods.kubejs.recipe.component.ComponentValueMap;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeConstructor;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaType;
import dev.latvian.mods.rhino.Context;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@SuppressWarnings("unused")
public class DissolverKubeRecipe extends KubeRecipe {

    public DissolverKubeRecipe withSet(Context cx, Object items, double probability) {
        RecipeKey<ProbabilitySet> key = AlchemistrySchemas.DISSOLVER_OUTPUT;
        ProbabilitySet set = getValue(key);

        if (probability <= 0 || (!Objects.requireNonNull(set).isWeighted() && probability > 100)) {
            throw new IllegalArgumentException("Bad probability " + probability + ": use more than 0, and at most 100 if not weighted");
        }

        List<ItemStack> stacks = new ArrayList<>();
        if (items instanceof Iterable<?> list) {
            list.forEach(item -> stacks.add(toStack(cx, item)));
        } else {
            stacks.add(toStack(cx, items));
        }

        List<ProbabilityGroup> groups = new ArrayList<>(set.getProbabilityGroups());
        groups.add(new ProbabilityGroup(stacks, probability));
        setValue(key, new ProbabilitySet(groups, set.isWeighted(), set.getRolls()));
        return this;
    }

    private static ItemStack toStack(Context cx, Object item) {
        ItemStack stack = ItemWrapper.wrap(cx, item);
        // minecraft:air is allowed: it is how a "nothing" roll is written
        if (stack.isEmpty() && !"minecraft:air".equals(String.valueOf(item))) {
            throw new IllegalArgumentException("Unknown item in dissolver set: " + item);
        }
        return stack;
    }

    // Turns (input, weighted, rolls) into an empty ProbabilitySet for withSet() to fill
    static class Constructor extends RecipeConstructor {
        private static final RecipeKey<Boolean> WEIGHTED = BooleanComponent.BOOLEAN.otherKey("weighted");
        private static final RecipeKey<Integer> ROLLS = NumberComponent.POSITIVE_INT.otherKey("rolls");

        static Constructor inputOnly() {
            return new Constructor(AlchemistrySchemas.DISSOLVER_INPUT);
        }

        static Constructor full() {
            return new Constructor(AlchemistrySchemas.DISSOLVER_INPUT, WEIGHTED, ROLLS);
        }

        private Constructor(RecipeKey<?>... keys) {
            super(keys);
        }

        @Override
        public void setValues(RecipeScriptContext cx, RecipeSchemaType schemaType, ComponentValueMap from) {
            boolean full = keys.size() == 3;
            boolean weighted = full && from.getValue(cx, WEIGHTED);
            int rolls = full ? from.getValue(cx, ROLLS) : 1;

            var recipe = cx.recipe();
            recipe.setValue(AlchemistrySchemas.DISSOLVER_INPUT, from.getValue(cx, AlchemistrySchemas.DISSOLVER_INPUT));
            recipe.setValue(AlchemistrySchemas.DISSOLVER_OUTPUT, new ProbabilitySet(new ArrayList<>(), weighted, rolls));
        }
    }
}