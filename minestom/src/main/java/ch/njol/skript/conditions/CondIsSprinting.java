package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import net.minestom.server.entity.Entity;

@Name("Is Sprinting")
@Description("Checks whether an entity is sprinting.")
@Examples("if player is sprinting:")
public class CondIsSprinting extends PropertyCondition<Entity> {

	static {
		register(CondIsSprinting.class, "sprinting", "entities");
	}

	@Override
	public boolean check(Entity entity) {
		return entity.isSprinting();
	}

	@Override
	protected String getPropertyName() {
		return "sprinting";
	}

}
