package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import net.minestom.server.entity.Entity;

@Name("Is Silent")
@Description("Checks whether an entity is silent.")
@Examples("if {_mob} is silent:")
public class CondIsSilent extends PropertyCondition<Entity> {

	static {
		register(CondIsSilent.class, "silent", "entities");
	}

	@Override
	public boolean check(Entity entity) {
		return entity.isSilent();
	}

	@Override
	protected String getPropertyName() {
		return "silent";
	}

}
