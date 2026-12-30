package ch.njol.skript.expressions;

import ch.njol.skript.classes.Changer;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.expressions.base.SimplePropertyExpression;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.util.Item;
import ch.njol.util.Kleenean;
import ch.njol.util.coll.CollectionUtils;
import net.minestom.server.component.DataComponents;
import net.minestom.server.item.ItemStack;
import org.bukkit.event.Event;
import org.jspecify.annotations.Nullable;

@Name("Item Durability / Max Durability")
@Description("""
	The remaining durability (or damage value) or maximum durability of an item.
	'durability' returns remaining uses (max_damage - damage); 'damage value' returns damage taken.""")
@Examples("""
	set durability of player's tool to 50
	set damage value of player's tool to 10
	send "%max durability of player's tool%" to player""")
public class ExprDurability extends SimplePropertyExpression<Item, Integer> {

	static {
		register(ExprDurability.class, Integer.class,
			"(max:max[imum] [item] durability|[item] durability|dmg:[item] damage [value])",
			"items");
	}

	private boolean max;
	private boolean damageValue;

	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		max = parseResult.hasTag("max");
		damageValue = parseResult.hasTag("dmg");
		return super.init(expressions, matchedPattern, isDelayed, parseResult);
	}

	@Override
	public @Nullable Integer convert(Item from) {
		ItemStack stack = from.getItem();
		Integer maxDamage = stack.get(DataComponents.MAX_DAMAGE);
		if (max) return maxDamage != null ? maxDamage : 0;
		Integer damage = stack.get(DataComponents.DAMAGE);
		int dmg = damage != null ? damage : 0;
		if (damageValue) return dmg;
		if (maxDamage == null) return 0;
		return Math.max(0, maxDamage - dmg);
	}

	@Override
	public Class<?> @org.eclipse.jdt.annotation.Nullable [] acceptChange(Changer.ChangeMode mode) {
		return switch (mode) {
			case SET, ADD, REMOVE, RESET -> CollectionUtils.array(Number.class);
			default -> null;
		};
	}

	@Override
	public void change(Event event, @org.eclipse.jdt.annotation.Nullable Object[] delta, Changer.ChangeMode mode) {
		Integer input = delta != null && delta.length > 0 && delta[0] instanceof Number n ? n.intValue() : null;
		for (Item item : getExpr().getArray(event)) {
			ItemStack stack = item.getItem();
			if (max) {
				if (mode == Changer.ChangeMode.RESET) {
					item.modify(i -> i.without(DataComponents.MAX_DAMAGE), true);
					continue;
				}
				if (input == null) continue;
				int current = stack.get(DataComponents.MAX_DAMAGE) != null ? stack.get(DataComponents.MAX_DAMAGE) : 0;
				int next = switch (mode) {
					case SET -> input;
					case ADD -> current + input;
					case REMOVE -> current - input;
					default -> current;
				};
				int clamped = Math.max(1, next);
				item.modify(i -> i.with(DataComponents.MAX_DAMAGE, clamped), true);
			} else if (damageValue) {
				if (mode == Changer.ChangeMode.RESET) {
					item.modify(i -> i.with(DataComponents.DAMAGE, 0), true);
					continue;
				}
				if (input == null) continue;
				int current = stack.get(DataComponents.DAMAGE) != null ? stack.get(DataComponents.DAMAGE) : 0;
				int next = switch (mode) {
					case SET -> input;
					case ADD -> current + input;
					case REMOVE -> current - input;
					default -> current;
				};
				int clamped = Math.max(0, next);
				item.modify(i -> i.with(DataComponents.DAMAGE, clamped), true);
			} else {
				Integer maxDamage = stack.get(DataComponents.MAX_DAMAGE);
				if (maxDamage == null) continue;
				if (mode == Changer.ChangeMode.RESET) {
					item.modify(i -> i.with(DataComponents.DAMAGE, 0), true);
					continue;
				}
				if (input == null) continue;
				int currentDmg = stack.get(DataComponents.DAMAGE) != null ? stack.get(DataComponents.DAMAGE) : 0;
				int currentDurability = maxDamage - currentDmg;
				int nextDurability = switch (mode) {
					case SET -> input;
					case ADD -> currentDurability + input;
					case REMOVE -> currentDurability - input;
					default -> currentDurability;
				};
				int newDamage = Math.max(0, Math.min(maxDamage, maxDamage - nextDurability));
				item.modify(i -> i.with(DataComponents.DAMAGE, newDamage), true);
			}
		}
	}

	@Override
	protected String getPropertyName() {
		if (max) return "max durability";
		return damageValue ? "damage value" : "durability";
	}

	@Override
	public Class<? extends Integer> getReturnType() {
		return Integer.class;
	}

}
