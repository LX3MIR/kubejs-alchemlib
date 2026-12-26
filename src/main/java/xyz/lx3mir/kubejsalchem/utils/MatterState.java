package xyz.lx3mir.kubejsalchem.utils;

@SuppressWarnings("unused")
public class MatterState {

    public com.smashingmods.chemlib.api.MatterState of(String matterState) {
        if (matterState == null) return null;
        return com.smashingmods.chemlib.api.MatterState.valueOf(matterState);
    }

    public com.smashingmods.chemlib.api.MatterState SOLID = com.smashingmods.chemlib.api.MatterState.SOLID;
    public com.smashingmods.chemlib.api.MatterState LIQUID = com.smashingmods.chemlib.api.MatterState.LIQUID;
    public com.smashingmods.chemlib.api.MatterState GAS = com.smashingmods.chemlib.api.MatterState.GAS;
}
