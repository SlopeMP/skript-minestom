package ch.njol.skript.expressions;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import ch.njol.skript.util.Item;
import ch.njol.util.coll.CollectionUtils;
import net.kyori.adventure.util.RGBLike;
import net.minestom.server.color.Color;
import net.minestom.server.component.DataComponents;
import org.bukkit.event.Event;
import org.jspecify.annotations.Nullable;

@Name("Leather / Dye Color")
@Description("The dyed color of a dyeable item such as leather armor.")
@Examples("set dye color of player's helmet to rgb(255, 0, 128)")
public class ExprLeatherColor extends SimplePropertyExpression<Item, Color> {

	static {
		register(ExprLeatherColor.class, Color.class, "([leather] armor|dye[d]) colo[u]r", "items");
	}

	@Override
	public @Nullable Color convert(Item from) {
		RGBLike rgb = from.getItem().get(DataComponents.DYED_COLOR);
		if (rgb == null) return null;
		return rgb instanceof Color c ? c : new Color(rgb);
	}

	@Override
	public Class<?> @org.eclipse.jdt.annotation.Nullable [] acceptChange(Changer.ChangeMode mode) {
		return switch (mode) {
			case SET, DELETE, RESET -> CollectionUtils.array(RGBLike.class);
			default -> null;
		};
	}

	@Override
	public void change(Event event, @org.eclipse.jdt.annotation.Nullable Object[] delta, Changer.ChangeMode mode) {
		RGBLike color = delta != null && delta.length > 0 && delta[0] instanceof RGBLike rgb ? rgb : null;
		for (Item item : getExpr().getArray(event)) {
			if (mode == Changer.ChangeMode.DELETE || mode == Changer.ChangeMode.RESET || color == null) {
				item.modify(i -> i.without(DataComponents.DYED_COLOR), true);
			} else {
				item.modify(i -> i.with(DataComponents.DYED_COLOR, new Color(color)), true);
			}
		}
	}

	@Override
	protected String getPropertyName() {
		return "dye color";
	}

	@Override
	public Class<? extends Color> getReturnType() {
		return Color.class;
	}

}
