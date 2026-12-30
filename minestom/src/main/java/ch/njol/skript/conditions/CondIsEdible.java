package ch.njol.skript.conditions;

import ch.njol.skript.conditions.base.PropertyCondition;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.util.Item;
import net.minestom.server.component.DataComponents;

@Name("Is Edible")
@Description("Checks whether an item is edible (has food data).")
@Examples("if player's tool is edible:")
public class CondIsEdible extends PropertyCondition<Item> {

	static {
		register(CondIsEdible.class, "edible", "items");
	}

	@Override
	public boolean check(Item item) {
		return item.getItem().has(DataComponents.FOOD);
	}

	@Override
	protected String getPropertyName() {
		return "edible";
	}

}
