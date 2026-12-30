package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import net.minestom.server.entity.Entity;

@Name("Is Glowing")
@Description("Checks whether an entity is glowing.")
@Examples("if player is glowing:")
public class CondIsGlowing extends PropertyCondition<Entity> {

	static {
		register(CondIsGlowing.class, "glowing", "entities");
	}

	@Override
	public boolean check(Entity entity) {
		return entity.isGlowing();
	}

	@Override
	protected String getPropertyName() {
		return "glowing";
	}

}
