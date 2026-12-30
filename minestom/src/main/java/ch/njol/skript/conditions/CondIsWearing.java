package ch.njol.skript.conditions;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Condition;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.util.Item;
import ch.njol.util.Kleenean;
import net.minestom.server.entity.EquipmentSlot;
import net.minestom.server.inventory.EquipmentHandler;
import net.minestom.server.item.Material;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Is Wearing")
@Description("Checks whether an entity is wearing specific armor items.")
@Examples("if player is wearing diamond chestplate:")
public class CondIsWearing extends Condition {

	private static final EquipmentSlot[] ARMOR_SLOTS = {
		EquipmentSlot.HELMET, EquipmentSlot.CHESTPLATE, EquipmentSlot.LEGGINGS, EquipmentSlot.BOOTS
	};

	static {
		Skript.registerCondition(CondIsWearing.class,
			"%equipmenthandlers% (is|are) wearing %items%",
			"%equipmenthandlers% (isn't|is not|aren't|are not) wearing %items%");
	}

	private Expression<EquipmentHandler> handlers;
	private Expression<Item> items;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		handlers = (Expression<EquipmentHandler>) expressions[0];
		items = (Expression<Item>) expressions[1];
		setNegated(matchedPattern == 1);
		return true;
	}

	@Override
	public boolean check(Event event) {
		return handlers.check(event, handler -> items.check(event, item -> {
			Material wanted = item.getItem().material();
			for (EquipmentSlot slot : ARMOR_SLOTS) {
				if (handler.getEquipment(slot).material().equals(wanted)) return true;
			}
			return false;
		}), isNegated());
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return handlers.toString(event, debug) + (isNegated() ? " is not wearing " : " is wearing ") + items.toString(event, debug);
	}

}
