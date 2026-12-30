package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import net.minestom.server.entity.Entity;

@Name("Has Gravity")
@Description("Checks whether an entity is affected by gravity.")
@Examples("if {_entity} has gravity:")
public class CondHasGravity extends PropertyCondition<Entity> {

	static {
		register(CondHasGravity.class, PropertyType.HAVE, "gravity", "entities");
	}

	@Override
	public boolean check(Entity entity) {
		return !entity.hasNoGravity();
	}

	@Override
	protected String getPropertyName() {
		return "gravity";
	}

}
