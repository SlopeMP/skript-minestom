package ch.njol.skript.expressions;

import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.EventValueExpression;
import net.minestom.server.entity.Entity;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Victim")
@Description("The victim of a damage, attack, death, or projectile hit event.")
@Examples("""
	on damage:
		send "You were hit by %attacker%!" to victim""")
public class ExprVictim extends EventValueExpression<Entity> {

	static {
		register(ExprVictim.class, Entity.class, "(victim|damaged|attacked)");
	}

	public ExprVictim() {
		super(Entity.class, "victim", null, false);
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "the victim";
	}

}
