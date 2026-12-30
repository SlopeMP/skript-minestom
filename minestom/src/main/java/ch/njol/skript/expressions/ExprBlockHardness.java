package ch.njol.skript.expressions;

import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import net.minestom.server.instance.block.Block;
import org.jspecify.annotations.Nullable;

@Name("Block Hardness")
@Description("The mining hardness of a block.")
@Examples("send \"%hardness of obsidian%\" to player")
public class ExprBlockHardness extends SimplePropertyExpression<Block, Number> {

	static {
		register(ExprBlockHardness.class, Number.class, "[block] hardness", "blocks");
	}

	@Override
	public @Nullable Number convert(Block from) {
		return from.hardness();
	}

	@Override
	protected String getPropertyName() {
		return "block hardness";
	}

	@Override
	public Class<? extends Number> getReturnType() {
		return Number.class;
	}

}
