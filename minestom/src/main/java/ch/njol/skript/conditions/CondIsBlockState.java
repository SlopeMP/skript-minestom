package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import net.minestom.server.instance.block.Block;

@Name("Is Solid / Liquid / Air / Occluding / Transparent / Passable")
@Description("Checks whether a block is solid, liquid, air, occluding, transparent, or passable.")
@Examples("""
	if block below player is solid:
	if event-block is liquid:
	if block at player is passable:""")
public class CondIsBlockState extends PropertyCondition<Block> {

	static {
		register(CondIsBlockState.class, "(1:solid|2:liquid|3:air|4:occluding|5:transparent|6:passable)", "blocks");
	}

	private int mark;

	@Override
	public boolean init(Expression<?>[] exprs, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		mark = parseResult.mark;
		return super.init(exprs, matchedPattern, isDelayed, parseResult);
	}

	@Override
	public boolean check(Block block) {
		return switch (mark) {
			case 1 -> block.solid();
			case 2 -> block.liquid();
			case 3 -> block.air();
			case 4 -> block.occludes();
			case 5 -> !block.occludes();
			default -> block.collisionShape().relativeStart().equals(block.collisionShape().relativeEnd());
		};
	}

	@Override
	protected String getPropertyName() {
		return switch (mark) {
			case 1 -> "solid";
			case 2 -> "liquid";
			case 3 -> "air";
			case 4 -> "occluding";
			case 5 -> "transparent";
			default -> "passable";
		};
	}

}
