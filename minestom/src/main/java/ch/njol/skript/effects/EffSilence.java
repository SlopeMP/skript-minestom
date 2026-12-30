package ch.njol.skript.effects;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import net.minestom.server.entity.Entity;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Silence / Unsilence")
@Description("Silences or unsilences entities so they stop or resume making sounds.")
@Examples("""
	silence {_entity}
	unsilence {_entity}""")
public class EffSilence extends Effect {

	static {
		Skript.registerEffect(EffSilence.class,
			"(silence|unsilence:unsilence) %entities%");
	}

	private Expression<Entity> entities;
	private boolean silent;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		entities = (Expression<Entity>) expressions[0];
		silent = !parseResult.hasTag("unsilence");
		return true;
	}

	@Override
	protected void execute(Event event) {
		for (Entity entity : entities.getArray(event)) {
			entity.setSilent(silent);
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return (silent ? "silence " : "unsilence ") + entities.toString(event, debug);
	}

}
