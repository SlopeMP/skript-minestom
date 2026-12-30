package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.LivingEntity;

@Name("Is Burning")
@Description("Checks whether an entity is currently burning / on fire.")
@Examples("if player is burning:")
public class CondIsBurning extends PropertyCondition<Entity> {

	static {
		register(CondIsBurning.class, "(burning|on fire|ignited)", "entities");
	}

	@Override
	public boolean check(Entity entity) {
		return entity.getEntityMeta().isOnFire() || (entity instanceof LivingEntity living && living.getFireTicks() > 0);
	}

	@Override
	protected String getPropertyName() {
		return "burning";
	}

}
