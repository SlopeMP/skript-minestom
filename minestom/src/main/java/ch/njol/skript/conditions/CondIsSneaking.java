package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import net.minestom.server.entity.Entity;

@Name("Is Sneaking")
@Description("Checks whether an entity is sneaking/crouching.")
@Examples("if player is sneaking:")
public class CondIsSneaking extends PropertyCondition<Entity> {

	static {
		register(CondIsSneaking.class, "(sneaking|crouching)", "entities");
	}

	@Override
	public boolean check(Entity entity) {
		return entity.isSneaking();
	}

	@Override
	protected String getPropertyName() {
		return "sneaking";
	}

}
