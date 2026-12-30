package ch.njol.skript.conditions;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Condition;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.util.Enchantment;
import ch.njol.skript.util.Item;
import ch.njol.util.Kleenean;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Is Enchanted")
@Description("Checks whether items are enchanted (optionally with specific enchantments).")
@Examples("""
	if player's tool is enchanted:
	if player's tool is enchanted with sharpness 5:""")
public class CondIsEnchanted extends Condition {

	static {
		Skript.registerCondition(CondIsEnchanted.class,
			"%items% (is|are) enchanted [with %-enchantments%]",
			"%items% (isn't|is not|aren't|are not) enchanted [with %-enchantments%]");
	}

	private Expression<Item> items;
	private @Nullable Expression<Enchantment> enchantments;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		items = (Expression<Item>) expressions[0];
		enchantments = (Expression<Enchantment>) expressions[1];
		setNegated(matchedPattern == 1);
		return true;
	}

	@Override
	public boolean check(Event event) {
		return items.check(event, item -> {
			Enchantment[] present = Enchantment.getEnchants(item);
			if (enchantments == null) return present.length > 0;
			return enchantments.check(event, required -> {
				for (Enchantment actual : present) {
					if (!actual.enchantment().equals(required.enchantment())) continue;
					if (required.level() == -1 || actual.level() == required.level()) return true;
				}
				return false;
			});
		}, isNegated());
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return items.toString(event, debug) + (isNegated() ? " is not enchanted" : " is enchanted")
			+ (enchantments != null ? " with " + enchantments.toString(event, debug) : "");
	}

}
