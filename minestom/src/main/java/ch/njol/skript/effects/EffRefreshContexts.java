package ch.njol.skript.effects;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import com.github.hapily04.skriptminestom.SkriptMinestom;
import net.luckperms.api.LuckPerms;
import net.minestom.server.entity.Player;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Refresh Contexts")
@Description("Signals LuckPerms to recalculate contexts for the given players, updating their permissions and client command list.")
@Examples({
	"refresh player's contexts",
	"refresh luckperms contexts of all players"
})
public class EffRefreshContexts extends Effect {

	static {
		Skript.registerEffect(EffRefreshContexts.class,
			"refresh %players%'[s] [luckperms] contexts",
			"refresh [the] [luckperms] contexts of %players%");
	}

	private Expression<Player> players;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		this.players = (Expression<Player>) expressions[0];
		return true;
	}

	@Override
	protected void execute(Event event) {
		LuckPerms luckPerms = SkriptMinestom.getLuckPerms();
		if (luckPerms == null) return;
		var contextManager = luckPerms.getContextManager();
		for (Player player : players.getArray(event)) {
			contextManager.signalContextUpdate(player);
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "refresh " + players.toString(event, debug) + "'s contexts";
	}

}
