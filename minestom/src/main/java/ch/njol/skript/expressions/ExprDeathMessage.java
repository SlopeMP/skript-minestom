package ch.njol.skript.expressions;

import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.EventValueExpression;
import ch.njol.skript.util.ComponentWrapper;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Death Message")
@Description("The death message broadcast to chat when a player dies. Can be set or deleted.")
@Examples("""
	on death of player:
		set death message to "%player% was eliminated!"
	on death of player:
		delete death message""")
public class ExprDeathMessage extends EventValueExpression<ComponentWrapper> {

	static {
		register(ExprDeathMessage.class, ComponentWrapper.class, "death message");
	}

	public ExprDeathMessage() {
		super(ComponentWrapper.class, "death-message", null, false);
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "the death message";
	}

}
