package net.mcreator.beegenerator.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

public class GetnGenerationTextProcedure {
    public static String execute(LevelAccessor world, double x, double y, double z) {
        // Find the generator block
        BlockEntity be = world.getBlockEntity(new BlockPos((int) x, (int) y, (int) z));
        int power = 0;
        
        // Read the memory tag we saved in the tick update
        if (be != null) {
            power = be.getPersistentData().getInt("genDisplay");
        }
        
        // Return the formatted text to your GUI
        if (be != null && be.getPersistentData().contains("genDisplayExact")) {
            double exact = be.getPersistentData().getDouble("genDisplayExact");
            String shown = exact == Math.floor(exact) ? String.valueOf((long) exact) : String.format(java.util.Locale.ROOT, "%.1f", exact);
            return "Generating: " + shown + " FE/t";
        }
        return "Generating: " + power + " FE/t";
    }
}