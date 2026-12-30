package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import net.minestom.server.entity.Entity;

@Name("Is Swimming")
@Description("Checks whether an entity is swimming.")
@Examples("if player is swimming:")
public class CondIsSwimming extends PropertyCondition<Entity> {

	static {
		register(CondIsSwimming.class, "swimming", "entities");
	}

	@Override
	public boolean check(Entity entity) {
		return entity.getEntityMeta().isSwimming();
	}

	@Override
	protected String getPropertyName() {
		return "swimming";
	}

}
