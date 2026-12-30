package ch.njol.skript.expressions;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import ch.njol.skript.util.Item;
import ch.njol.util.coll.CollectionUtils;
import net.minestom.server.component.DataComponents;
import org.bukkit.event.Event;
import org.jspecify.annotations.Nullable;

@Name("Max Stack Size")
@Description("The maximum stack size of an item (1 to 99).")
@Examples("set max stack size of player's tool to 16")
public class ExprMaxStackSize extends SimplePropertyExpression<Item, Integer> {

	static {
		register(ExprMaxStackSize.class, Integer.class, "max[imum] stack size", "items");
	}

	@Override
	public @Nullable Integer convert(Item from) {
		Integer custom = from.getItem().get(DataComponents.MAX_STACK_SIZE);
		return custom != null ? custom : from.getItem().material().maxStackSize();
	}

	@Override
	public Class<?> @org.eclipse.jdt.annotation.Nullable [] acceptChange(Changer.ChangeMode mode) {
		return switch (mode) {
			case SET, RESET -> CollectionUtils.array(Number.class);
			default -> null;
		};
	}

	@Override
	public void change(Event event, @org.eclipse.jdt.annotation.Nullable Object[] delta, Changer.ChangeMode mode) {
		Integer val = delta != null && delta.length > 0 && delta[0] instanceof Number n ? n.intValue() : null;
		for (Item item : getExpr().getArray(event)) {
			if (mode == Changer.ChangeMode.RESET) {
				item.modify(i -> i.without(DataComponents.MAX_STACK_SIZE), true);
			} else if (val != null) {
				int clamped = Math.max(1, Math.min(99, val));
				item.modify(i -> i.with(DataComponents.MAX_STACK_SIZE, clamped), true);
			}
		}
	}

	@Override
	protected String getPropertyName() {
		return "max stack size";
	}

	@Override
	public Class<? extends Integer> getReturnType() {
		return Integer.class;
	}

}
