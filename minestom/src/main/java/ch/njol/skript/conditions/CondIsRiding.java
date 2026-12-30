package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import net.minestom.server.entity.Entity;

@Name("Is Riding")
@Description("Checks whether an entity is currently riding a vehicle / is a passenger.")
@Examples("if player is riding:")
public class CondIsRiding extends PropertyCondition<Entity> {

	static {
		register(CondIsRiding.class, "(riding|a passenger)", "entities");
	}

	@Override
	public boolean check(Entity entity) {
		return entity.getVehicle() != null;
	}

	@Override
	protected String getPropertyName() {
		return "riding";
	}

}
