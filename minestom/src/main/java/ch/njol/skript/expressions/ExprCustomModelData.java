package ch.njol.skript.expressions;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import ch.njol.skript.util.Item;
import ch.njol.util.coll.CollectionUtils;
import net.minestom.server.component.DataComponents;
import net.minestom.server.item.component.CustomModelData;
import org.bukkit.event.Event;
import org.jspecify.annotations.Nullable;

import java.util.List;

@Name("Custom Model Data")
@Description("The primary numeric custom model data float of an item.")
@Examples("set custom model data of player's tool to 1001")
public class ExprCustomModelData extends SimplePropertyExpression<Item, Number> {

	static {
		register(ExprCustomModelData.class, Number.class, "[custom] model data", "items");
	}

	@Override
	public @Nullable Number convert(Item from) {
		CustomModelData data = from.getItem().get(DataComponents.CUSTOM_MODEL_DATA);
		if (data == null || data.floats().isEmpty()) return null;
		return data.floats().getFirst();
	}

	@Override
	public Class<?> @org.eclipse.jdt.annotation.Nullable [] acceptChange(Changer.ChangeMode mode) {
		return switch (mode) {
			case SET, DELETE, RESET -> CollectionUtils.array(Number.class);
			default -> null;
		};
	}

	@Override
	public void change(Event event, @org.eclipse.jdt.annotation.Nullable Object[] delta, Changer.ChangeMode mode) {
		Number val = delta != null && delta.length > 0 && delta[0] instanceof Number n ? n : null;
		for (Item item : getExpr().getArray(event)) {
			if (mode == Changer.ChangeMode.DELETE || mode == Changer.ChangeMode.RESET || val == null) {
				item.modify(i -> i.without(DataComponents.CUSTOM_MODEL_DATA), true);
			} else {
				CustomModelData existing = item.getItem().get(DataComponents.CUSTOM_MODEL_DATA);
				CustomModelData updated = existing == null
					? new CustomModelData(List.of(val.floatValue()), List.of(), List.of(), List.of())
					: new CustomModelData(List.of(val.floatValue()), existing.flags(), existing.strings(), existing.colors());
				item.modify(i -> i.with(DataComponents.CUSTOM_MODEL_DATA, updated), true);
			}
		}
	}

	@Override
	protected String getPropertyName() {
		return "custom model data";
	}

	@Override
	public Class<? extends Number> getReturnType() {
		return Number.class;
	}

}
