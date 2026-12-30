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

@Name("Is Holding")
@Description("Checks whether an entity is holding specific items in its main hand (or off hand).")
@Examples("""
	if player is holding diamond sword:
	if player is holding shield in off hand:""")
public class CondIsHolding extends Condition {

	static {
		Skript.registerCondition(CondIsHolding.class,
			"%equipmenthandlers% (is|are) holding %items% [off:in [their|his|her|its] off[ ]hand]",
			"%equipmenthandlers% (isn't|is not|aren't|are not) holding %items% [off:in [their|his|her|its] off[ ]hand]");
	}

	private Expression<EquipmentHandler> handlers;
	private Expression<Item> items;
	private boolean offHand;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		handlers = (Expression<EquipmentHandler>) expressions[0];
		items = (Expression<Item>) expressions[1];
		offHand = parseResult.hasTag("off");
		setNegated(matchedPattern == 1);
		return true;
	}

	@Override
	public boolean check(Event event) {
		EquipmentSlot slot = offHand ? EquipmentSlot.OFF_HAND : EquipmentSlot.MAIN_HAND;
		return handlers.check(event, handler -> {
			Material held = handler.getEquipment(slot).material();
			return items.check(event, item -> held.equals(item.getItem().material()));
		}, isNegated());
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return handlers.toString(event, debug) + (isNegated() ? " is not holding " : " is holding ")
			+ items.toString(event, debug) + (offHand ? " in off hand" : "");
	}

}
