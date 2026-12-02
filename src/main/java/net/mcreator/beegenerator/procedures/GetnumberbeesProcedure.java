package net.mcreator.beegenerator.procedures;


import net.minecraft.world.level.LevelAccessor;

public class GetnumberbeesProcedure {
	public static String execute(LevelAccessor world, double x, double y, double z) {
		String beeCountText = "";
		beeCountText = "0 Bees Connected";
		if (world instanceof net.minecraft.world.level.Level _level) {
			int ix = (int) x;
			int iy = (int) y;
			int iz = (int) z;
			net.minecraft.core.BlockPos abovePos = new net.minecraft.core.BlockPos(ix, iy + 1, iz);
			net.minecraft.world.level.block.state.BlockState stateAbove = _level.getBlockState(abovePos);
			if (stateAbove.is(net.minecraft.tags.BlockTags.FENCES)) {
				int validBees = 0;
				net.minecraft.world.phys.AABB bb = new net.minecraft.world.phys.AABB(ix - 10, iy - 10, iz - 10, ix + 10, iy + 10, iz + 10);
				java.util.List<net.minecraft.world.entity.animal.Bee> bees = _level.getEntitiesOfClass(net.minecraft.world.entity.animal.Bee.class, bb);
				for (net.minecraft.world.entity.animal.Bee bee : bees) {
					if (bee.isLeashed()) {
						net.minecraft.world.entity.Entity leashHolder = bee.getLeashHolder();
						if (leashHolder instanceof net.minecraft.world.entity.decoration.LeashFenceKnotEntity knot) {
							if (knot.blockPosition().equals(abovePos)) {
								validBees++;
							}
						}
					}
				}
				// This updates the local variable with the final count!
				beeCountText = validBees + " Bees Connected";
			}
		}
		return beeCountText;
	}
}