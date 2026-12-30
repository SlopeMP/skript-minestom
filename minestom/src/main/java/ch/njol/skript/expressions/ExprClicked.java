package ch.njol.skript.expressions;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.events.wrapper.*;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.ExpressionType;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.skript.util.ClickType;
import ch.njol.skript.util.Item;
import ch.njol.skript.util.Slot;
import ch.njol.util.Kleenean;
import net.minestom.server.entity.Entity;
import net.minestom.server.instance.block.Block;
import net.minestom.server.inventory.AbstractInventory;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Clicked Block / Entity / Item / Slot / Inventory / Click Type")
@Description("Returns the block, entity, item, slot, inventory, or click type involved in a click or inventory click event.")
@Examples("""
	on rightclick:
		send "Clicked %clicked block%" to player
	on inventory click:
		if clicked item is diamond:
			cancel event""")
public class ExprClicked extends SimpleExpression<Object> {

	static {
		Skript.registerExpression(ExprClicked.class, Object.class, ExpressionType.SIMPLE,
			"[the] clicked block",
			"[the] clicked entity",
			"[the] clicked item",
			"[the] clicked slot",
			"[the] clicked inventory",
			"[the] click (type|action)");
	}

	private int mode; // 0=block, 1=entity, 2=item, 3=slot, 4=inventory, 5=clickType

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		mode = matchedPattern;
		return true;
	}

	@Override
	protected Object[] get(Event event) {
		Object result = switch (mode) {
			case 0 -> switch (event) {
				case PlayerBlockInteractWrapper w -> w.getEvent().getBlock();
				case PlayerStartDiggingWrapper w -> w.getEvent().getBlock();
				case PlayerPickBlockWrapper w -> w.getEvent().getBlock();
				default -> null;
			};
			case 1 -> switch (event) {
				case PlayerEntityInteractWrapper w -> w.getEvent().getTarget();
				case PlayerPickEntityWrapper w -> w.getEvent().getTarget();
				default -> null;
			};
			case 2 -> switch (event) {
				case InventoryPreClickWrapper w -> new Item(w.getEvent().getClickedItem());
				case CreativeInventoryActionWrapper w -> new Item(w.getEvent().getClickedItem());
				case PlayerUseItemWrapper w -> new Item(w.getEvent().getItemStack());
				default -> null;
			};
			case 3 -> switch (event) {
				case InventoryPreClickWrapper w -> new Slot(w.getEvent().getClickedItem(), w.getEvent().getInventory(), w.getEvent().getSlot());
				default -> null;
			};
			case 4 -> switch (event) {
				case InventoryPreClickWrapper w -> w.getEvent().getInventory();
				case InventoryOpenWrapper w -> w.getEvent().getInventory();
				case InventoryCloseWrapper w -> w.getEvent().getInventory();
				default -> null;
			};
			case 5 -> switch (event) {
				case InventoryPreClickWrapper w -> ClickType.getType(w.getEvent().getClick());
				default -> null;
			};
			default -> null;
		};
		return result == null ? new Object[0] : new Object[]{result};
	}

	@Override
	public boolean isSingle() {
		return true;
	}

	@Override
	public Class<?> getReturnType() {
		return switch (mode) {
			case 0 -> Block.class;
			case 1 -> Entity.class;
			case 2 -> Item.class;
			case 3 -> Slot.class;
			case 4 -> AbstractInventory.class;
			case 5 -> ClickType.class;
			default -> Object.class;
		};
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return switch (mode) {
			case 0 -> "the clicked block";
			case 1 -> "the clicked entity";
			case 2 -> "the clicked item";
			case 3 -> "the clicked slot";
			case 4 -> "the clicked inventory";
			default -> "the click type";
		};
	}

}
