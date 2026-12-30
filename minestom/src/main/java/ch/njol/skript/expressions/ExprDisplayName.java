package ch.njol.skript.expressions;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import ch.njol.skript.util.ComponentWrapper;
import ch.njol.util.coll.CollectionUtils;
import net.kyori.adventure.text.Component;
import net.minestom.server.entity.Player;
import org.bukkit.event.Event;
import org.jspecify.annotations.Nullable;

import static ch.njol.skript.util.ComponentWrapper.toWrapper;

@Name("Display Name")
@Description("The display name of a player (shown in tab list / custom display). Can be set, reset, or deleted.")
@Examples("set display name of player to mm(\"<gold>VIP %player%\")")
public class ExprDisplayName extends SimplePropertyExpression<Player, ComponentWrapper> {

	static {
		register(ExprDisplayName.class, ComponentWrapper.class, "display[ ]name", "players");
	}

	@Override
	public @Nullable ComponentWrapper convert(Player from) {
		Component displayName = from.getDisplayName();
		return displayName != null ? toWrapper(displayName) : toWrapper(Component.text(from.getUsername()));
	}

	@Override
	public Class<?> @Nullable [] acceptChange(Changer.ChangeMode mode) {
		return switch (mode) {
			case SET, RESET, DELETE -> CollectionUtils.array(ComponentWrapper.class);
			default -> null;
		};
	}

	@Override
	public void change(Event event, @org.eclipse.jdt.annotation.Nullable Object[] delta, Changer.ChangeMode mode) {
		Component component = (delta != null && delta.length > 0 && delta[0] instanceof ComponentWrapper w)
			? w.getComponent()
			: null;
		for (Player player : getExpr().getArray(event)) {
			switch (mode) {
				case SET -> player.setDisplayName(component);
				case RESET, DELETE -> player.setDisplayName(null);
			}
		}
	}

	@Override
	protected String getPropertyName() {
		return "display name";
	}

	@Override
	public Class<? extends ComponentWrapper> getReturnType() {
		return ComponentWrapper.class;
	}

}
