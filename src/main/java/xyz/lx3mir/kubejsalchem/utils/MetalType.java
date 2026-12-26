package xyz.lx3mir.kubejsalchem.utils;

@SuppressWarnings("unused")
public class MetalType {

    public com.smashingmods.chemlib.api.MetalType of(String metalType) {
        if (metalType == null) return null;
        return com.smashingmods.chemlib.api.MetalType.valueOf(metalType);
    }

    public com.smashingmods.chemlib.api.MetalType METAL = com.smashingmods.chemlib.api.MetalType.METAL;
    public com.smashingmods.chemlib.api.MetalType METALLOID = com.smashingmods.chemlib.api.MetalType.METALLOID;
    public com.smashingmods.chemlib.api.MetalType NONMETAL = com.smashingmods.chemlib.api.MetalType.NONMETAL;
}
