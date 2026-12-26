package xyz.lx3mir.kubejsalchem.recipe;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.smashingmods.alchemistry.common.recipe.AlchemistryRecipeCodecs;
import com.smashingmods.alchemistry.common.recipe.dissolver.ProbabilitySet;
import com.smashingmods.alchemylib.api.item.IngredientStack;
import dev.latvian.mods.kubejs.fluid.FluidWrapper;
import dev.latvian.mods.kubejs.plugin.builtin.wrapper.IngredientWrapper;
import dev.latvian.mods.kubejs.plugin.builtin.wrapper.ItemWrapper;
import dev.latvian.mods.kubejs.plugin.builtin.wrapper.SizedIngredientWrapper;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.filter.RecipeMatchContext;
import dev.latvian.mods.kubejs.recipe.match.FluidMatch;
import dev.latvian.mods.kubejs.recipe.match.ItemMatch;
import dev.latvian.mods.kubejs.recipe.match.ReplacementMatchInfo;
import dev.latvian.mods.kubejs.recipe.schema.KubeRecipeFactory;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.util.JsonUtils;
import dev.latvian.mods.rhino.type.TypeInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.function.BiFunction;

public final class AlchemistrySchemas {

    private static final RecipeComponentType<IngredientStack> INGREDIENT_STACK = type(
            "ingredient_stack", AlchemistryRecipeCodecs.INGREDIENT_STACK, TypeInfo.of(IngredientStack.class),
            AlchemistrySchemas::wrapIngredientStack,
            (cx, value, match) -> match.match() instanceof ItemMatch m && m.matches(cx, value.getIngredient(), match.exact()));

    private static final RecipeComponentType<ItemStack> ITEM_STACK = type(
            "item_stack", AlchemistryRecipeCodecs.ITEM_STACK, ItemWrapper.TYPE_INFO,
            (cx, from) -> isObjectWith(cx, from, "item")
                    ? parse(cx, AlchemistryRecipeCodecs.ITEM_STACK, from)
                    : ItemWrapper.wrap(cx.cx(), from),
            (cx, value, match) -> match.match() instanceof ItemMatch m && m.matches(cx, value, match.exact()));

    private static final RecipeComponentType<FluidStack> FLUID_STACK = type(
            "fluid_stack", AlchemistryRecipeCodecs.FLUID_STACK, FluidWrapper.TYPE_INFO,
            (cx, from) -> isObjectWith(cx, from, "fluid")
                    ? parse(cx, AlchemistryRecipeCodecs.FLUID_STACK, from)
                    : FluidWrapper.wrap(cx.cx(), from),
            (cx, value, match) -> match.match() instanceof FluidMatch m && m.matches(cx, value, match.exact()));

    private static final RecipeComponentType<ProbabilitySet> PROBABILITY_SET = type(
            "probability_set", ProbabilitySet.CODEC, TypeInfo.of(ProbabilitySet.class),
            (cx, from) -> from instanceof ProbabilitySet set ? set : parse(cx, ProbabilitySet.CODEC, from),
            (cx, value, match) -> match.match() instanceof ItemMatch m && value.getProbabilityGroups().stream()
                    .flatMap(group -> group.getOutput().stream())
                    .anyMatch(stack -> !stack.isEmpty() && m.matches(cx, stack, match.exact())));

    static final RecipeKey<ProbabilitySet> DISSOLVER_OUTPUT = PROBABILITY_SET.outputKey("output");
    static final RecipeKey<IngredientStack> DISSOLVER_INPUT = INGREDIENT_STACK.inputKey("input");

    private AlchemistrySchemas() {
    }

    public static void registerComponents(RecipeComponentTypeRegistry registry) {
        registry.register(INGREDIENT_STACK);
        registry.register(ITEM_STACK);
        registry.register(FLUID_STACK);
        registry.register(PROBABILITY_SET);
    }

    public static void registerSchemas(RecipeSchemaRegistry registry) {
        var group = StringComponent.STRING.otherKey("group");

        register(registry, "atomizer", new RecipeSchema(
                ITEM_STACK.outputKey("result"),
                FLUID_STACK.inputKey("input"),
                StringComponent.STRING.otherKey("group").optional("atomizer")));

        register(registry, "combiner", new RecipeSchema(
                ITEM_STACK.outputKey("result"),
                INGREDIENT_STACK.instance().asList().inputKey("input"),
                group));

        register(registry, "compactor", new RecipeSchema(
                ITEM_STACK.outputKey("result"),
                INGREDIENT_STACK.inputKey("input"),
                StringComponent.STRING.otherKey("group").optional("compactor")));

        register(registry, "dissolver", new RecipeSchema(
                DISSOLVER_OUTPUT,
                DISSOLVER_INPUT,
                StringComponent.STRING.otherKey("group").optional("dissolver").alwaysWrite())
                .factory(new KubeRecipeFactory(
                        ResourceLocation.fromNamespaceAndPath("kubejsalchem", "dissolver"),
                        DissolverKubeRecipe.class, DissolverKubeRecipe::new))
                .constructor(DissolverKubeRecipe.Constructor.inputOnly())
                .constructor(DissolverKubeRecipe.Constructor.full()));

        register(registry, "liquifier", new RecipeSchema(
                FLUID_STACK.outputKey("result"),
                INGREDIENT_STACK.inputKey("input"),
                StringComponent.STRING.otherKey("group").optional("liquifier")));

        register(registry, "fission", new RecipeSchema(
                ITEM_STACK.outputKey("output1"),
                ITEM_STACK.outputKey("output2"),
                ITEM_STACK.inputKey("input"),
                group));

        register(registry, "fusion", new RecipeSchema(
                ITEM_STACK.outputKey("output"),
                ITEM_STACK.inputKey("input1"),
                ITEM_STACK.inputKey("input2"),
                group));
    }

    private static void register(RecipeSchemaRegistry registry, String name, RecipeSchema schema) {
        registry.register(ResourceLocation.fromNamespaceAndPath("alchemistry", name), schema);
    }

    private static IngredientStack wrapIngredientStack(RecipeScriptContext cx, Object from) {
        if (from instanceof IngredientStack stack) return stack;
        if (isObjectWith(cx, from, "ingredient")) return parse(cx, AlchemistryRecipeCodecs.INGREDIENT_STACK, from);

        var sized = SizedIngredientWrapper.wrap(cx.cx(), from);
        if (sized.count() > 64) {
            throw new IllegalArgumentException("Alchemistry input count must be 64 or less, got " + sized.count());
        }
        return new IngredientStack(sized.ingredient(), sized.count());
    }

    private static boolean isObjectWith(RecipeScriptContext cx, Object from, String key) {
        return (from instanceof JsonObject || cx.cx().isMapLike(from))
                && JsonUtils.of(cx.cx(), from) instanceof JsonObject json && json.has(key);
    }

    private static <T> T parse(RecipeScriptContext cx, Codec<T> codec, Object from) {
        return codec.parse(cx.ops().json(), JsonUtils.of(cx.cx(), from)).getOrThrow();
    }

    private static <T> RecipeComponentType<T> type(String name, Codec<T> codec, TypeInfo typeInfo,
                                                   BiFunction<RecipeScriptContext, Object, T> wrapper,
                                                   Matcher<T> matcher) {
        return RecipeComponentType.unit(ResourceLocation.fromNamespaceAndPath("kubejsalchem", name),
                type -> new Component<>(type, codec, typeInfo, wrapper, matcher));
    }

    @FunctionalInterface
    private interface Matcher<T> {
        boolean test(RecipeMatchContext cx, T value, ReplacementMatchInfo match);
    }

    private record Component<T>(RecipeComponentType<?> type, Codec<T> codec, TypeInfo typeInfo,
                                BiFunction<RecipeScriptContext, Object, T> wrapper,
                                Matcher<T> matcher) implements RecipeComponent<T> {
        @Override
        public T wrap(RecipeScriptContext cx, Object from) {
            return wrapper.apply(cx, from);
        }

        @Override
        public boolean matches(RecipeMatchContext cx, T value, ReplacementMatchInfo match) {
            return matcher.test(cx, value, match);
        }

        @Override
        @SuppressWarnings("unchecked")
        public T replace(RecipeScriptContext cx, T original, ReplacementMatchInfo match, Object with) {
            if (original instanceof IngredientStack stack && matches(cx, original, match)) {
                return (T) new IngredientStack(IngredientWrapper.wrap(cx.cx(), with), stack.getCount());
            }
            return RecipeComponent.super.replace(cx, original, match, with);
        }
    }
}