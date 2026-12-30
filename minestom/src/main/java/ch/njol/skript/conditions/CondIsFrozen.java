package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import net.minestom.server.entity.Entity;

@Name("Is Frozen")
@Description("Checks whether an entity is currently freezing (has frozen ticks > 0).")
@Examples("if player is frozen:")
public class CondIsFrozen extends PropertyCondition<Entity> {

	static {
		register(CondIsFrozen.class, "(frozen|freezing)", "entities");
	}

	@Override
	public boolean check(Entity entity) {
		return entity.getEntityMeta().getTickFrozen() > 0;
	}

	@Override
	protected String getPropertyName() {
		return "frozen";
	}

}
