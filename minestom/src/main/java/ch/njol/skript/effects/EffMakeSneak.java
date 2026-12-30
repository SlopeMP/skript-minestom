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

@Name("Make Sneak")
@Description("Makes entities start or stop sneaking.")
@Examples("""
	make player start sneaking
	make player stop sneaking""")
public class EffMakeSneak extends Effect {

	static {
		Skript.registerEffect(EffMakeSneak.class,
			"(force|make) %entities% [to] (start|1:stop) (sneak|crouch)[ing]",
			"(force|make) %entities% [to] (sneak|crouch)");
	}

	private Expression<Entity> entities;
	private boolean sneak;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		entities = (Expression<Entity>) expressions[0];
		sneak = parseResult.mark != 1;
		return true;
	}

	@Override
	protected void execute(Event event) {
		for (Entity entity : entities.getArray(event)) {
			entity.setSneaking(sneak);
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "make " + entities.toString(event, debug) + (sneak ? " start sneaking" : " stop sneaking");
	}

}
