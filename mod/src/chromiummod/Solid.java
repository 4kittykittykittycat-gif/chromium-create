package chromiummod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

/** "Does this block have a solid layer". Forge works it out again for every face of every block, here each block remembers it. */
public final class Solid {
	private static int models = 1;

	/** New models: ask again. */
	public static void reset() {
		models++;
	}

	public static boolean is(BlockState s) {
		int known = s.eoSolid;
		if (known >> 1 != models) {
			boolean solid = Minecraft.getInstance().getBlockRenderer().getBlockModel(s).getRenderTypes(s, RandomSource.create(42L), ModelData.EMPTY).contains(RenderType.solid());
			s.eoSolid = known = models << 1 | (solid ? 1 : 0);
		}
		return (known & 1) != 0;
	}
}
