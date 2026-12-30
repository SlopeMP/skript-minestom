package ch.njol.skript.expressions;

import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.EventValueExpression;
import net.minestom.server.entity.Entity;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Projectile")
@Description("The projectile involved in a shoot, projectile hit, or projectile damage event.")
@Examples("""
	on damage:
		if projectile is set:
			broadcast "%victim% was hit by %projectile%\"""")
public class ExprProjectile extends EventValueExpression<Entity> {

	static {
		register(ExprProjectile.class, Entity.class, "projectile");
	}

	public ExprProjectile() {
		super(Entity.class, "projectile", null, false);
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "the projectile";
	}

}
