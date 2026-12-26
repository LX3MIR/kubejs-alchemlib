package xyz.lx3mir.kubejsalchem.custom;

import com.smashingmods.chemlib.api.MatterState;
import com.smashingmods.chemlib.common.items.ElementItem;
import dev.latvian.mods.kubejs.color.KubeColor;
import dev.latvian.mods.kubejs.registry.AdditionalObjectRegistry;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.typings.Param;
import net.minecraft.resources.ResourceLocation;
import xyz.lx3mir.kubejsalchem.KjsAlchemUtils;

import static xyz.lx3mir.kubejsalchem.KubeJSAlchem.LOGGER;

@SuppressWarnings("unused")
@Info(
        value = "Builder class for creating custom isotopes for chemical elements in KubeJSAlchem. " +
                "Allows setting atomic number, abbreviation, group, period, matter state, metal type, artificial flag, color, and effects."
)
public class IsotopeItemBuilder extends ElementItemBuilder {

    private int isotope;
    private String parentElement;

    @Info(value = "Sets the display color of the isotope in hexadecimal format.", params = {@Param(name = "color", value = "Hex color string")})
    public ElementItemBuilder isotopeColor(KubeColor color) {
        this.color = color.kjs$toHexString().replace("#", "");
        return this;
    }

    @Info(value = "Sets the element isotope number.", params = {@Param(name = "isotope", value = "Integer value of the element's isotope number")})
    public ElementItemBuilder isotopeOf(String parentElement, int isotope) {
        this.parentElement = parentElement;
        this.isotope = isotope;
        return this;
    }

    @Override
    public void createAdditionalObjects(AdditionalObjectRegistry registry) {
        if (parentElement == null) {throw new IllegalStateException("Isotope must define a parent element");}
        super.createAdditionalObjects(registry);
    }

    @Override
    public ElementItem createObject() {
        if (parentElement == null) {throw new IllegalStateException("Isotope must define a parent element");}
        this.matter_state = this.matter_state == null ? KjsAlchemUtils.getElementMatterState(parentElement) : MatterState.SOLID;
        if (this.metal_type == null) this.metal_type = KjsAlchemUtils.getElementMetalType(parentElement);
        if (this.atomicNumber == 0) this.atomicNumber = KjsAlchemUtils.getElementAtomicNumber(parentElement);

        this.abbreviation = KjsAlchemUtils.numberToSuperScript(isotope) + KjsAlchemUtils.getElementAbbreviation(parentElement);
        this.period = KjsAlchemUtils.getElementPeriod(parentElement);
        this.group = KjsAlchemUtils.getElementGroup(parentElement);
        this.groupName = "Isotopes";

        LOGGER.info("Successfully registered Isotope {}-{} for Element {}", this.id.getPath(), this.isotope, parentElement);
        return super.createObject();
    }

    public IsotopeItemBuilder(ResourceLocation i) {
        super(i);
    }

}