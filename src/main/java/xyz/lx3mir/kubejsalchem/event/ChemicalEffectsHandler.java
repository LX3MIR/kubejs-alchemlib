package xyz.lx3mir.kubejsalchem.event;

import com.smashingmods.chemlib.ChemLib;
import com.smashingmods.chemlib.api.Chemical;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import static xyz.lx3mir.kubejsalchem.KubeJSAlchem.*;

@EventBusSubscriber(modid = MODID)
public class ChemicalEffectsHandler {

    private static final Map<Fluid, List<MobEffectInstance>> CACHE = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) return;
        if ((entity.tickCount + entity.getId()) % 20 != 0) return;
        if (entity.level().isClientSide() || !entity.isInFluidType()) return;

        Fluid fluid = entity.level().getFluidState(entity.blockPosition()).getType();
        for (MobEffectInstance effect : CACHE.computeIfAbsent(fluid, ChemicalEffectsHandler::findEffects)) {
            entity.addEffect(new MobEffectInstance(effect));
        }
    }

    private static List<MobEffectInstance> findEffects(Fluid fluid) {
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
        if (!id.getNamespace().equals(ChemLib.MODID)) return List.of();
        String name = id.getPath().replaceFirst("^flowing_", "");

        return Stream.concat(ELEMENTS.keySet().stream(), COMPOUNDS.stream())
                .filter(item -> BuiltInRegistries.ITEM.getKey(item).getPath().equals(name))
                .findFirst()
                .map(Chemical::getEffects)
                .orElse(List.of());
    }
}