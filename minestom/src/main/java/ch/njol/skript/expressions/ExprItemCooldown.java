package ch.njol.skript.expressions;

import ch.njol.skript.Skript;
import ch.njol.skript.classes.Changer;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.ExpressionType;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.skript.util.Item;
import ch.njol.skript.util.Timespan;
import ch.njol.util.Kleenean;
import ch.njol.util.coll.CollectionUtils;
import com.github.hapily04.skriptminestom.util.ItemCooldownTracker;
import com.github.hapily04.skriptminestom.util.NumberUtils;
import net.minestom.server.entity.Player;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

@Name("Item Cooldown")
@Description("Gets or sets the item cooldown of a material for one or more players.")
@Examples("""
	set item cooldown of ender pearl for player to 5 seconds
	reset item cooldown of ender pearl for player""")
public class ExprItemCooldown extends SimpleExpression<Timespan> {

	static {
		Skript.registerExpression(ExprItemCooldown.class, Timespan.class, ExpressionType.COMBINED,
			"[the] [item] cooldown of %items% for %players%",
			"%players%'[s] [item] cooldown for %items%");
	}

	private Expression<Item> items;
	private Expression<Player> players;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		if (matchedPattern == 0) {
			items = (Expression<Item>) expressions[0];
			players = (Expression<Player>) expressions[1];
		} else {
			players = (Expression<Player>) expressions[0];
			items = (Expression<Item>) expressions[1];
		}
		return true;
	}

	@Override
	protected Timespan[] get(Event event) {
		List<Timespan> result = new ArrayList<>();
		for (Player player : players.getArray(event)) {
			for (Item item : items.getArray(event)) {
				long millis = ItemCooldownTracker.getRemainingMillis(player, item.getItem().material());
				result.add(new Timespan(millis));
			}
		}
		return result.toArray(new Timespan[0]);
	}

	@Override
	public Class<?> @Nullable [] acceptChange(Changer.ChangeMode mode) {
		return switch (mode) {
			case SET, RESET, DELETE -> CollectionUtils.array(Timespan.class);
			default -> null;
		};
	}

	@Override
	public void change(Event event, @Nullable Object[] delta, Changer.ChangeMode mode) {
		int ticks = 0;
		if (mode == Changer.ChangeMode.SET && delta != null && delta.length > 0 && delta[0] instanceof Timespan ts) {
			ticks = (int) Math.max(0, NumberUtils.ticksFrom(ts));
		}
		for (Player player : players.getArray(event)) {
			for (Item item : items.getArray(event)) {
				ItemCooldownTracker.setCooldown(player, item.getItem().material(), ticks);
			}
		}
	}

	@Override
	public boolean isSingle() {
		return items.isSingle() && players.isSingle();
	}

	@Override
	public Class<? extends Timespan> getReturnType() {
		return Timespan.class;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "item cooldown of " + items.toString(event, debug) + " for " + players.toString(event, debug);
	}

}
