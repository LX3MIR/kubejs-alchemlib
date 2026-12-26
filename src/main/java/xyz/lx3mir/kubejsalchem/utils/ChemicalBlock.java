package xyz.lx3mir.kubejsalchem.utils;

import com.smashingmods.chemlib.api.Chemical;
import com.smashingmods.chemlib.api.ChemicalBlockType;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.typings.Param;
import net.minecraft.world.level.block.Block;

@SuppressWarnings("unused")
@Info("Utility class for querying properties of chemical-related blocks")
public class ChemicalBlock {

    @Info(value = "Returns the display color of the block, derived from its element or compound",
            params = {@Param(name = "block", value = "Block to query")})
    public int getChemicalColor(Block block) {
        if (block instanceof com.smashingmods.chemlib.common.blocks.ChemicalBlock) {
            return ((com.smashingmods.chemlib.common.blocks.ChemicalBlock) block).getColor();
        }
        return 0;
    }

    @Info(value = "Returns the chemical associated with the block, or null if none.",
            params = {@Param(name = "block", value = "Block to query")})
    public Chemical getBlockChemical(Block block) {
        if (block instanceof com.smashingmods.chemlib.common.blocks.ChemicalBlock) {
            return ((com.smashingmods.chemlib.common.blocks.ChemicalBlock) block).getChemical();
        }
        return null;
    }

    @Info(
            value = "Gets the chemical block type for the given block, or null if the block is not a ChemicalBlock.",
            params = {@Param(name = "block", value = "The block to check.")})
    public ChemicalBlockType getBlockType(Block block) {
        if (block instanceof com.smashingmods.chemlib.common.blocks.ChemicalBlock) {
            return ((com.smashingmods.chemlib.common.blocks.ChemicalBlock) block).getBlockType();
        }
        return null;
    }


    @Info(value = "Returns true if the given block represents a chemical element.",
            params = {@Param(name = "block", value = "Block to check")})
    public boolean isChemicalBlock(Block block) {
        return block instanceof com.smashingmods.chemlib.common.blocks.ChemicalBlock;
    }
}
