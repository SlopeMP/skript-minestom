package ch.njol.skript.effects;

import ch.njol.skript.Skript;
import ch.njol.skript.classes.Changer;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.util.Enchantment;
import ch.njol.skript.util.Item;
import ch.njol.util.Kleenean;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Enchant / Disenchant")
@Description("Enchants items with the given enchantments, or removes all enchantments from items.")
@Examples("""
	enchant player's tool with sharpness 5
	disenchant player's tool""")
public class EffEnchant extends Effect {

	static {
		Skript.registerEffect(EffEnchant.class,
			"enchant %~items% with %enchantments%",
			"disenchant %~items%");
	}

	private Expression<Item> items;
	private @Nullable Expression<Enchantment> enchantments;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		items = (Expression<Item>) expressions[0];
		if (matchedPattern == 0) {
			enchantments = (Expression<Enchantment>) expressions[1];
		}
		if (!Changer.ChangerUtils.acceptsChange(items, Changer.ChangeMode.SET, Item.class)) {
			// Still allow items backed by slots (which mutate in place via Item.modify)
			return true;
		}
		return true;
	}

	@Override
	protected void execute(Event event) {
		Item[] targets = items.getArray(event);
		if (targets.length == 0) return;
		if (enchantments != null) {
			Enchantment[] enchants = enchantments.getArray(event);
			if (enchants.length == 0) return;
			for (Item item : targets) {
				Enchantment.add(item, true, enchants);
			}
		} else {
			for (Item item : targets) {
				Enchantment.set(item);
			}
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		if (enchantments != null) {
			return "enchant " + items.toString(event, debug) + " with " + enchantments.toString(event, debug);
		}
		return "disenchant " + items.toString(event, debug);
	}

}
