package ch.njol.skript.conditions;

import ch.njol.skript.Skript;
import ch.njol.skript.doc.Description;
import ch.njol.skript.doc.Examples;
import ch.njol.skript.doc.Name;
import ch.njol.skript.lang.Condition;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import net.minestom.server.MinecraftServer;
import net.minestom.server.instance.Instance;
import org.bukkit.event.Event;
import org.eclipse.jdt.annotation.Nullable;

@Name("Is Daytime / Nighttime")
@Description("Checks whether an instance's time of day is daytime (0..12999) or nighttime (13000..23999).")
@Examples("""
	if it is daytime in player's world:
	if player's world is nighttime:""")
public class CondIsDaytime extends Condition {

	static {
		Skript.registerCondition(CondIsDaytime.class,
			"it is (day[time]|1:night[time]) [in [(world|instance)] %-instance%]",
			"it (is not|isn't) (day[time]|1:night[time]) [in [(world|instance)] %-instance%]",
			"%instances% (is|are) (day[time]|1:night[time])",
			"%instances% (isn't|is not|aren't|are not) (day[time]|1:night[time])");
	}

	private @Nullable Expression<Instance> instances;
	private boolean checkNight;

	@SuppressWarnings("unchecked")
	@Override
	public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
		instances = (Expression<Instance>) expressions[0];
		checkNight = parseResult.mark == 1;
		setNegated(matchedPattern == 1 || matchedPattern == 3);
		return true;
	}

	@Override
	public boolean check(Event event) {
		if (instances == null) {
			var all = MinecraftServer.getInstanceManager().getInstances();
			if (all.isEmpty()) return isNegated();
			return checkInstance(all.iterator().next()) ^ isNegated();
		}
		return instances.check(event, this::checkInstance, isNegated());
	}

	private boolean checkInstance(Instance instance) {
		long timeOfDay = Math.floorMod(instance.getTime(), 24000L);
		boolean isNight = timeOfDay >= 13000L && timeOfDay < 23000L;
		return checkNight == isNight;
	}

	@Override
	public String toString(@Nullable Event event, boolean debug) {
		return "it is " + (isNegated() ? "not " : "") + (checkNight ? "nighttime" : "daytime")
			+ (instances != null ? " in " + instances.toString(event, debug) : "");
	}

}
