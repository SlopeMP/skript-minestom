package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import net.minestom.server.entity.EntityPose;
import net.minestom.server.entity.LivingEntity;

@Name("Is Sleeping")
@Description("Checks whether a living entity is sleeping.")
@Examples("if player is sleeping:")
public class CondIsSleeping extends PropertyCondition<LivingEntity> {

	static {
		register(CondIsSleeping.class, "sleeping", "livingentities");
	}

	@Override
	public boolean check(LivingEntity entity) {
		return entity.getPose() == EntityPose.SLEEPING;
	}

	@Override
	protected String getPropertyName() {
		return "sleeping";
	}

}
