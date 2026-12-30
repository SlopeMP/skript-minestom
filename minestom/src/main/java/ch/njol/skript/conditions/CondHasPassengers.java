package ch.njol.skript.conditions;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Condition;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import net.minestom.server.entity.Entity;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Has Passengers / Is Vehicle")
@Description("Checks whether an entity currently has any passengers riding it.")
@Examples("""
	if {_mount} has passengers:
	if {_mount} is a vehicle:""")
public class CondHasPassengers extends Condition {

	static {
		Skript.registerCondition(CondHasPassengers.class,
			"%entities% (has|have) [any] passenger[s]",
			"%entities% (doesn't|does not|don't|do not) have [any] passenger[s]",
			"%entities% (is|are) a vehicle",
			"%entities% (isn't|is not|aren't|are not) a vehicle");
	}

	private Expression<Entity> entities;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		entities = (Expression<Entity>) expressions[0];
		setNegated(matchedPattern == 1 || matchedPattern == 3);
		return true;
	}

	@Override
	public boolean check(Event event) {
		return entities.check(event, Entity::hasPassenger, isNegated());
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return entities.toString(event, debug) + (isNegated() ? " does not have passengers" : " has passengers");
	}

}
