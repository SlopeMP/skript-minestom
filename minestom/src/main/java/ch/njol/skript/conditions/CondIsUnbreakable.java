package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.util.Item;
import net.minestom.server.component.DataComponents;

@Name("Is Unbreakable")
@Description("Checks whether an item is unbreakable.")
@Examples("if player's tool is unbreakable:")
public class CondIsUnbreakable extends PropertyCondition<Item> {

	static {
		register(CondIsUnbreakable.class, "unbreakable", "items");
	}

	@Override
	public boolean check(Item item) {
		return item.getItem().has(DataComponents.UNBREAKABLE);
	}

	@Override
	protected String getPropertyName() {
		return "unbreakable";
	}

}
