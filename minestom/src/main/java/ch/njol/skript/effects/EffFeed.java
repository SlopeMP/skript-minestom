package ch.njol.skript.effects;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import net.minestom.server.entity.Player;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Feed")
@Description("Fills a player's hunger bar, or increases it by a specified amount.")
@Examples("""
	feed all players
	feed player by 5""")
public class EffFeed extends Effect {

	static {
		Skript.registerEffect(EffFeed.class, "feed %players% [by %-number%]");
	}

	private Expression<Player> players;
	private @Nullable Expression<Number> amount;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		players = (Expression<Player>) expressions[0];
		amount = (Expression<Number>) expressions[1];
		return true;
	}

	@Override
	protected void execute(Event event) {
		if (amount == null) {
			for (Player player : players.getArray(event)) {
				player.setFood(20);
			}
			return;
		}
		Number delta = amount.getSingle(event);
		if (delta == null) return;
		int add = delta.intValue();
		for (Player player : players.getArray(event)) {
			player.setFood(Math.max(0, Math.min(20, player.getFood() + add)));
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "feed " + players.toString(event, debug) + (amount != null ? " by " + amount.toString(event, debug) : "");
	}

}
