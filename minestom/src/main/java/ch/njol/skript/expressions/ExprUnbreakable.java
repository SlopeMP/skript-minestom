package ch.njol.skript.expressions;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.ExpressionType;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.skript.util.Item;
import ch.njol.util.Kleenean;
import net.minestom.server.component.DataComponents;
import net.minestom.server.utils.Unit;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Unbreakable Item")
@Description("Creates an unbreakable (or breakable) copy of an item.")
@Examples("give player unbreakable diamond sword")
public class ExprUnbreakable extends SimpleExpression<Item> {

	static {
		Skript.registerExpression(ExprUnbreakable.class, Item.class, ExpressionType.COMBINED,
			"unbreakable %items%",
			"breakable %items%");
	}

	private Expression<Item> items;
	private boolean unbreakable;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		items = (Expression<Item>) expressions[0];
		unbreakable = matchedPattern == 0;
		return true;
	}

	@Override
	protected Item[] get(Event event) {
		Item[] source = items.getArray(event);
		Item[] out = new Item[source.length];
		for (int i = 0; i < source.length; i++) {
			Item copy = source[i].copy();
			copy.modify(stack -> unbreakable
				? stack.with(DataComponents.UNBREAKABLE, Unit.INSTANCE)
				: stack.without(DataComponents.UNBREAKABLE), false);
			out[i] = copy;
		}
		return out;
	}

	@Override
	public boolean isSingle() {
		return items.isSingle();
	}

	@Override
	public Class<? extends Item> getReturnType() {
		return Item.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return (unbreakable ? "unbreakable " : "breakable ") + items.toString(event, debug);
	}

}
