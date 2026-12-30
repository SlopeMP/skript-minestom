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
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

@Name("Blocks Between / Within")
@Description("Returns all block positions within the cuboid defined by two corner points.")
@Examples("loop blocks within location(0, 40, 0) and location(2, 42, 2):")
public class ExprBlocksBetween extends SimpleExpression<BlockVec> {

	static {
		Skript.registerExpression(ExprBlocksBetween.class, BlockVec.class, ExpressionType.COMBINED,
			"[(all [[of] the]|the)] blocks (between|within) %point% and %point%");
	}

	private Expression<Point> first;
	private Expression<Point> second;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		first = (Expression<Point>) expressions[0];
		second = (Expression<Point>) expressions[1];
		return true;
	}

	@Override
	protected BlockVec[] get(Event event) {
		Point p1 = first.getSingle(event);
		Point p2 = second.getSingle(event);
		if (p1 == null || p2 == null) return new BlockVec[0];
		int minX = Math.min(p1.blockX(), p2.blockX());
		int maxX = Math.max(p1.blockX(), p2.blockX());
		int minY = Math.min(p1.blockY(), p2.blockY());
		int maxY = Math.max(p1.blockY(), p2.blockY());
		int minZ = Math.min(p1.blockZ(), p2.blockZ());
		int maxZ = Math.max(p1.blockZ(), p2.blockZ());
		List<BlockVec> blocks = new ArrayList<>();
		for (int x = minX; x <= maxX; x++) {
			for (int y = minY; y <= maxY; y++) {
				for (int z = minZ; z <= maxZ; z++) {
					blocks.add(new BlockVec(x, y, z));
				}
			}
		}
		return blocks.toArray(new BlockVec[0]);
	}

	@Override
	public boolean isSingle() {
		return false;
	}

	@Override
	public Class<? extends BlockVec> getReturnType() {
		return BlockVec.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "blocks between " + first.toString(event, debug) + " and " + second.toString(event, debug);
	}

}
