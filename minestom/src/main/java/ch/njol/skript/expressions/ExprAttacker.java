package ch.njol.skript.expressions;

import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.EventValueExpression;
import net.minestom.server.entity.Entity;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Attacker")
@Description("The attacker of a damage, attack, or death event, e.g. when a player attacks a zombie this expression represents the player.")
@Examples("""
	on damage:
		attacker is a player
		send "You hit %victim% for %damage%!" to attacker""")
public class ExprAttacker extends EventValueExpression<Entity> {

	static {
		register(ExprAttacker.class, Entity.class, "(attacker|damager)");
	}

	public ExprAttacker() {
		super(Entity.class, "attacker", null, false);
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "the attacker";
	}

}
