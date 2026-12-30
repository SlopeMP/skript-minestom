package ch.njol.skript.expressions;

import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.PropertyExpression;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.util.Slot;
import ch.njol.util.Kleenean;
import net.minestom.server.inventory.AbstractInventory;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

@Name("Inventory Slots")
@Description("Returns all slots of one or more inventories.")
@Examples("loop all slots of player's inventory:")
public class ExprInventorySlots extends PropertyExpression<AbstractInventory, Slot> {

	static {
		register(ExprInventorySlots.class, Slot.class, "[all] slots", "inventories");
	}

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		setExpr((Expression<? extends AbstractInventory>) expressions[0]);
		return true;
	}

	@Override
	protected Slot[] get(Event event, AbstractInventory[] source) {
		List<Slot> slots = new ArrayList<>();
		for (AbstractInventory inv : source) {
			int size = inv.getSize();
			for (int i = 0; i < size; i++) {
				slots.add(new Slot(inv.getItemStack(i), inv, i));
			}
		}
		return slots.toArray(new Slot[0]);
	}

	@Override
	public boolean isSingle() {
		return false;
	}

	@Override
	public Class<? extends Slot> getReturnType() {
		return Slot.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "slots of " + getExpr().toString(event, debug);
	}

}
