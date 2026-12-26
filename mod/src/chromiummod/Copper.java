package chromiummod;

import com.google.common.collect.BiMap;
import java.util.function.UnaryOperator;
import net.minecraft.world.level.block.Block;

/** Create adds its copper blocks to the ones that weather. The game asks here instead of being changed by reflection. */
public final class Copper {
	public static UnaryOperator<BiMap<Block, Block>> add = m -> m;

	public static BiMap<Block, Block> weathering(BiMap<Block, Block> m) {
		return add.apply(m);
	}
}
