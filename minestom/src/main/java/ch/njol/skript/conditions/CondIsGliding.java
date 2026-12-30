package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import net.minestom.server.entity.Entity;

@Name("Is Gliding")
@Description("Checks whether an entity is gliding / flying with an elytra.")
@Examples("if player is gliding:")
public class CondIsGliding extends PropertyCondition<Entity> {

	static {
		register(CondIsGliding.class, "(gliding|flying with [an] elytra)", "entities");
	}

	@Override
	public boolean check(Entity entity) {
		return entity.getEntityMeta().isFlyingWithElytra();
	}

	@Override
	protected String getPropertyName() {
		return "gliding";
	}

}
