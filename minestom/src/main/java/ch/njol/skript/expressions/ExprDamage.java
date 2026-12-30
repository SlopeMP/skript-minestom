package ch.njol.skript.expressions;

import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.EventValueExpression;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Damage")
@Description("How much damage is done in a damage event. Can be set, added to, reduced, or reset.")
@Examples("""
	on damage:
		increase damage by 2
	on damage of player:
		set damage to damage / 2""")
public class ExprDamage extends EventValueExpression<Number> {

	static {
		register(ExprDamage.class, Number.class, "damage");
	}

	public ExprDamage() {
		super(Number.class, "damage", null, false);
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "the damage";
	}

}
