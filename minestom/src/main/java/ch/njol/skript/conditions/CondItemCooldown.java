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
import com.github.hapily04.skriptminestom.util.ItemCooldownTracker;
import net.minestom.server.entity.Player;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Has Item Cooldown")
@Description("Checks whether a player currently has a cooldown on an item.")
@Examples("""
	if player has a cooldown for ender pearl:
	if ender pearl is on cooldown for player:""")
public class CondItemCooldown extends Condition {

	static {
		Skript.registerCondition(CondItemCooldown.class,
			"%players% (has|have) [a] [item] cooldown (for|on) %items%",
			"%players% (doesn't|does not|don't|do not) have [a] [item] cooldown (for|on) %items%",
			"%items% (is|are) on cooldown for %players%",
			"%items% (isn't|is not|aren't|are not) on cooldown for %players%");
	}

	private Expression<Player> players;
	private Expression<Item> items;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		if (matchedPattern <= 1) {
			players = (Expression<Player>) expressions[0];
			items = (Expression<Item>) expressions[1];
		} else {
			items = (Expression<Item>) expressions[0];
			players = (Expression<Player>) expressions[1];
		}
		setNegated(matchedPattern == 1 || matchedPattern == 3);
		return true;
	}

	@Override
	public boolean check(Event event) {
		return players.check(event, player ->
			items.check(event, item -> ItemCooldownTracker.hasCooldown(player, item.getItem().material())), isNegated());
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return players.toString(event, debug) + (isNegated() ? " does not have" : " has") + " a cooldown for " + items.toString(event, debug);
	}

}
