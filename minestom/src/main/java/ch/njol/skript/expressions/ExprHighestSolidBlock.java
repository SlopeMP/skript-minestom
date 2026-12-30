package ch.njol.skript.expressions;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.ExpressionType;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.util.Kleenean;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

@Name("Highest Solid Block")
@Description("Returns the position (block vector) of the highest solid (or non-air) block at the given X/Z coordinates.")
@Examples("set {_top} to highest solid block at player in player's world")
public class ExprHighestSolidBlock extends SimpleExpression<BlockVec> {

	static {
		Skript.registerExpression(ExprHighestSolidBlock.class, BlockVec.class, ExpressionType.COMBINED,
			"[the] highest [solid:solid] block [at] %points% [in [(world|instance)] %-instance%]");
	}

	private Expression<Point> points;
	private @Nullable Expression<Instance> instance;
	private boolean solidOnly;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		points = (Expression<Point>) expressions[0];
		instance = (Expression<Instance>) expressions[1];
		solidOnly = parseResult.hasTag("solid");
		return true;
	}

	@Override
	protected BlockVec[] get(Event event) {
		Instance target = instance != null ? instance.getSingle(event) : null;
		if (target == null) {
			var all = MinecraftServer.getInstanceManager().getInstances();
			if (all.isEmpty()) return new BlockVec[0];
			target = all.iterator().next();
		}
		int minY = target.getCachedDimensionType().minY();
		int maxY = target.getCachedDimensionType().maxY() - 1;
		List<BlockVec> results = new ArrayList<>();
		for (Point point : points.getArray(event)) {
			int x = point.blockX();
			int z = point.blockZ();
			if (!target.isChunkLoaded(point)) continue;
			for (int y = maxY; y >= minY; y--) {
				Block block = target.getBlock(x, y, z);
				if (solidOnly ? block.solid() : !block.air()) {
					results.add(new BlockVec(x, y, z));
					break;
				}
			}
		}
		return results.toArray(new BlockVec[0]);
	}

	@Override
	public boolean isSingle() {
		return points.isSingle();
	}

	@Override
	public Class<? extends BlockVec> getReturnType() {
		return BlockVec.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "highest " + (solidOnly ? "solid " : "") + "block at " + points.toString(event, debug)
			+ (instance != null ? " in " + instance.toString(event, debug) : "");
	}

}
