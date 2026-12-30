package ch.njol.skript.effects;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.Player;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

import java.util.Collection;
import java.util.List;

@Name("Hide / Reveal Entity")
@Description("Hides or reveals entities from specific players (or all players if none are specified).")
@Examples("""
	hide player from all players
	reveal player to {_admin}""")
public class EffHideEntity extends Effect {

	static {
		Skript.registerEffect(EffHideEntity.class,
			"hide %entities% [from %-players%]",
			"reveal %entities% [to %-players%]");
	}

	private Expression<Entity> entities;
	private @Nullable Expression<Player> viewers;
	private boolean hide;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		entities = (Expression<Entity>) expressions[0];
		viewers = (Expression<Player>) expressions[1];
		hide = matchedPattern == 0;
		return true;
	}

	@Override
	protected void execute(Event event) {
		Collection<Player> targets = viewers != null
			? List.of(viewers.getArray(event))
			: MinecraftServer.getConnectionManager().getOnlinePlayers();
		for (Entity entity : entities.getArray(event)) {
			for (Player viewer : targets) {
				if (entity.equals(viewer)) continue;
				if (hide) entity.removeViewer(viewer);
				else entity.addViewer(viewer);
			}
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return (hide ? "hide " : "reveal ") + entities.toString(event, debug)
			+ (viewers != null ? (hide ? " from " : " to ") + viewers.toString(event, debug) : "");
	}

}
