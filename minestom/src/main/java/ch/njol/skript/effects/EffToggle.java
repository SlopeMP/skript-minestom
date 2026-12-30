package ch.njol.skript.effects;

import ch.njol.skript.Skript;
import ch.njol.skript.classes.Changer;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Toggle Boolean")
@Description("Toggles a boolean variable or expression between true and false.")
@Examples("toggle {_enabled}")
public class EffToggle extends Effect {

	static {
		Skript.registerEffect(EffToggle.class, "toggle %~boolean%");
	}

	private Expression<Boolean> value;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		value = (Expression<Boolean>) expressions[0];
		if (!Changer.ChangerUtils.acceptsChange(value, Changer.ChangeMode.SET, Boolean.class)) {
			Skript.error(value + " cannot be toggled because it cannot be set to a boolean.");
			return false;
		}
		return true;
	}

	@Override
	protected void execute(Event event) {
		Boolean current = value.getSingle(event);
		boolean next = current == null || !current;
		value.change(event, new Boolean[]{next}, Changer.ChangeMode.SET);
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "toggle " + value.toString(event, debug);
	}

}
