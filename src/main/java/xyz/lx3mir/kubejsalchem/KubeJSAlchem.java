package xyz.lx3mir.kubejsalchem;

import com.mojang.logging.LogUtils;
import com.smashingmods.chemlib.ChemLib;
import com.smashingmods.chemlib.common.items.ChemicalItem;
import com.smashingmods.chemlib.common.items.CompoundItem;
import com.smashingmods.chemlib.common.items.ElementItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod(KubeJSAlchem.MODID)
public class KubeJSAlchem {
    public static final String MODID = "kubejsalchem";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final Map<ElementItem, String> ELEMENTS = new HashMap<>();
    public static final List<CompoundItem> COMPOUNDS = new ArrayList<>();
    public static final Map<ChemicalItem, String> CHEMICAL_ITEMS = new HashMap<>();

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ChemLib.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ChemLib.MODID);

    public KubeJSAlchem(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
        //modEventBus.register(this);
    }
}
