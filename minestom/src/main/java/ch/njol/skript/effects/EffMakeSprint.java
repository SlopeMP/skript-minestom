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

@Name("Make Sprint")
@Description("Makes entities start or stop sprinting.")
@Examples("""
	make player start sprinting
	make player stop sprinting""")
public class EffMakeSprint extends Effect {

	static {
		Skript.registerEffect(EffMakeSprint.class,
			"(force|make) %entities% [to] (start|1:stop) sprint[ing]",
			"(force|make) %entities% [to] sprint");
	}

	private Expression<Entity> entities;
	private boolean sprint;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		entities = (Expression<Entity>) expressions[0];
		sprint = parseResult.mark != 1;
		return true;
	}

	@Override
	protected void execute(Event event) {
		for (Entity entity : entities.getArray(event)) {
			entity.setSprinting(sprint);
		}
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "make " + entities.toString(event, debug) + (sprint ? " start sprinting" : " stop sprinting");
	}

}
